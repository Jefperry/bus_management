package com.example.bus_management.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;

/**
 * Configuration class for OpenAPI/Swagger documentation.
 * Sets up comprehensive API documentation with JWT authentication support.
 * 
 * This configuration:
 * 1. Defines API metadata (title, description, version, contact info)
 * 2. Sets up JWT Bearer token authentication scheme
 * 3. Configures security requirements for protected endpoints
 * 4. Defines server information for different environments
 * 
 * The generated documentation will include:
 * - Interactive API explorer (Swagger UI)
 * - Authentication support (JWT Bearer tokens)
 * - Complete endpoint documentation with examples
 * - Security scheme definitions
 */
@Configuration
public class OpenApiConfig {

    /**
     * Application context path from configuration
     */
    @Value("${server.servlet.context-path}")
    private String contextPath;

    /**
     * Configures the OpenAPI documentation with JWT authentication.
     * This creates a comprehensive API specification that includes
     * authentication schemes and security requirements.
     * 
     * @return OpenAPI configuration with JWT security
     */
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                // API Information
                .info(new Info()
                        .title("Public Transport Fleet Management System (PTFMS) API")
                        .description("""
                            ## REST API for Managing Public Transport Fleets
                            
                            This API provides comprehensive functionality for managing:
                            - **User Authentication**: JWT-based login and token refresh
                            - **Vehicle Management**: CRUD operations for fleet vehicles
                            - **Route Management**: Define and manage transport routes
                            - **Driver Operations**: Break logs and driver assignments
                            - **Role-Based Access**: USER, DRIVER, and MANAGER roles
                            
                            ### Authentication
                            This API uses JWT (JSON Web Tokens) for authentication:
                            1. **Login** with email/password to get access and refresh tokens
                            2. **Include** access token in Authorization header: `Bearer <token>`
                            3. **Refresh** expired access tokens using refresh token
                            4. **Logout** to revoke refresh tokens
                            
                            ### Roles and Permissions
                            - **USER/PASSENGER**: Read-only access to vehicles and routes
                            - **DRIVER**: Can manage their own break logs and view assigned vehicles
                            - **MANAGER**: Full administrative access to all resources
                            """)
                        .version("v1.0")
                        .contact(new Contact()
                                .name("Jef Perry")
                                .email("jef.perry@example.com")
                                .url("https://github.com/your-username"))
                        .license(new License()
                                .name("Private License")
                                .url("https://example.com/license")))
                
                // Server Configuration
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080" + contextPath)
                                .description("Local Development Server"),
                        new Server()
                                .url("https://api.ptfms.com" + contextPath)
                                .description("Production Server (Example)")
                ))
                
                // Security Configuration
                .components(new Components()
                        // Define JWT Bearer token security scheme
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("""
                                    **JWT Bearer Token Authentication**
                                    
                                    To authenticate:
                                    1. Login via POST /auth/login with email/password
                                    2. Copy the returned accessToken
                                    3. Click 'Authorize' button above
                                    4. Enter: Bearer <your-access-token>
                                    5. Click 'Authorize' to apply to all requests
                                    
                                    **Token Expiry**: Access tokens expire in 15 minutes.
                                    Use POST /auth/refresh with refreshToken to get new access token.
                                    """)))
                
                // Global Security Requirement
                // This applies JWT authentication to all endpoints by default
                // Individual endpoints can override this with @SecurityRequirement
                .addSecurityItem(new SecurityRequirement()
                        .addList("bearerAuth"));
    }
}
