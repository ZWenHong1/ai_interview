package org.example.ai_interview.common.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/*
 * OpenAPI 配置类。
 *
 * CTO 视角：
 * 企业化 API 需要标准 OpenAPI 文档，方便前后端联调、测试和后续第三方接入。
 */
@Configuration
public class OpenApiConfiguration {

    /*
     * 注册 OpenAPI 描述。
     *
     * @return OpenAPI 配置
     */
    @Bean
    public OpenAPI openAPI() {
        /* 定义 Bearer Token 安全方案。 */
        SecurityScheme securityScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT");

        /* 返回企业化 API 文档定义。 */
        return new OpenAPI()
                .info(new Info()
                        .title("AI Interview Enterprise API")
                        .version("v1")
                        .description("AI 面试系统企业化后端接口文档"))
                .components(new Components().addSecuritySchemes("bearerAuth", securityScheme))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
