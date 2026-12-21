package cn.hengshu.hrm.framework.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.ArrayList;
import java.util.List;

/**
 * 拦截器与跨域配置。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final JwtTokenProvider tokenProvider;
    private final HrmProperties properties;

    public WebMvcConfig(JwtTokenProvider tokenProvider, HrmProperties properties) {
        this.tokenProvider = tokenProvider;
        this.properties = properties;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        List<String> excludes = new ArrayList<>(properties.getSecurity().getPermitUrls());
        excludes.add("/h2-console/**");
        excludes.add("/error");

        registry.addInterceptor(new TokenInterceptor(tokenProvider, properties))
                .addPathPatterns("/**")
                .excludePathPatterns(excludes);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}