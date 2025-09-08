package com.example.bus_management.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Comprehensive security configuration for the PTFMS application.
 * This configuration implements JWT-based authentication with role-based access control.
 * 
 * Key security features:
 * 1. JWT authentication filter for stateless authentication
 * 2. Method-level security with @PreAuthorize annotations
 * 3. Role-based access control (RBAC) for different user types
 * 4. CORS configuration for cross-origin requests
 * 5. CSRF protection disabled for stateless API
 * 6. Public endpoints for authentication and documentation
 * 
 * Security architecture:
 * - Stateless session management (no server-side sessions)
 * - JWT tokens for authentication and authorization
 * - BCrypt password encoding for secure password storage
 * - Custom authentication filter for JWT processing
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    /**
     * Custom JWT authentication filter for processing JWT tokens
     */
    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    
    /**
     * Configures the main security filter chain.
     * This method sets up:
     * - Public endpoints that don't require authentication
     * - JWT authentication filter placement
     * - Session management policy (stateless)
     * - CSRF and CORS configuration
     * 
     * Filter chain order:
     * 1. CORS filter
     * 2. CSRF filter (disabled)
     * 3. JWT Authentication filter (custom)
     * 4. Username/Password Authentication filter
     * 5. Authorization filters
     * 
     * @param http HttpSecurity configuration object
     * @return Configured SecurityFilterChain
     * @throws Exception if configuration fails
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF protection for stateless API
            // CSRF is not needed for JWT-based authentication
            .csrf(AbstractHttpConfigurer::disable)
            
            // Configure CORS (Cross-Origin Resource Sharing)
            // Allow specific origins to access the API
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            
            // Configure authorization rules for different endpoints
            .authorizeHttpRequests(auth -> auth
                // Public endpoints - no authentication required
                .requestMatchers(
                    "/auth/**",                    // Authentication endpoints
                    "/actuator/**",               // All actuator endpoints
                    "/v3/api-docs/**",            // OpenAPI documentation
                    "/api-docs/**",               // API documentation
                    "/swagger-ui/**",             // Swagger UI
                    "/swagger-ui.html",           // Swagger UI HTML
                    "/swagger",                   // Swagger redirect
                    "/webjars/**",               // Web assets
                    "/custom-api-docs",           // Custom API docs
                    "/custom-swagger-ui",         // Custom Swagger UI
                    "/",                          // Root endpoint
                    "/index.html",                // Static index page
                    "/error"                      // Error pages
                ).permitAll()
                
                // Protected endpoints - require authentication
                .anyRequest().authenticated()
            )
            
            // Configure session management
            // Stateless sessions - no server-side session storage
            // Each request must include valid JWT token
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            
            // Add custom JWT filter before standard authentication filter
            // This ensures JWT tokens are processed before other authentication methods
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
    
    /**
     * Configures CORS (Cross-Origin Resource Sharing) settings.
     * Allows web applications from different domains to access the API.
     * 
     * CORS configuration:
     * - Allowed origins: Configure based on environment
     * - Allowed methods: Standard HTTP methods for REST API
     * - Allowed headers: Authorization, Content-Type, etc.
     * - Credentials: Support for cookies and authentication headers
     * 
     * @return CorsConfigurationSource with CORS settings
     */
    @Bean
    public org.springframework.web.cors.CorsConfigurationSource corsConfigurationSource() {
        org.springframework.web.cors.CorsConfiguration configuration = 
            new org.springframework.web.cors.CorsConfiguration();
        
        // Allow requests from these origins (customize for production)
        configuration.setAllowedOriginPatterns(java.util.List.of(
            "http://localhost:*",     // Local development
            "http://127.0.0.1:*",     // Local IP
            "https://*.yourdomain.com" // Production domain (update as needed)
        ));
        
        // Allow these HTTP methods
        configuration.setAllowedMethods(java.util.List.of(
            "GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"
        ));
        
        // Allow these headers in requests
        configuration.setAllowedHeaders(java.util.List.of(
            "Authorization",          // JWT token header
            "Content-Type",          // Request content type
            "X-Requested-With",      // AJAX requests
            "Accept",                // Response content type
            "Origin",                // Request origin
            "Access-Control-Request-Method",    // CORS preflight
            "Access-Control-Request-Headers"    // CORS preflight
        ));
        
        // Allow credentials (cookies, authorization headers)
        configuration.setAllowCredentials(true);
        
        // Cache preflight requests for 1 hour
        configuration.setMaxAge(3600L);
        
        // Apply CORS configuration to all endpoints
        org.springframework.web.cors.UrlBasedCorsConfigurationSource source = 
            new org.springframework.web.cors.UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        return source;
    }
    
    /**
     * Creates the authentication manager bean.
     * Required for programmatic authentication in AuthService.
     * 
     * The authentication manager:
     * - Processes authentication requests
     * - Coordinates with authentication providers
     * - Validates user credentials
     * - Returns authentication tokens
     * 
     * @param config Authentication configuration
     * @return Configured AuthenticationManager
     * @throws Exception if configuration fails
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
    
    /**
     * Creates a BCrypt password encoder bean.
     * BCrypt is a secure password hashing function with:
     * - Built-in salt generation (prevents rainbow table attacks)
     * - Configurable work factor (computational cost)
     * - Resistance to timing attacks
     * 
     * Default work factor: 10 (good balance of security and performance)
     * Higher values increase security but slow down authentication.
     * 
     * @return BCryptPasswordEncoder for password hashing
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        // Use BCrypt with default work factor (10)
        // Work factor can be increased for higher security:
        // return new BCryptPasswordEncoder(12);
        return new BCryptPasswordEncoder();
    }
}
