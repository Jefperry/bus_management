package com.example.bus_management.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.bus_management.model.Route;
import com.example.bus_management.service.RouteService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * REST Controller for route management operations.
 * Provides comprehensive CRUD operations and search functionality for transport routes.
 * 
 * This controller implements role-based access control:
 * - GET operations: Accessible to all authenticated users (USER, DRIVER, MANAGER)
 * - POST/PUT/DELETE operations: Restricted to MANAGER role only
 * 
 * All endpoints require JWT authentication via Bearer token.
 * 
 * Features:
 * - Full CRUD operations for routes
 * - Search functionality by route name
 * - Pagination support for large datasets
 * - Service hours validation and management
 * - Route code uniqueness checking
 * - Comprehensive error handling and validation
 * - OpenAPI documentation with security annotations
 * 
 * Base path: /routes
 * 
 * @author PTFMS Development Team
 * @version 1.0
 * @since Phase 2
 */
@RestController
@RequestMapping("/routes")
@Tag(name = "Routes", description = "Transport route management operations")
@SecurityRequirement(name = "bearerAuth")
public class RouteController {

    private final RouteService routeService;

    @Autowired
    public RouteController(RouteService routeService) {
        this.routeService = routeService;
    }

    /**
     * Retrieves a paginated list of all routes.
     * 
     * Returns routes with pagination support. Results are sorted by route code
     * for consistent ordering. This endpoint is accessible to all authenticated users.
     * 
     * Access: All authenticated users (USER, DRIVER, MANAGER)
     * 
     * @param page Page number (0-based, default: 0)
     * @param size Number of routes per page (default: 20, max: 100)
     * @param sort Sort criteria in format: property,direction (e.g., "code,asc")
     * @return Paginated list of routes
     */
    @GetMapping
    @Operation(
        summary = "Get all routes", 
        description = "Retrieve paginated list of all transport routes"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Routes retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Page.class)
            )
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Authentication required",
            content = @Content(mediaType = "application/json")
        )
    })
    @PreAuthorize("hasAnyRole('USER', 'DRIVER', 'MANAGER')")
    public ResponseEntity<Page<Route>> getAllRoutes(
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            
            @Parameter(description = "Page size (max 100)", example = "20")
            @RequestParam(defaultValue = "20") int size,
            
            @Parameter(description = "Sort criteria (property,direction)", example = "code,asc")
            @RequestParam(defaultValue = "code,asc") String sort
    ) {
        try {
            // Parse sort parameter
            String[] sortParams = sort.split(",");
            String sortBy = sortParams.length > 0 ? sortParams[0] : "code";
            String sortDir = sortParams.length > 1 ? sortParams[1] : "asc";
            
            Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? 
                Sort.Direction.DESC : Sort.Direction.ASC;
            
            // Limit page size to prevent performance issues
            int validatedSize = Math.min(size, 100);
            
            Pageable pageable = PageRequest.of(page, validatedSize, Sort.by(direction, sortBy));
            Page<Route> routes = routeService.getAllRoutes(pageable);
            
            return ResponseEntity.ok(routes);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to retrieve routes: " + e.getMessage());
        }
    }

    /**
     * Retrieves a specific route by its ID.
     * 
     * Returns detailed information for a single route identified by its ID.
     * This endpoint is accessible to all authenticated users.
     * 
     * Access: All authenticated users (USER, DRIVER, MANAGER)
     * 
     * @param id Route ID
     * @return Route entity
     */
    @GetMapping("/{id}")
    @Operation(
        summary = "Get route by ID", 
        description = "Retrieve a specific route by its ID"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Route retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Route.class)
            )
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "Route not found",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Authentication required",
            content = @Content(mediaType = "application/json")
        )
    })
    @PreAuthorize("hasAnyRole('USER', 'DRIVER', 'MANAGER')")
    public ResponseEntity<Route> getRouteById(
            @Parameter(description = "Route ID", required = true)
            @PathVariable Long id
    ) {
        try {
            Route route = routeService.findRouteById(id);
            return ResponseEntity.ok(route);
            
        } catch (Exception e) {
            throw new RuntimeException("Route retrieval failed: " + e.getMessage());
        }
    }

    /**
     * Creates a new transport route.
     * 
     * Only managers can add new routes to the system.
     * The route data is validated before creation, including:
     * - Route code uniqueness
     * - Service hours JSON format validation
     * - Required field validation
     * 
     * Access: MANAGER role only
     * 
     * @param route Route data to create
     * @return Created route with assigned ID
     */
    @PostMapping
    @Operation(
        summary = "Create new route", 
        description = "Add a new transport route to the system (Manager only)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201", 
            description = "Route created successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Route.class)
            )
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "Invalid route data",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Authentication required",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Manager access required",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "409", 
            description = "Route with code already exists",
            content = @Content(mediaType = "application/json")
        )
    })
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Route> createRoute(
            @Parameter(description = "Route data", required = true)
            @Valid @RequestBody Route route
    ) {
        try {
            Route createdRoute = routeService.createRoute(route);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdRoute);
            
        } catch (Exception e) {
            throw new RuntimeException("Route creation failed: " + e.getMessage());
        }
    }

    /**
     * Updates an existing transport route.
     * 
     * Only managers can update routes.
     * All route data validation is performed, including:
     * - Route code uniqueness (if changed)
     * - Service hours JSON format validation
     * - Required field validation
     * 
     * Access: MANAGER role only
     * 
     * @param id Route ID to update
     * @param route Updated route data
     * @return Updated route entity
     */
    @PutMapping("/{id}")
    @Operation(
        summary = "Update route", 
        description = "Update an existing transport route (Manager only)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Route updated successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Route.class)
            )
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "Invalid route data",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "Route not found",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Authentication required",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Manager access required",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "409", 
            description = "Route code already exists",
            content = @Content(mediaType = "application/json")
        )
    })
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Route> updateRoute(
            @Parameter(description = "Route ID", required = true)
            @PathVariable Long id,
            
            @Parameter(description = "Updated route data", required = true)
            @Valid @RequestBody Route route
    ) {
        try {
            Route updatedRoute = routeService.updateRoute(id, route);
            return ResponseEntity.ok(updatedRoute);
            
        } catch (Exception e) {
            throw new RuntimeException("Route update failed: " + e.getMessage());
        }
    }

    /**
     * Deletes a transport route from the system.
     * 
     * Only managers can delete routes.
     * The system validates that the route can be safely deleted
     * (no active vehicle assignments).
     * 
     * Access: MANAGER role only
     * 
     * @param id Route ID to delete
     * @return Success confirmation
     */
    @DeleteMapping("/{id}")
    @Operation(
        summary = "Delete route", 
        description = "Remove a transport route from the system (Manager only)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Route deleted successfully",
            content = @Content(mediaType = "text/plain")
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "Route not found",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Authentication required",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Manager access required",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "409", 
            description = "Cannot delete route with active assignments",
            content = @Content(mediaType = "application/json")
        )
    })
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<String> deleteRoute(
            @Parameter(description = "Route ID", required = true)
            @PathVariable Long id
    ) {
        try {
            routeService.deleteRoute(id);
            return ResponseEntity.ok("Route deleted successfully");
            
        } catch (Exception e) {
            throw new RuntimeException("Route deletion failed: " + e.getMessage());
        }
    }

    /**
     * Searches for routes by name.
     * 
     * Performs a case-insensitive search for routes containing the specified
     * text in their name. Returns all matching routes.
     * 
     * Access: All authenticated users (USER, DRIVER, MANAGER)
     * 
     * @param name Text to search for in route names
     * @return List of matching routes
     */
    @GetMapping("/search")
    @Operation(
        summary = "Search routes by name", 
        description = "Search for routes containing specified text in their name"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Search completed successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = List.class)
            )
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "Invalid search parameters",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Authentication required",
            content = @Content(mediaType = "application/json")
        )
    })
    @PreAuthorize("hasAnyRole('USER', 'DRIVER', 'MANAGER')")
    public ResponseEntity<List<Route>> searchRoutesByName(
            @Parameter(description = "Text to search for in route names", required = true)
            @RequestParam String name
    ) {
        try {
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("Search name cannot be empty");
            }
            
            List<Route> routes = routeService.searchRoutesByName(name.trim());
            return ResponseEntity.ok(routes);
            
        } catch (Exception e) {
            throw new RuntimeException("Route search failed: " + e.getMessage());
        }
    }

    /**
     * Gets a route by its unique code.
     * 
     * Returns route information based on the route code rather than ID.
     * Useful for systems that reference routes by their business identifier.
     * 
     * Access: All authenticated users (USER, DRIVER, MANAGER)
     * 
     * @param code Route code to search for
     * @return Route entity
     */
    @GetMapping("/code/{code}")
    @Operation(
        summary = "Get route by code", 
        description = "Retrieve a route by its unique code"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Route retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Route.class)
            )
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "Route not found",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Authentication required",
            content = @Content(mediaType = "application/json")
        )
    })
    @PreAuthorize("hasAnyRole('USER', 'DRIVER', 'MANAGER')")
    public ResponseEntity<Route> getRouteByCode(
            @Parameter(description = "Route code", required = true)
            @PathVariable String code
    ) {
        try {
            Route route = routeService.findRouteByCode(code);
            return ResponseEntity.ok(route);
            
        } catch (Exception e) {
            throw new RuntimeException("Route retrieval failed: " + e.getMessage());
        }
    }

    /**
     * Checks if a route code is available for use.
     * 
     * Utility endpoint to check route code availability before creating
     * a new route. Useful for form validation in frontend applications.
     * 
     * Access: MANAGER role only (route creation context)
     * 
     * @param code Route code to check
     * @return Availability status
     */
    @GetMapping("/check-code/{code}")
    @Operation(
        summary = "Check route code availability", 
        description = "Check if a route code is available for use (Manager only)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Code availability checked",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Authentication required",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Manager access required",
            content = @Content(mediaType = "application/json")
        )
    })
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Boolean> checkRouteCodeAvailability(
            @Parameter(description = "Route code to check", required = true)
            @PathVariable String code
    ) {
        try {
            boolean available = routeService.isRouteCodeAvailable(code);
            return ResponseEntity.ok(available);
            
        } catch (Exception e) {
            throw new RuntimeException("Code availability check failed: " + e.getMessage());
        }
    }
}
