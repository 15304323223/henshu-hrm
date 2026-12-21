package cn.hengshu.hrm.framework.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 只注册密码编码器，不启用 Spring Security 的过滤器链——
 * 本项目的鉴权由 TokenInterceptor 完成，引入完整的 Spring Security 反而会和拦截器重复拦截。
 */
@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}