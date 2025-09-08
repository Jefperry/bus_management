package com.example.bus_management.dto;

/**
 * Data Transfer Object for authentication responses.
 * Contains JWT tokens and user information returned after successful login.
 * 
 * This DTO is returned by the login endpoint upon successful authentication,
 * providing the client with necessary tokens for subsequent API calls.
 * 
 * Components:
 * - Access token: Short-lived JWT for API authorization
 * - Refresh token: Long-lived token for obtaining new access tokens
 * - User info: Basic user details for client-side display
 */
public class AuthResponse {

    /**
     * JWT access token for API authorization.
     * Short-lived (15 minutes) and contains user identity and roles.
     * Must be included in Authorization header for protected endpoints.
     */
    private String accessToken;

    /**
     * JWT refresh token for token renewal.
     * Long-lived (7 days) and used only for obtaining new access tokens.
     * Should be stored securely and used only for refresh operations.
     */
    private String refreshToken;

    /**
     * Token type identifier (always "Bearer" for JWT tokens).
     * Indicates how the token should be used in Authorization header.
     */
    private String tokenType = "Bearer";

    /**
     * User information for client-side display and caching.
     * Contains non-sensitive user details.
     */
    private UserInfo user;

    /**
     * Default constructor for JSON serialization
     */
    public AuthResponse() {}

    /**
     * Constructor with all tokens and user info
     * 
     * @param accessToken JWT access token
     * @param refreshToken JWT refresh token
     * @param user User information
     */
    public AuthResponse(String accessToken, String refreshToken, UserInfo user) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.user = user;
    }

    // Getters and Setters

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public UserInfo getUser() {
        return user;
    }

    public void setUser(UserInfo user) {
        this.user = user;
    }

    /**
     * Nested class for user information in authentication response.
     * Contains non-sensitive user details for client-side use.
     */
    public static class UserInfo {
        /**
         * User's unique identifier
         */
        private Long id;

        /**
         * User's email address
         */
        private String email;

        /**
         * User's full name for display
         */
        private String fullName;

        /**
         * User's role in the system (USER, DRIVER, MANAGER)
         */
        private String role;

        /**
         * User account status
         */
        private boolean active;

        /**
         * Default constructor
         */
        public UserInfo() {}

        /**
         * Constructor with all fields
         * 
         * @param id User ID
         * @param email User email
         * @param fullName User full name
         * @param role User role
         * @param active User status
         */
        public UserInfo(Long id, String email, String fullName, String role, boolean active) {
            this.id = id;
            this.email = email;
            this.fullName = fullName;
            this.role = role;
            this.active = active;
        }

        // Getters and Setters

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getFullName() {
            return fullName;
        }

        public void setFullName(String fullName) {
            this.fullName = fullName;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }
    }
}
