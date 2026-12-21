package cn.hengshu.hrm.framework.swagger;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 接口文档配置。Spring Boot 3 只能用 springdoc-openapi v2（springdoc-openapi-starter-*），
 * v1 + springfox 依赖 javax，启动直接 NoClassDefFoundError。
 */
@Configuration
public class SwaggerConfig {

    private static final String SECURITY_SCHEME = "Bearer";

    @Bean
    public OpenAPI hrmOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("衡枢人力资源系统 API")
                        .version("1.0.0")
                        .description("员工 / 部门 / 考勤 / 绩效 / 薪资模块接口。先调用 /auth/login 获取 token，"
                                + "再点右上角 Authorize 填入 token 即可调试。"))
                .components(new Components().addSecuritySchemes(SECURITY_SCHEME,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME));
    }
}