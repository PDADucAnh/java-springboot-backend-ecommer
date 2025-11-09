package com.linhkien_pc.linhkien_pc_backend.common.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(title = "Linh Kiện PC Backend API", version = "v1",
                 description = "Tài liệu API cho dự án E-commerce Linh kiện PC"),
    security = @SecurityRequirement(name = "bearerAuth") // Yêu cầu bảo mật chung
)
public class SwaggerConfig {

    /**
     * Cấu hình JWT (Bearer Token) cho Swagger UI.
     * Điều này sẽ thêm nút "Authorize" vào giao diện Swagger
     * để bạn có thể dán JWT token vào và test các API Admin.
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .in(SecurityScheme.In.HEADER)
                                .name("Authorization")
                        )
                );
    }
}