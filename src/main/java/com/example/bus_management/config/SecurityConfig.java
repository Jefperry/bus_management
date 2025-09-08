package com.example.bus_management.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Basic security configuration for the PTFMS application.
 * This is a minimal configuration to get started and will be expanded in Phase 2.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    /**
     * Configures the security filter chain with basic settings.
     * This will be expanded in Phase 2 with JWT authentication and proper role-based access control.
     * 
     * @param http the HttpSecurity to configure
     * @return the configured SecurityFilterChain
     * @throws Exception if an error occurs during configuration
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable) // Disable CSRF for now, will be configured properly in Phase 2
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/v3/api-docs/**", "/api-docs/**", "/v3/api-docs.yaml", 
                                 "/swagger-ui/**", "/swagger-ui.html", "/swagger", "/health", 
                                 "/webjars/**", "/custom-api-docs", "/custom-swagger-ui").permitAll()
                .anyRequest().authenticated()
            )
            .httpBasic(basic -> {}) // Use HTTP Basic authentication for now
            ;
        
        return http.build();
    }
    
    /**
     * Creates a BCryptPasswordEncoder bean for password encoding.
     * 
     * @return a BCryptPasswordEncoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
