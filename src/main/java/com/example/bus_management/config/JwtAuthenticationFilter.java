package com.example.bus_management.config;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.bus_management.util.JwtUtil;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * JWT Authentication Filter that processes JWT tokens from HTTP requests.
 * This filter intercepts every HTTP request to check for valid JWT tokens
 * and sets up Spring Security authentication context if valid.
 * 
 * Key responsibilities:
 * 1. Extract JWT token from Authorization header
 * 2. Validate token signature and expiration
 * 3. Load user details from database
 * 4. Set authentication in Spring Security context
 * 5. Allow request to proceed with authenticated user
 * 
 * Filter execution flow:
 * Request → JWT Filter → Other Security Filters → Controller
 * 
 * This filter extends OncePerRequestFilter to ensure it's executed
 * exactly once per request, avoiding duplicate processing.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /**
     * JWT utility service for token operations (validation, parsing, etc.)
     */
    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Spring Security service to load user details from database.
     * Used to get full user information after token validation.
     */
    @Autowired
    private UserDetailsService userDetailsService;

    /**
     * Core filter method that processes each HTTP request.
     * Executes JWT authentication logic for every incoming request.
     * 
     * Process flow:
     * 1. Extract Authorization header from request
     * 2. Check if header contains Bearer token
     * 3. Extract and validate JWT token
     * 4. Load user details and set authentication context
     * 5. Continue filter chain
     * 
     * @param request HTTP request containing potential JWT token
     * @param response HTTP response (not modified in this filter)
     * @param filterChain Filter chain to continue request processing
     * @throws ServletException if servlet-related error occurs
     * @throws IOException if I/O error occurs during processing
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // Extract Authorization header from request
        // Format expected: "Bearer <jwt-token>"
        final String authorizationHeader = request.getHeader("Authorization");

        String username = null;
        String jwt = null;

        // Check if Authorization header exists and starts with "Bearer "
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            // Extract JWT token by removing "Bearer " prefix (7 characters)
            jwt = authorizationHeader.substring(7);
            try {
                // Extract username from JWT token
                // This also validates token structure and signature
                username = jwtUtil.extractUsername(jwt);
            } catch (Exception e) {
                // Log token extraction failure (invalid format, expired, etc.)
                logger.warn("Failed to extract username from JWT token: " + e.getMessage());
            }
        }

        // Proceed with authentication if:
        // 1. Username was successfully extracted from token
        // 2. No authentication is currently set in security context
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // Load full user details from database using extracted username
            // This ensures we have current user information and authorities
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);

            // Validate JWT token against loaded user details
            // Checks username match and token expiration
            if (jwtUtil.validateToken(jwt, userDetails)) {

                // Create authentication token with user details and authorities
                // No credentials needed since JWT validation already confirmed identity
                UsernamePasswordAuthenticationToken authToken = 
                    new UsernamePasswordAuthenticationToken(
                        userDetails,                    // Principal (user)
                        null,                          // Credentials (not needed after JWT validation)
                        userDetails.getAuthorities()   // Authorities/roles for authorization
                    );

                // Set additional authentication details from the request
                // Includes IP address, session ID, etc. for audit purposes
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // Set authentication in Spring Security context
                // This makes the user "logged in" for this request
                SecurityContextHolder.getContext().setAuthentication(authToken);

                logger.debug("Successfully authenticated user: " + username);
            } else {
                // Token validation failed (expired, tampered, user changed, etc.)
                logger.warn("JWT token validation failed for user: " + username);
            }
        }

        // Continue with the filter chain regardless of authentication status
        // Non-authenticated requests may still access public endpoints
        filterChain.doFilter(request, response);
    }

    /**
     * Determines if this filter should be skipped for specific requests.
     * Override this method to exclude certain paths from JWT processing.
     * 
     * Current implementation processes all requests, but this can be
     * customized to skip public endpoints like /auth/login, /health, etc.
     * 
     * @param request HTTP request to evaluate
     * @return true to skip filter, false to process
     * @throws ServletException if servlet-related error occurs
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        // Process all requests by default
        // Could be customized to skip public endpoints:
        // String path = request.getRequestURI();
        // return path.startsWith("/auth/") || path.equals("/health");
        return false;
    }
}
