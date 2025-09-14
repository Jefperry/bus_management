package com.example.bus_management.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.bus_management.dto.ApiResponse;
import com.example.bus_management.model.User;
import com.example.bus_management.service.CustomUserDetailsService;
import com.example.bus_management.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * REST Controller for User and Driver Management operations.
 * 
 * This controller provides comprehensive endpoints for managing users in the system,
 * with special focus on driver management functionality. It supports:
 * 
 * Driver Management:
 * - CRUD operations for drivers (users with DRIVER role)
 * - Driver listing and filtering
 * - Driver status management (active/inactive)
 * - Driver assignment readiness checks
 * 
 * User Management:
 * - Full user lifecycle management
 * - Role-based access control
 * - Password management
 * - User search and filtering
 * - Management reporting and statistics
 * 
 * Security:
 * - JWT token authentication required for all endpoints
 * - Role-based authorization (MANAGER role required for most operations)
 * - Drivers can view their own information
 * 
 * All endpoints return standardized JSON responses with proper HTTP status codes.
 * Comprehensive audit logging is performed for all operations.
 * 
 * @author PTFMS Development Team
 * @version 1.0
 * @since Phase 3
 */
@RestController
@RequestMapping("/api/users")
@Tag(name = "User Management", description = "User and Driver management operations")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    /**
     * Service layer for user management operations
     */
    @Autowired
    private UserService userService;

    // ===========================
    // USER PROFILE ENDPOINTS
    // ===========================

    /**
     * Gets current user's profile information.
     * Any authenticated user can access their own profile data.
     * 
     * @return Current user's profile information
     */
    @GetMapping("/me")
    @Operation(
        summary = "Get current user profile", 
        description = "Retrieve profile information for the currently authenticated user"
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Profile retrieved successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User not authenticated")
    })
    public ResponseEntity<ApiResponse<UserProfileResponse>> getCurrentUser() {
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

        return ResponseEntity.ok(new ApiResponse<>(
            true,
            "Profile retrieved successfully",
            response,
            Map.of("userId", response.getId())
        ));
    }

    // ===========================
    // DRIVER-SPECIFIC ENDPOINTS
    // ===========================

    /**
     * Get all drivers in the system.
     * 
     * This endpoint returns all users with DRIVER role, regardless of status.
     * Useful for comprehensive driver management and reporting.
     * 
     * @return ResponseEntity containing list of all drivers
     */
    @GetMapping("/drivers")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
        summary = "Get all drivers",
        description = "Retrieve all users with DRIVER role for management purposes"
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Drivers retrieved successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied - Manager role required")
    })
    public ResponseEntity<ApiResponse<List<User>>> getAllDrivers() {
        List<User> drivers = userService.getAllDrivers();
        return ResponseEntity.ok(new ApiResponse<>(
            true, 
            "Drivers retrieved successfully", 
            drivers,
            Map.of("total", drivers.size())
        ));
    }

    /**
     * Get all active drivers.
     * 
     * This endpoint returns only active drivers who are available for
     * vehicle assignments and route operations.
     * 
     * @return ResponseEntity containing list of active drivers
     */
    @GetMapping("/drivers/active")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
        summary = "Get active drivers",
        description = "Retrieve all active drivers available for assignments"
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Active drivers retrieved successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied - Manager role required")
    })
    public ResponseEntity<ApiResponse<List<User>>> getActiveDrivers() {
        List<User> activeDrivers = userService.getActiveDrivers();
        return ResponseEntity.ok(new ApiResponse<>(
            true, 
            "Active drivers retrieved successfully", 
            activeDrivers,
            Map.of("total", activeDrivers.size())
        ));
    }

    /**
     * Create a new driver.
     * 
     * This endpoint creates a new user with DRIVER role.
     * The role is automatically set to DRIVER regardless of input.
     * 
     * @param createRequest Request containing user details and password
     * @return ResponseEntity containing created driver information
     */
    @PostMapping("/drivers")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
        summary = "Create new driver",
        description = "Create a new user with DRIVER role"
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Driver created successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input data"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Email already exists"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied - Manager role required")
    })
    public ResponseEntity<ApiResponse<User>> createDriver(@RequestBody CreateUserRequest createRequest) {
        // Force role to DRIVER for this endpoint
        createRequest.getUser().setRole(User.Role.DRIVER);
        
        User createdDriver = userService.createUser(createRequest.getUser(), createRequest.getPassword());
        
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(
            true, 
            "Driver created successfully", 
            createdDriver,
            Map.of("userId", createdDriver.getId(), "role", "DRIVER")
        ));
    }

    /**
     * Get driver-specific information for the current user.
     * Only accessible by users with DRIVER role.
     * 
     * @return Driver-specific information
     */
    @GetMapping("/driver-info")
    @PreAuthorize("hasRole('DRIVER')")
    @Operation(
        summary = "Get driver information", 
        description = "Retrieve driver-specific information (Driver only)"
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Driver information retrieved successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User not authenticated"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied - Driver role required")
    })
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDriverInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetailsService.CustomUserPrincipal userPrincipal = 
            (CustomUserDetailsService.CustomUserPrincipal) authentication.getPrincipal();
        
        User driver = userPrincipal.getUser();
        Map<String, Object> driverInfo = Map.of(
            "driverId", driver.getId(),
            "fullName", driver.getFullName() != null ? driver.getFullName() : "",
            "email", driver.getEmail(),
            "status", driver.isActive() ? "ACTIVE" : "INACTIVE",
            "memberSince", driver.getCreatedAt()
        );
        
        return ResponseEntity.ok(new ApiResponse<>(
            true,
            "Driver information retrieved successfully",
            driverInfo,
            Map.of("driverId", driver.getId())
        ));
    }

    // ===========================
    // GENERAL USER ENDPOINTS
    // ===========================

    /**
     * Get all users with pagination.
     * 
     * This endpoint provides paginated access to all users in the system
     * with sorting and filtering capabilities.
     * 
     * @param page Page number (0-based)
     * @param size Page size
     * @param sortBy Field to sort by
     * @param sortDir Sort direction (asc/desc)
     * @param role Filter by user role
     * @param active Filter by active status
     * @return ResponseEntity containing paginated user list
     */
    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
        summary = "Get all users",
        description = "Retrieve paginated list of all users with filtering options"
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Users retrieved successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied - Manager role required")
    })
    public ResponseEntity<ApiResponse<Page<User>>> getAllUsers(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort field") @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "asc") String sortDir,
            @Parameter(description = "Filter by role") @RequestParam(required = false) User.Role role,
            @Parameter(description = "Filter by active status") @RequestParam(required = false) Boolean active) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                   Sort.by(sortBy).descending() : 
                   Sort.by(sortBy).ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<User> users = userService.searchUsers(null, role, active, pageable);
        
        return ResponseEntity.ok(new ApiResponse<>(
            true, 
            "Users retrieved successfully", 
            users,
            Map.of(
                "totalElements", users.getTotalElements(),
                "totalPages", users.getTotalPages(),
                "currentPage", users.getNumber(),
                "hasNext", users.hasNext(),
                "hasPrevious", users.hasPrevious()
            )
        ));
    }

    /**
     * Get a specific user by ID.
     * 
     * This endpoint retrieves detailed information about a specific user.
     * Users can access their own information, managers can access any user.
     * 
     * @param userId ID of the user to retrieve
     * @return ResponseEntity containing user information
     */
    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('MANAGER') or #userId == authentication.principal.user.id")
    @Operation(
        summary = "Get user by ID",
        description = "Retrieve detailed information about a specific user"
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User retrieved successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<ApiResponse<User>> getUserById(
            @Parameter(description = "User ID") @PathVariable Long userId) {
        
        User user = userService.findUserById(userId);
        return ResponseEntity.ok(new ApiResponse<>(
            true, 
            "User retrieved successfully", 
            user,
            Map.of("userId", userId)
        ));
    }

    /**
     * Create a new user.
     * 
     * This endpoint allows managers to create new users with any role.
     * For creating drivers specifically, use the /drivers endpoint.
     * 
     * @param createRequest Request containing user details and password
     * @return ResponseEntity containing created user information
     */
    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
        summary = "Create new user",
        description = "Create a new user with specified role and details"
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "User created successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input data"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Email already exists"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied - Manager role required")
    })
    public ResponseEntity<ApiResponse<User>> createUser(@RequestBody CreateUserRequest createRequest) {
        User createdUser = userService.createUser(createRequest.getUser(), createRequest.getPassword());
        
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(
            true, 
            "User created successfully", 
            createdUser,
            Map.of(
                "userId", createdUser.getId(), 
                "role", createdUser.getRole().toString()
            )
        ));
    }

    /**
     * Update an existing user.
     * 
     * This endpoint allows managers to update user information.
     * Password updates are handled separately for security.
     * 
     * @param userId ID of the user to update
     * @param updatedUser User entity with updated information
     * @return ResponseEntity containing updated user information
     */
    @PutMapping("/{userId}")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
        summary = "Update user",
        description = "Update user information (excluding password)"
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User updated successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input data"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Email already exists"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied - Manager role required")
    })
    public ResponseEntity<ApiResponse<User>> updateUser(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @RequestBody User updatedUser) {
        
        User user = userService.updateUser(userId, updatedUser);
        return ResponseEntity.ok(new ApiResponse<>(
            true, 
            "User updated successfully", 
            user,
            Map.of("userId", userId)
        ));
    }

    /**
     * Update user password.
     * 
     * This endpoint allows managers to update user passwords securely.
     * Separate endpoint ensures password changes are explicitly intentional.
     * 
     * @param userId ID of the user to update password for
     * @param passwordRequest Request containing new password
     * @return ResponseEntity with success confirmation
     */
    @PatchMapping("/{userId}/password")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
        summary = "Update user password",
        description = "Update user password securely"
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Password updated successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid password"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied - Manager role required")
    })
    public ResponseEntity<ApiResponse<String>> updateUserPassword(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @RequestBody PasswordUpdateRequest passwordRequest) {
        
        userService.updateUserPassword(userId, passwordRequest.getNewPassword());
        return ResponseEntity.ok(new ApiResponse<>(
            true, 
            "Password updated successfully", 
            "Password has been updated securely",
            Map.of("userId", userId)
        ));
    }

    /**
     * Deactivate a user account.
     * 
     * This endpoint performs a soft delete by marking the user as inactive.
     * All historical data is preserved for audit purposes.
     * 
     * @param userId ID of the user to deactivate
     * @return ResponseEntity with success confirmation
     */
    @PatchMapping("/{userId}/deactivate")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
        summary = "Deactivate user",
        description = "Deactivate user account (soft delete)"
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User deactivated successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied - Manager role required")
    })
    public ResponseEntity<ApiResponse<String>> deactivateUser(
            @Parameter(description = "User ID") @PathVariable Long userId) {
        
        userService.deactivateUser(userId);
        return ResponseEntity.ok(new ApiResponse<>(
            true, 
            "User deactivated successfully", 
            "User account has been deactivated",
            Map.of("userId", userId, "status", "INACTIVE")
        ));
    }

    /**
     * Reactivate a user account.
     * 
     * This endpoint reactivates a previously deactivated user account.
     * 
     * @param userId ID of the user to reactivate
     * @return ResponseEntity with success confirmation
     */
    @PatchMapping("/{userId}/reactivate")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
        summary = "Reactivate user",
        description = "Reactivate a previously deactivated user account"
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User reactivated successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied - Manager role required")
    })
    public ResponseEntity<ApiResponse<String>> reactivateUser(
            @Parameter(description = "User ID") @PathVariable Long userId) {
        
        userService.reactivateUser(userId);
        return ResponseEntity.ok(new ApiResponse<>(
            true, 
            "User reactivated successfully", 
            "User account has been reactivated",
            Map.of("userId", userId, "status", "ACTIVE")
        ));
    }

    /**
     * Search users by criteria.
     * 
     * This endpoint provides flexible search capabilities for user management.
     * Supports filtering by email, role, and active status.
     * 
     * @param email Partial email to search for
     * @param role User role filter
     * @param active Active status filter
     * @param page Page number
     * @param size Page size
     * @param sortBy Sort field
     * @param sortDir Sort direction
     * @return ResponseEntity containing search results
     */
    @GetMapping("/search")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
        summary = "Search users",
        description = "Search users by various criteria with pagination"
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Search completed successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied - Manager role required")
    })
    public ResponseEntity<ApiResponse<Page<User>>> searchUsers(
            @Parameter(description = "Partial email to search") @RequestParam(required = false) String email,
            @Parameter(description = "Filter by role") @RequestParam(required = false) User.Role role,
            @Parameter(description = "Filter by active status") @RequestParam(required = false) Boolean active,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort field") @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "asc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                   Sort.by(sortBy).descending() : 
                   Sort.by(sortBy).ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<User> results = userService.searchUsers(email, role, active, pageable);
        
        return ResponseEntity.ok(new ApiResponse<>(
            true, 
            "Search completed successfully", 
            results,
            Map.of(
                "searchCriteria", Map.of(
                    "email", email != null ? email : "",
                    "role", role != null ? role.toString() : "",
                    "active", active != null ? active.toString() : ""
                ),
                "totalResults", results.getTotalElements()
            )
        ));
    }

    /**
     * Get user management statistics.
     * 
     * This endpoint provides aggregate statistics about users
     * for management reporting and dashboard purposes.
     * 
     * @return ResponseEntity containing user statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
        summary = "Get user statistics",
        description = "Retrieve aggregate user statistics for reporting"
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Statistics retrieved successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied - Manager role required")
    })
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserStatistics() {
        Map<String, Object> statistics = userService.getUserStatistics();
        
        return ResponseEntity.ok(new ApiResponse<>(
            true, 
            "Statistics retrieved successfully", 
            statistics,
            Map.of("generatedAt", System.currentTimeMillis())
        ));
    }

    /**
     * Get user dashboard information.
     * Accessible by any authenticated user.
     * 
     * @return Dashboard information for the current user
     */
    @GetMapping("/dashboard")
    @PreAuthorize("isAuthenticated()")
    @Operation(
        summary = "Get user dashboard", 
        description = "Retrieve dashboard information for any authenticated user"
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Dashboard information retrieved successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User not authenticated")
    })
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserDashboard() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetailsService.CustomUserPrincipal userPrincipal = 
            (CustomUserDetailsService.CustomUserPrincipal) authentication.getPrincipal();
        
        User user = userPrincipal.getUser();
        Map<String, Object> dashboardInfo = Map.of(
            "welcomeMessage", "Welcome, " + (user.getFullName() != null ? user.getFullName() : user.getEmail()),
            "role", user.getRole().toString(),
            "status", user.isActive() ? "ACTIVE" : "INACTIVE",
            "lastLogin", System.currentTimeMillis()
        );
        
        return ResponseEntity.ok(new ApiResponse<>(
            true,
            "Dashboard information retrieved successfully",
            dashboardInfo,
            Map.of("userId", user.getId())
        ));
    }

    // ===========================
    // REQUEST/RESPONSE CLASSES
    // ===========================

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

    /**
     * Request class for creating new users with password.
     */
    public static class CreateUserRequest {
        private User user;
        private String password;
        
        // Constructors
        public CreateUserRequest() {}
        
        public CreateUserRequest(User user, String password) {
            this.user = user;
            this.password = password;
        }
        
        // Getters and setters
        public User getUser() { return user; }
        public void setUser(User user) { this.user = user; }
        
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    /**
     * Request class for password updates.
     */
    public static class PasswordUpdateRequest {
        private String newPassword;
        
        // Constructors
        public PasswordUpdateRequest() {}
        
        public PasswordUpdateRequest(String newPassword) {
            this.newPassword = newPassword;
        }
        
        // Getters and setters
        public String getNewPassword() { return newPassword; }
        public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
    }
}
