package com.example.bus_management.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC configuration for handling Swagger UI redirection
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
}
