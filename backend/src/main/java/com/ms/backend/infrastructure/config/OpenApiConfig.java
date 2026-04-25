package com.ms.backend.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI/Swagger configuration.
 * Provides API documentation endpoint at /swagger-ui.html
 */
@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI customOpenAPI() {

    return new OpenAPI()
            .info(new Info()
                    .title("Limit Order Matching Engine API")
                    .version("1.0.0")
                    .description("REST API for a simplified limit-order matching platform (stock-market style)")
            )
            .addSecurityItem(new SecurityRequirement().addList("Bearer JWT"))
            .components(new io.swagger.v3.oas.models.Components()
                    .addSecuritySchemes("Bearer JWT",
                            new SecurityScheme()
                                    .type(SecurityScheme.Type.HTTP)
                                    .scheme("bearer")
                                    .bearerFormat("JWT")
                                    .description("JWT token")
                    )
            );
}
}
