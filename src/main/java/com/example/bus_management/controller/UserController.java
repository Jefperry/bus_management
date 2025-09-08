package com.example.bus_management.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bus_management.service.CustomUserDetailsService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * REST Controller for user operations.
 * Provides endpoints for user profile management and user administration.
 * 
 * This controller demonstrates role-based access control (RBAC) using:
 * - @PreAuthorize annotations for method-level security
 * - Different access levels for different user roles
 * - Secure user profile operations
 * 
 * Access levels:
 * - Any authenticated user: Can view their own profile
 * - Manager role: Can view all users and manage user accounts
 * 
 * Base path: /users
 */
@RestController
@RequestMapping("/users")
@Tag(name = "Users", description = "User profile and management operations")
public class UserController {

    /**
     * Gets current user's profile information.
     * Any authenticated user can access their own profile data.
     * 
     * This endpoint:
     * 1. Extracts user information from security context
     * 2. Returns non-sensitive user details
     * 3. Demonstrates how to access authenticated user data
     * 
     * @return Current user's profile information
     */
    @GetMapping("/me")
    @Operation(
        summary = "Get current user profile", 
        description = "Retrieve profile information for the currently authenticated user",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Profile retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = UserProfileResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "User not authenticated",
            content = @Content(mediaType = "application/json")
        )
    })
    public ResponseEntity<UserProfileResponse> getCurrentUser() {
        // Get current authentication from security context
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("User not authenticated");
        }

        // Extract user details from authentication principal
        CustomUserDetailsService.CustomUserPrincipal userPrincipal = 
            (CustomUserDetailsService.CustomUserPrincipal) authentication.getPrincipal();
        
        // Create response with non-sensitive user information
        UserProfileResponse response = new UserProfileResponse(
            userPrincipal.getUser().getId(),
            userPrincipal.getUser().getEmail(),
            userPrincipal.getUser().getFullName(),
            userPrincipal.getUser().getRole().name(),
            userPrincipal.getUser().isActive(),
            userPrincipal.getUser().getCreatedAt(),
            userPrincipal.getUser().getUpdatedAt()
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Gets all users in the system.
     * Only accessible by users with MANAGER role.
     * 
     * This endpoint demonstrates:
     * - Role-based access control with @PreAuthorize
     * - Manager-only functionality
     * - How to restrict sensitive operations
     * 
     * @return List of all users (for managers only)
     */
    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
        summary = "Get all users", 
        description = "Retrieve list of all users in the system (Manager only)",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Users retrieved successfully",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "User not authenticated",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Access denied - Manager role required",
            content = @Content(mediaType = "application/json")
        )
    })
    public ResponseEntity<String> getAllUsers() {
        // This is a placeholder implementation
        // In a real application, this would return a list of all users
        return ResponseEntity.ok("List of all users - Manager access confirmed");
    }

    /**
     * Endpoint accessible only by drivers.
     * Demonstrates role-specific functionality.
     * 
     * @return Driver-specific information
     */
    @GetMapping("/driver-info")
    @PreAuthorize("hasRole('DRIVER')")
    @Operation(
        summary = "Get driver information", 
        description = "Retrieve driver-specific information (Driver only)",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Driver information retrieved successfully",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "User not authenticated",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Access denied - Driver role required",
            content = @Content(mediaType = "application/json")
        )
    })
    public ResponseEntity<String> getDriverInfo() {
        // This is a placeholder implementation
        // In a real application, this would return driver-specific data
        return ResponseEntity.ok("Driver-specific information - Driver access confirmed");
    }

    /**
     * Endpoint accessible by any authenticated user.
     * Demonstrates general authenticated access.
     * 
     * @return General user information
     */
    @GetMapping("/dashboard")
    @PreAuthorize("isAuthenticated()")
    @Operation(
        summary = "Get user dashboard", 
        description = "Retrieve dashboard information for any authenticated user",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Dashboard information retrieved successfully",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "User not authenticated",
            content = @Content(mediaType = "application/json")
        )
    })
    public ResponseEntity<String> getUserDashboard() {
        // Get current user for personalized dashboard
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        return ResponseEntity.ok("Dashboard for user: " + username);
    }

    /**
     * Data Transfer Object for user profile response.
     * Contains non-sensitive user information for API responses.
     */
    public static class UserProfileResponse {
        private final Long id;
        private final String email;
        private final String fullName;
        private final String role;
        private final boolean active;
        private final java.time.LocalDateTime createdAt;
        private final java.time.LocalDateTime updatedAt;

        public UserProfileResponse(Long id, String email, String fullName, String role, 
                                 boolean active, java.time.LocalDateTime createdAt, 
                                 java.time.LocalDateTime updatedAt) {
            this.id = id;
            this.email = email;
            this.fullName = fullName;
            this.role = role;
            this.active = active;
            this.createdAt = createdAt;
            this.updatedAt = updatedAt;
        }

        // Getters
        public Long getId() { return id; }
        public String getEmail() { return email; }
        public String getFullName() { return fullName; }
        public String getRole() { return role; }
        public boolean isActive() { return active; }
        public java.time.LocalDateTime getCreatedAt() { return createdAt; }
        public java.time.LocalDateTime getUpdatedAt() { return updatedAt; }
    }
}
