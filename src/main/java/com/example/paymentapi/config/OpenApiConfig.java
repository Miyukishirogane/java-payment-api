package com.example.paymentapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI paymentApi() {
        return new OpenAPI().info(new Info().title("Payment Transaction API").description("Spring Boot payment transaction API practice project").version("v1"));
    }
}
