package cn.hengshu.hrm.framework.exception;

import cn.hengshu.hrm.framework.common.CommonResult;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理。
 * 返回体统一是 CommonResult，HTTP 状态码按错误类型映射：
 * 鉴权失败必须是 401，否则前端拦截器和网关都没法按状态码处理；
 * 业务规则冲突统一 400，系统异常 500。
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(ServiceException.class)
    public ResponseEntity<CommonResult<?>> handleServiceException(ServiceException ex, HttpServletRequest request) {
        log.warn("[业务异常] {} {} -> {}", request.getMethod(), request.getRequestURI(), ex.getMessage());
        HttpStatus status = switch (ex.getCode()) {
            case CommonResultCode.UNAUTHORIZED,
                 CommonResultCode.AUTH_LOGIN_FAILED,
                 CommonResultCode.AUTH_TOKEN_INVALID -> HttpStatus.UNAUTHORIZED;
            case CommonResultCode.FORBIDDEN -> HttpStatus.FORBIDDEN;
            case CommonResultCode.NOT_FOUND -> HttpStatus.NOT_FOUND;
            default -> HttpStatus.BAD_REQUEST;
        };
        return ResponseEntity.status(status).body(CommonResult.error(ex.getCode(), ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<CommonResult<?>> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        FieldError fieldError = ex.getBindingResult().getFieldError();
        String msg = fieldError == null ? "参数校验失败" : fieldError.getDefaultMessage();
        return badRequest(msg);
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<CommonResult<?>> handleBindException(BindException ex) {
        FieldError fieldError = ex.getBindingResult().getFieldError();
        String msg = fieldError == null ? "参数绑定失败" : fieldError.getDefaultMessage();
        return badRequest(msg);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<CommonResult<?>> handleConstraintViolation(ConstraintViolationException ex) {
        String msg = ex.getConstraintViolations().stream()
                .findFirst()
                .map(violation -> violation.getMessage())
                .orElse("参数校验失败");
        return badRequest(msg);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<CommonResult<?>> handleMissingParameter(MissingServletRequestParameterException ex) {
        return badRequest("缺少参数：" + ex.getParameterName());
    }

    /**
     * 兜底：不把堆栈和内部信息返给前端。
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<CommonResult<?>> handleException(Exception ex, HttpServletRequest request) {
        log.error("[系统异常] {} {}", request.getMethod(), request.getRequestURI(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CommonResult.error(CommonResultCode.ERROR, "系统繁忙，请稍后重试"));
    }

    private ResponseEntity<CommonResult<?>> badRequest(String message) {
        return ResponseEntity.badRequest()
                .body(CommonResult.error(CommonResultCode.BAD_REQUEST, message));
    }
}