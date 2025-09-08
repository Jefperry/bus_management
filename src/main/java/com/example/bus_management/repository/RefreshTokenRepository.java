package com.example.bus_management.repository;

import com.example.bus_management.model.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for RefreshToken entity operations
 */
@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    
    /**
     * Find a refresh token by its token value
     * 
     * @param token the token value to search for
     * @return an Optional containing the refresh token if found
     */
    Optional<RefreshToken> findByToken(String token);
    
    /**
     * Find all refresh tokens for a specific user
     * 
     * @param userId the ID of the user
     * @return a list of refresh tokens for the specified user
     */
    List<RefreshToken> findByUserId(Long userId);
    
    /**
     * Delete all expired tokens
     * 
     * @param now the current datetime to compare against
     * @return the number of tokens deleted
     */
    int deleteByExpiresAtBefore(LocalDateTime now);
    
    /**
     * Delete all tokens for a specific user
     * 
     * @param userId the ID of the user
     * @return the number of tokens deleted
     */
    int deleteByUserId(Long userId);
}
