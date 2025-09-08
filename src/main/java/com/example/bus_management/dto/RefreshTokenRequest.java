package com.example.bus_management.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Data Transfer Object for token refresh requests.
 * Contains the refresh token needed to obtain a new access token.
 * 
 * This DTO is used in the refresh endpoint to receive the refresh token
 * and validate it before issuing a new access token.
 * 
 * Security considerations:
 * - Refresh token should be validated for authenticity and expiration
 * - Only valid, non-revoked refresh tokens should be accepted
 * - New access token should maintain the same user context and roles
 */
public class RefreshTokenRequest {

    /**
     * The refresh token to exchange for a new access token.
     * Must be a valid, non-expired, non-revoked JWT refresh token.
     */
    @NotBlank(message = "Refresh token is required")
    private String refreshToken;

    /**
     * Default constructor for JSON deserialization
     */
    public RefreshTokenRequest() {}

    /**
     * Constructor with refresh token
     * 
     * @param refreshToken The refresh token to exchange
     */
    public RefreshTokenRequest(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    // Getters and Setters

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    /**
     * Override toString for logging (exclude token for security)
     * 
     * @return String representation without sensitive data
     */
    @Override
    public String toString() {
        return "RefreshTokenRequest{" +
                "refreshToken='[PROTECTED]'" +
                '}';
    }
}
