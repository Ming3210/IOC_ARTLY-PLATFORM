package com.artly.backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI artlyOpenAPI() {
        return new OpenAPI()
                .info(new Info().title("Artly Platform API")
                        .description("API Documentation for Artly Platform Backend")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("Development Team")
                                .email("contact@artly.com")));
    }
}
