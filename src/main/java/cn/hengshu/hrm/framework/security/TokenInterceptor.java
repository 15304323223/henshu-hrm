package cn.hengshu.hrm.framework.security;

import cn.hengshu.hrm.framework.exception.CommonResultCode;
import cn.hengshu.hrm.framework.exception.ServiceException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录鉴权拦截器：Controller 之前完成令牌解析，业务层通过 LoginUserContext 取用户。
 */
public class TokenInterceptor implements HandlerInterceptor {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtTokenProvider tokenProvider;
    private final HrmProperties properties;

    public TokenInterceptor(JwtTokenProvider tokenProvider, HrmProperties properties) {
        this.tokenProvider = tokenProvider;
        this.properties = properties;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }
        String token = request.getHeader(properties.getSecurity().getTokenHeader());
        if (token == null || token.isBlank()) {
            throw new ServiceException(CommonResultCode.UNAUTHORIZED, "未登录或登录已失效，请先登录");
        }
        if (token.startsWith(BEARER_PREFIX)) {
            token = token.substring(BEARER_PREFIX.length());
        }
        LoginUserContext.set(tokenProvider.parseToken(token.trim()));
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        LoginUserContext.clear();
    }
}