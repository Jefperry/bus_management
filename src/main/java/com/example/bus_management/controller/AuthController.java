package com.example.bus_management.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bus_management.dto.AuthResponse;
import com.example.bus_management.dto.LoginRequest;
import com.example.bus_management.dto.RefreshTokenRequest;
import com.example.bus_management.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * REST Controller for authentication operations.
 * Provides endpoints for user login, token refresh, and logout functionality.
 * 
 * This controller handles:
 * 1. User authentication with email/password
 * 2. JWT token generation and refresh
 * 3. User logout and token revocation
 * 
 * All endpoints return consistent JSON responses and proper HTTP status codes.
 * Input validation is performed using Bean Validation annotations.
 * 
 * Base path: /auth
 */
@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "Authentication and authorization operations")
public class AuthController {

    /**
     * Authentication service for handling login, refresh, and logout operations
     */
    @Autowired
    private AuthService authService;

    /**
     * Authenticates user credentials and returns JWT tokens.
     * 
     * This endpoint validates user email and password, then generates:
     * - Access token (short-lived, 15 minutes) for API authorization
     * - Refresh token (long-lived, 7 days) for token renewal
     * 
     * Process:
     * 1. Validate request format and required fields
     * 2. Authenticate credentials against database
     * 3. Generate JWT access and refresh tokens
     * 4. Return tokens and user information
     * 
     * @param loginRequest User credentials (email and password)
     * @return AuthResponse containing tokens and user info
     */
    @PostMapping("/login")
    @Operation(
        summary = "User login", 
        description = "Authenticate user credentials and return JWT tokens"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Login successful",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = AuthResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "Invalid request format or missing fields",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Invalid credentials",
            content = @Content(mediaType = "application/json")
        )
    })
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            // Authenticate user and generate tokens
            AuthResponse authResponse = authService.authenticate(loginRequest);
            
            // Return successful authentication response
            return ResponseEntity.ok(authResponse);
            
        } catch (RuntimeException e) {
            // Authentication failed - return 401 Unauthorized
            // Note: Don't expose internal error details for security
            throw new RuntimeException("Invalid email or password");
        }
    }

    /**
     * Refreshes access token using a valid refresh token.
     * 
     * This endpoint allows clients to obtain a new access token
     * without requiring the user to log in again. The refresh token
     * must be valid, non-expired, and not revoked.
     * 
     * Process:
     * 1. Validate refresh token format
     * 2. Check token exists in database and is active
     * 3. Verify token has not expired
     * 4. Generate new access token
     * 5. Return new access token (refresh token unchanged)
     * 
     * @param refreshRequest Contains the refresh token to exchange
     * @return AuthResponse with new access token
     */
    @PostMapping("/refresh")
    @Operation(
        summary = "Refresh access token", 
        description = "Exchange refresh token for new access token"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Token refresh successful",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = AuthResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "Invalid request format or missing refresh token",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Invalid, expired, or revoked refresh token",
            content = @Content(mediaType = "application/json")
        )
    })
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest refreshRequest) {
        try {
            // Refresh access token using provided refresh token
            AuthResponse authResponse = authService.refreshToken(refreshRequest);
            
            // Return new access token
            return ResponseEntity.ok(authResponse);
            
        } catch (RuntimeException e) {
            // Refresh failed - return 401 Unauthorized
            throw new RuntimeException("Invalid or expired refresh token");
        }
    }

    /**
     * Logs out user by revoking their refresh token.
     * 
     * This endpoint revokes the provided refresh token, preventing
     * it from being used to generate new access tokens. The access
     * token cannot be revoked (stateless) but will expire naturally.
     * 
     * Process:
     * 1. Validate refresh token format
     * 2. Find token in database
     * 3. Mark token as revoked
     * 4. Return success confirmation
     * 
     * Security note: Even if the refresh token is invalid, we return
     * success to avoid information disclosure about token validity.
     * 
     * @param refreshRequest Contains the refresh token to revoke
     * @return Success message
     */
    @PostMapping("/logout")
    @Operation(
        summary = "User logout", 
        description = "Revoke refresh token and log out user"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Logout successful",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = String.class)
            )
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "Invalid request format",
            content = @Content(mediaType = "application/json")
        )
    })
    public ResponseEntity<String> logout(@Valid @RequestBody RefreshTokenRequest refreshRequest) {
        try {
            // Revoke refresh token
            authService.logout(refreshRequest.getRefreshToken());
            
            // Return success message
            return ResponseEntity.ok("Logout successful");
            
        } catch (RuntimeException e) {
            // Return success even if token is invalid (security consideration)
            // This prevents token enumeration attacks
            return ResponseEntity.ok("Logout successful");
        }
    }

    /**
     * Health check endpoint for authentication service.
     * Returns simple confirmation that auth endpoints are accessible.
     * 
     * This endpoint can be used by:
     * - Load balancers for health checks
     * - Monitoring systems for service availability
     * - Development/testing for connectivity verification
     * 
     * @return Simple health status message
     */
    @GetMapping("/health")
    @Operation(
        summary = "Authentication service health check", 
        description = "Check if authentication service is available"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Authentication service is healthy",
            content = @Content(
                mediaType = "text/plain",
                schema = @Schema(type = "string")
            )
        )
    })
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Authentication service is healthy");
    }
}
