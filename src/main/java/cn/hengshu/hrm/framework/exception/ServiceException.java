package cn.hengshu.hrm.framework.exception;

import lombok.Getter;

/**
 * 业务异常。抛出后由 GlobalExceptionHandler 统一转成 CommonResult。
 */
@Getter
public class ServiceException extends RuntimeException {

    private final int code;

    public ServiceException(int code, String message) {
        super(message);
        this.code = code;
    }

    public ServiceException(String message) {
        this(CommonResultCode.BAD_REQUEST, message);
    }

    /**
     * 不打印堆栈：业务异常的调用链没有诊断价值，打堆栈只会污染日志。
     */
    @Override
    public synchronized Throwable fillInStackTrace() {
        return this;
    }
}