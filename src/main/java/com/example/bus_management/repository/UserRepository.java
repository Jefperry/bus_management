package com.example.bus_management.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.bus_management.model.User;

/**
 * Repository interface for User entity operations.
 * 
 * This repository provides comprehensive data access methods for User entities,
 * supporting various search and filtering operations required for user management.
 * 
 * Query Methods:
 * - findByEmail: Basic user lookup by email address
 * - findByRole: Filter users by their role (DRIVER, MANAGER, USER)
 * - findByIsActive: Filter users by active status
 * - findByRoleAndIsActive: Combined role and status filtering
 * - existsByEmail: Email uniqueness validation
 * 
 * All methods support both List and Page return types for flexible data retrieval.
 * 
 * @author PTFMS Development Team
 * @version 1.0
 * @since Phase 3
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Find a user by their email address.
     * 
     * Email addresses are unique in the system, so this method returns
     * an Optional containing at most one user.
     * 
     * @param email the email to search for
     * @return an Optional containing the user if found
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Check if a user with the given email exists.
     * 
     * This method is useful for validation before creating new users
     * to ensure email uniqueness.
     * 
     * @param email the email to check
     * @return true if a user with the email exists, false otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Find all users with a specific role.
     * 
     * This method is commonly used to retrieve all drivers or all managers
     * for role-specific operations.
     * 
     * @param role the user role to filter by
     * @return list of users with the specified role
     */
    List<User> findByRole(User.Role role);

    /**
     * Find all users with a specific role (paginated).
     * 
     * Paginated version of findByRole for large datasets.
     * 
     * @param role the user role to filter by
     * @param pageable pagination and sorting parameters
     * @return page of users with the specified role
     */
    Page<User> findByRole(User.Role role, Pageable pageable);

    /**
     * Find all users by active status.
     * 
     * This method allows filtering users based on whether they are
     * currently active in the system.
     * 
     * @param isActive the active status to filter by
     * @return list of users with the specified active status
     */
    List<User> findByIsActive(boolean isActive);

    /**
     * Find all users by active status (paginated).
     * 
     * Paginated version of findByIsActive for large datasets.
     * 
     * @param isActive the active status to filter by
     * @param pageable pagination and sorting parameters
     * @return page of users with the specified active status
     */
    Page<User> findByIsActive(boolean isActive, Pageable pageable);

    /**
     * Find all users with a specific role and active status.
     * 
     * This method combines role and status filtering, commonly used
     * to find active drivers or active managers.
     * 
     * @param role the user role to filter by
     * @param isActive the active status to filter by
     * @return list of users matching both criteria
     */
    List<User> findByRoleAndIsActive(User.Role role, boolean isActive);

    /**
     * Find all users with a specific role and active status (paginated).
     * 
     * Paginated version of findByRoleAndIsActive for large datasets.
     * 
     * @param role the user role to filter by
     * @param isActive the active status to filter by
     * @param pageable pagination and sorting parameters
     * @return page of users matching both criteria
     */
    Page<User> findByRoleAndIsActive(User.Role role, boolean isActive, Pageable pageable);

    /**
     * Find users by partial email match.
     * 
     * This method supports search functionality by allowing partial
     * email address matching (case-insensitive).
     * 
     * @param email partial email to search for
     * @param pageable pagination and sorting parameters
     * @return page of users with emails containing the search term
     */
    Page<User> findByEmailContainingIgnoreCase(String email, Pageable pageable);

    /**
     * Find users by partial full name match.
     * 
     * This method supports search functionality by allowing partial
     * full name matching (case-insensitive).
     * 
     * @param fullName partial full name to search for
     * @param pageable pagination and sorting parameters
     * @return page of users with full names containing the search term
     */
    Page<User> findByFullNameContainingIgnoreCase(String fullName, Pageable pageable);
}
