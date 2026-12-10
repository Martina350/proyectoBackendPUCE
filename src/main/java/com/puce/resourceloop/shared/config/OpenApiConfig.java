package com.puce.resourceloop.shared.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Metadatos de la documentación OpenAPI. */
@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI resourceLoopOpenApi() {
        return new OpenAPI().info(new Info().title("ResourceLoop API").version("v1"));
    }
}
