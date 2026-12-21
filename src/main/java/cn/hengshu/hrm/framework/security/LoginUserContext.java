package cn.hengshu.hrm.framework.security;

/**
 * 登录用户上下文。
 * 拦截器在 preHandle 写入、afterCompletion 清理，避免线程复用导致的串号。
 */
public final class LoginUserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private LoginUserContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static Long getUserId() {
        LoginUser user = HOLDER.get();
        return user == null ? null : user.id();
    }

    public static String getUsernameOrDefault(String defaultValue) {
        LoginUser user = HOLDER.get();
        return user == null || user.username() == null ? defaultValue : user.username();
    }

    public static void clear() {
        HOLDER.remove();
    }
}