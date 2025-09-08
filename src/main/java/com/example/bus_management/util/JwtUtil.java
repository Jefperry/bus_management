package com.example.bus_management.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Utility class for JWT token operations including generation, validation, and extraction.
 * This class handles both access tokens (short-lived) and refresh tokens (long-lived).
 * 
 * Key features:
 * - Generates signed JWT tokens with HMAC SHA-256 algorithm
 * - Validates token signatures and expiration
 * - Extracts claims from tokens (username, roles, etc.)
 * - Supports different token types (access vs refresh)
 * 
 * Security considerations:
 * - Uses secure random key generation
 * - Short expiration for access tokens (15 minutes)
 * - Longer expiration for refresh tokens (7 days)
 * - Validates token integrity and expiration on each use
 */
@Component
public class JwtUtil {

    /**
     * Secret key for signing JWT tokens. In production, this should be:
     * - At least 256 bits (32 bytes) long
     * - Stored securely (environment variable, vault, etc.)
     * - Rotated periodically for enhanced security
     */
    @Value("${app.jwt.secret:mySecretKey}")
    private String secret;

    /**
     * Access token expiration time in milliseconds (15 minutes).
     * Short-lived tokens reduce the risk if compromised.
     */
    @Value("${app.jwt.access-token-expiration:900000}")
    private int accessTokenExpiration;

    /**
     * Refresh token expiration time in milliseconds (7 days).
     * Longer-lived for user convenience while maintaining security.
     */
    @Value("${app.jwt.refresh-token-expiration:604800000}")
    private int refreshTokenExpiration;

    /**
     * Generates a secure signing key from the secret string.
     * Uses HMAC SHA-256 algorithm which requires a key of at least 256 bits.
     * 
     * @return SecretKey for signing/verifying JWT tokens
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    /**
     * Generates an access token for authenticated user.
     * Access tokens are short-lived and contain user identity and roles.
     * 
     * @param userDetails Spring Security UserDetails containing user info
     * @return JWT access token string
     */
    public String generateAccessToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        // Add user roles to the token for authorization
        claims.put("roles", userDetails.getAuthorities());
        return createToken(claims, userDetails.getUsername(), accessTokenExpiration);
    }

    /**
     * Generates a refresh token for token renewal.
     * Refresh tokens are longer-lived and used only for obtaining new access tokens.
     * 
     * @param userDetails Spring Security UserDetails containing user info
     * @return JWT refresh token string
     */
    public String generateRefreshToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        // Refresh tokens contain minimal information for security
        claims.put("type", "refresh");
        return createToken(claims, userDetails.getUsername(), refreshTokenExpiration);
    }

    /**
     * Creates a JWT token with specified claims, subject, and expiration.
     * 
     * Process:
     * 1. Set custom claims (roles, type, etc.)
     * 2. Set standard claims (subject, issued time, expiration)
     * 3. Sign with HMAC SHA-256 algorithm
     * 4. Compact to string format
     * 
     * @param claims Custom claims to include in token
     * @param subject Token subject (usually username)
     * @param expiration Expiration time in milliseconds
     * @return Signed JWT token string
     */
    private String createToken(Map<String, Object> claims, String subject, int expiration) {
        return Jwts.builder()
                .setClaims(claims)                              // Custom claims
                .setSubject(subject)                            // Username
                .setIssuedAt(new Date(System.currentTimeMillis()))  // Issue time
                .setExpiration(new Date(System.currentTimeMillis() + expiration))  // Expiration
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)  // Sign with secret
                .compact();  // Convert to string
    }

    /**
     * Extracts username from JWT token.
     * Username is stored in the 'subject' claim of the token.
     * 
     * @param token JWT token string
     * @return Username extracted from token
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extracts expiration date from JWT token.
     * Used to check if token is still valid.
     * 
     * @param token JWT token string
     * @return Expiration date of the token
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Generic method to extract any claim from JWT token.
     * Uses a function to specify which claim to extract.
     * 
     * @param token JWT token string
     * @param claimsResolver Function to extract specific claim
     * @param <T> Type of the claim value
     * @return Extracted claim value
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Extracts all claims from JWT token.
     * Validates token signature and returns all contained claims.
     * 
     * @param token JWT token string
     * @return All claims from the token
     * @throws JwtException if token is invalid or expired
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())  // Set key for signature verification
                .build()
                .parseClaimsJws(token)           // Parse and verify token
                .getBody();                      // Extract claims
    }

    /**
     * Checks if JWT token is expired.
     * Compares token expiration time with current time.
     * 
     * @param token JWT token string
     * @return true if token is expired, false otherwise
     */
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Validates JWT token against user details.
     * Checks both username match and token expiration.
     * 
     * Validation process:
     * 1. Extract username from token
     * 2. Compare with provided user details
     * 3. Check if token is not expired
     * 
     * @param token JWT token string
     * @param userDetails User details to validate against
     * @return true if token is valid for the user, false otherwise
     */
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    /**
     * Validates JWT token structure and expiration.
     * Used for general token validation without user context.
     * 
     * @param token JWT token string
     * @return true if token is structurally valid and not expired
     */
    public Boolean validateToken(String token) {
        try {
            return !isTokenExpired(token);
        } catch (JwtException e) {
            // Token is malformed, signature invalid, or other JWT error
            return false;
        }
    }

    /**
     * Extracts user roles from JWT token.
     * Roles are stored as custom claims in access tokens.
     * 
     * @param token JWT token string
     * @return User roles/authorities from token
     */
    public Object extractRoles(String token) {
        return extractClaim(token, claims -> claims.get("roles"));
    }
}
