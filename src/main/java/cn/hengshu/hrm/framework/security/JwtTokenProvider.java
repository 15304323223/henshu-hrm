package cn.hengshu.hrm.framework.security;

import cn.hengshu.hrm.framework.exception.CommonResultCode;
import cn.hengshu.hrm.framework.exception.ServiceException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

/**
 * JWT 签发与校验。
 * jjwt 0.12.x 的 API 与 0.11.x 差异较大：signWith(key) 不再需要显式传算法，
 * 解析用 Jwts.parser().verifyWith(key).build()。
 */
@Component
public class JwtTokenProvider {

    private final HrmProperties properties;
    private final SecretKey secretKey;

    public JwtTokenProvider(HrmProperties properties) {
        this.properties = properties;
        String secret = properties.getSecurity().getTokenSecret();
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("hengshu-hrm.security.token-secret 长度必须不少于 32 字节");
        }
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(LoginUser user) {
        Instant now = Instant.now();
        Instant expire = now.plusSeconds(properties.getSecurity().getTokenExpireMinutes() * 60);
        return Jwts.builder()
                .subject(String.valueOf(user.id()))
                .claim("username", user.username())
                .claim("nickname", user.nickname())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expire))
                .signWith(secretKey)
                .compact();
    }

    public LoginUser parseToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return new LoginUser(
                    Long.valueOf(claims.getSubject()),
                    claims.get("username", String.class),
                    claims.get("nickname", String.class));
        } catch (JwtException | IllegalArgumentException ex) {
            throw new ServiceException(CommonResultCode.AUTH_TOKEN_INVALID, "登录已过期或令牌无效，请重新登录");
        }
    }

    public long getExpireSeconds() {
        return properties.getSecurity().getTokenExpireMinutes() * 60;
    }
}