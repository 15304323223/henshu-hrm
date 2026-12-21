package cn.hengshu.hrm.framework.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 安全相关配置。
 * 前缀必须是 kebab-case（hengshu-hrm）——写成 hengshuHrm 会被 Spring Boot 直接拒绝启动。
 */
@Data
@Component
@ConfigurationProperties(prefix = "hengshu-hrm")
public class HrmProperties {

    private Security security = new Security();
    private Demo demo = new Demo();

    @Data
    public static class Security {
        /** 令牌请求头名称 */
        private String tokenHeader = "Authorization";
        /** HS256 密钥，长度至少 32 字节 */
        private String tokenSecret;
        /** 令牌有效期（分钟） */
        private long tokenExpireMinutes = 720;
        /** 免登录路径 */
        private List<String> permitUrls = new ArrayList<>();
    }

    @Data
    public static class Demo {
        private String adminUsername = "admin";
        private String adminPassword = "admin123";
    }
}