package com.example.bus_management.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.bus_management.dto.AuthResponse;
import com.example.bus_management.dto.LoginRequest;
import com.example.bus_management.dto.RefreshTokenRequest;
import com.example.bus_management.model.RefreshToken;
import com.example.bus_management.model.User;
import com.example.bus_management.repository.RefreshTokenRepository;
import com.example.bus_management.repository.UserRepository;
import com.example.bus_management.util.JwtUtil;

/**
 * Service class for handling authentication operations.
 * Manages user login, token generation, and token refresh functionality.
 * 
 * Key responsibilities:
 * 1. Authenticate user credentials against database
 * 2. Generate JWT access and refresh tokens
 * 3. Manage refresh token lifecycle (creation, validation, revocation)
 * 4. Handle token refresh operations
 * 5. Provide user logout functionality
 * 
 * Security features:
 * - Password validation using BCrypt
 * - JWT token generation with expiration
 * - Refresh token storage and validation
 * - Token revocation on logout
 * - Clean up expired tokens
 */
@Service
@Transactional
public class AuthService {

    /**
     * Spring Security's authentication manager for credential validation
     */
    @Autowired
    private AuthenticationManager authenticationManager;

    /**
     * JWT utility for token operations (generation, validation, parsing)
     */
    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Repository for user data access
     */
    @Autowired
    private UserRepository userRepository;

    /**
     * Repository for refresh token data access
     */
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    /**
     * Custom user details service for loading user information
     */
    @Autowired
    private CustomUserDetailsService userDetailsService;

    /**
     * Refresh token expiration time in milliseconds (from configuration)
     */
    @Value("${app.jwt.refresh-token-expiration:604800000}")
    private int refreshTokenExpiration;

    /**
     * Authenticates user credentials and generates authentication tokens.
     * 
     * Process flow:
     * 1. Validate credentials using Spring Security
     * 2. Load user details from database
     * 3. Generate JWT access and refresh tokens
     * 4. Store refresh token in database
     * 5. Return authentication response with tokens and user info
     * 
     * @param loginRequest User credentials (email and password)
     * @return AuthResponse containing tokens and user information
     * @throws RuntimeException if authentication fails
     */
    public AuthResponse authenticate(LoginRequest loginRequest) {
        try {
            // Authenticate user credentials using Spring Security
            // This will throw exception if credentials are invalid
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getEmail(),
                    loginRequest.getPassword()
                )
            );

            // Load user details after successful authentication
            UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getEmail());
            
            // Get the actual User entity for additional information
            User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found after authentication"));

            // Generate JWT access token (short-lived, contains user identity and roles)
            String accessToken = jwtUtil.generateAccessToken(userDetails);
            
            // Generate JWT refresh token (long-lived, for token renewal)
            String refreshTokenJwt = jwtUtil.generateRefreshToken(userDetails);
            
            // Create and store refresh token entity in database
            // This allows for token revocation and tracking
            RefreshToken refreshTokenEntity = new RefreshToken();
            refreshTokenEntity.setUser(user);
            refreshTokenEntity.setToken(refreshTokenJwt);
            refreshTokenEntity.setExpiresAt(LocalDateTime.now().plusSeconds(refreshTokenExpiration / 1000));
            refreshTokenEntity.setRevoked(false);
            
            refreshTokenRepository.save(refreshTokenEntity);

            // Create user info object for response (non-sensitive data only)
            AuthResponse.UserInfo userInfo = new AuthResponse.UserInfo(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole().name(),
                user.isActive()
            );

            // Return authentication response with tokens and user info
            return new AuthResponse(accessToken, refreshTokenJwt, userInfo);

        } catch (Exception e) {
            // Log authentication failure (don't expose internal details)
            throw new RuntimeException("Authentication failed: Invalid credentials");
        }
    }

    /**
     * Refreshes access token using a valid refresh token.
     * 
     * Process flow:
     * 1. Validate refresh token format and signature
     * 2. Check if refresh token exists in database and is not revoked
     * 3. Verify token is not expired
     * 4. Load current user details
     * 5. Generate new access token
     * 6. Return new access token (refresh token remains the same)
     * 
     * @param refreshRequest Contains the refresh token to exchange
     * @return AuthResponse with new access token
     * @throws RuntimeException if refresh token is invalid or expired
     */
    public AuthResponse refreshToken(RefreshTokenRequest refreshRequest) {
        String refreshTokenJwt = refreshRequest.getRefreshToken();

        try {
            // Validate JWT format and extract username
            String username = jwtUtil.extractUsername(refreshTokenJwt);
            
            // Check if refresh token exists in database and is valid
            RefreshToken refreshTokenEntity = refreshTokenRepository.findByToken(refreshTokenJwt)
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

            // Validate refresh token status
            if (refreshTokenEntity.isRevoked()) {
                throw new RuntimeException("Refresh token has been revoked");
            }

            if (refreshTokenEntity.getExpiresAt().isBefore(LocalDateTime.now())) {
                // Clean up expired token
                refreshTokenRepository.delete(refreshTokenEntity);
                throw new RuntimeException("Refresh token has expired");
            }

            // Load current user details (ensures user still exists and is active)
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            
            // Generate new access token with current user information
            String newAccessToken = jwtUtil.generateAccessToken(userDetails);

            // Get user entity for response
            User user = refreshTokenEntity.getUser();
            
            // Create user info for response
            AuthResponse.UserInfo userInfo = new AuthResponse.UserInfo(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole().name(),
                user.isActive()
            );

            // Return response with new access token (keep same refresh token)
            return new AuthResponse(newAccessToken, refreshTokenJwt, userInfo);

        } catch (Exception e) {
            throw new RuntimeException("Failed to refresh token: " + e.getMessage());
        }
    }

    /**
     * Logs out user by revoking their refresh token.
     * This prevents the refresh token from being used to generate new access tokens.
     * 
     * Note: Access tokens cannot be revoked as they are stateless.
     * They will expire naturally after their short lifetime (15 minutes).
     * 
     * @param refreshTokenJwt The refresh token to revoke
     * @throws RuntimeException if token is not found
     */
    public void logout(String refreshTokenJwt) {
        try {
            // Find refresh token in database
            RefreshToken refreshTokenEntity = refreshTokenRepository.findByToken(refreshTokenJwt)
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

            // Mark refresh token as revoked
            refreshTokenEntity.setRevoked(true);
            refreshTokenRepository.save(refreshTokenEntity);

        } catch (Exception e) {
            throw new RuntimeException("Failed to logout: " + e.getMessage());
        }
    }

    /**
     * Cleans up expired refresh tokens from the database.
     * This method should be called periodically to maintain database hygiene.
     * Can be scheduled using @Scheduled annotation or external cron job.
     * 
     * @return Number of expired tokens removed
     */
    public int cleanupExpiredTokens() {
        return refreshTokenRepository.deleteByExpiresAtBefore(LocalDateTime.now());
    }

    /**
     * Revokes all refresh tokens for a specific user.
     * Useful for security purposes (e.g., password change, account compromise).
     * 
     * @param userId The user ID to revoke all tokens for
     * @return Number of tokens revoked
     */
    public int revokeAllUserTokens(Long userId) {
        return refreshTokenRepository.deleteByUserId(userId);
    }

    /**
     * Validates if a refresh token is valid and active.
     * Used for administrative purposes and token health checks.
     * 
     * @param refreshTokenJwt The refresh token to validate
     * @return true if token is valid and active, false otherwise
     */
    public boolean validateRefreshToken(String refreshTokenJwt) {
        try {
            // Check JWT format and expiration
            if (!jwtUtil.validateToken(refreshTokenJwt)) {
                return false;
            }

            // Check database record
            RefreshToken refreshTokenEntity = refreshTokenRepository.findByToken(refreshTokenJwt)
                .orElse(null);

            if (refreshTokenEntity == null) {
                return false;
            }

            // Check if token is revoked or expired
            return !refreshTokenEntity.isRevoked() && 
                   refreshTokenEntity.getExpiresAt().isAfter(LocalDateTime.now());

        } catch (Exception e) {
            return false;
        }
    }
}
