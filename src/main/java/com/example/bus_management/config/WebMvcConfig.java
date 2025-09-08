package com.example.bus_management.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Web MVC configuration for handling Swagger UI redirection
 * and providing ObjectMapper bean
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${springdoc.swagger-ui.path}")
    private String swaggerPath;

    /**
     * Configure view controllers to handle redirection to Swagger UI
     * 
     * @param registry ViewControllerRegistry
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // Redirect root to Swagger UI
        registry.addRedirectViewController("/swagger", swaggerPath);
        registry.addRedirectViewController("/api-docs", "/api-docs/swagger-config");
    }

    /**
     * Provide ObjectMapper bean for JSON processing
     * This is needed for Spring Boot 4.0-SNAPSHOT compatibility
     * 
     * @return ObjectMapper instance
     */
    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}
