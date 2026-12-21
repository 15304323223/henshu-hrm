package cn.hengshu.hrm.framework.security;

/**
 * 当前登录用户（JWT 解析结果）。
 */
public record LoginUser(Long id, String username, String nickname) {
}