package com.example.bus_management.controller;

import com.example.bus_management.dto.ApiResponse;
import com.example.bus_management.dto.PublicRouteResponse;
import com.example.bus_management.dto.PublicRouteSearchRequest;
import com.example.bus_management.dto.PublicVehicleResponse;
import com.example.bus_management.dto.PublicVehicleSearchRequest;
import com.example.bus_management.service.PublicRouteService;
import com.example.bus_management.service.PublicVehicleService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * Public REST Controller for passenger-accessible endpoints.
 * 
 * This controller provides read-only access to vehicle and route information
 * for passengers (users with USER role). All endpoints return only public
 * information without sensitive data like driver details or internal IDs.
 * 
 * Features:
 * - View active vehicles and their assigned routes
 * - Search and filter vehicles by various criteria
 * - Browse available routes and service information
 * - Pagination support for large datasets
 * 
 * Security:
 * - Requires USER role (passengers) or higher
 * - Only returns ACTIVE vehicles
 * - No sensitive information exposed
 * 
 * @author PTFMS Development Team
 * @version 1.0
 * @since Phase 4
 */
@RestController
@RequestMapping("/public")
@Tag(name = "Public API", description = "Public endpoints for passengers to view vehicles and routes")
@SecurityRequirement(name = "bearerAuth")
public class PublicController {

    @Autowired
    private PublicVehicleService publicVehicleService;

    @Autowired
    private PublicRouteService publicRouteService;

    // ========================================
    // VEHICLE ENDPOINTS
    // ========================================

    /**
     * Get all active vehicles with pagination.
     */
    @GetMapping("/vehicles")
    @PreAuthorize("hasRole('USER') or hasRole('DRIVER') or hasRole('MANAGER')")
    @Operation(summary = "Get all active vehicles", description = "Retrieve a paginated list of all active vehicles")
    public ResponseEntity<ApiResponse<Page<PublicVehicleResponse>>> getAllVehicles(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort criteria") @RequestParam(defaultValue = "id,asc") String sort) {

        // Validate and create pagination
        size = Math.min(size, 100); // Max 100 items per page
        Sort sortObj = createSortFromString(sort);
        Pageable pageable = PageRequest.of(page, size, sortObj);

        Page<PublicVehicleResponse> vehicles = publicVehicleService.getAllActiveVehicles(pageable);
        
        return ResponseEntity.ok(ApiResponse.success("Active vehicles retrieved successfully", vehicles));
    }

    /**
     * Get a specific vehicle by ID.
     */
    @GetMapping("/vehicles/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('DRIVER') or hasRole('MANAGER')")
    @Operation(summary = "Get vehicle by ID", description = "Retrieve detailed information about a specific vehicle")
    public ResponseEntity<ApiResponse<PublicVehicleResponse>> getVehicleById(
            @Parameter(description = "Vehicle ID") @PathVariable Long id) {

        Optional<PublicVehicleResponse> vehicle = publicVehicleService.getActiveVehicleById(id);
        
        if (vehicle.isPresent()) {
            return ResponseEntity.ok(ApiResponse.success("Vehicle retrieved successfully", vehicle.get()));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Search vehicles with filtering criteria.
     */
    @GetMapping("/vehicles/search")
    @PreAuthorize("hasRole('USER') or hasRole('DRIVER') or hasRole('MANAGER')")
    @Operation(summary = "Search vehicles", description = "Search and filter vehicles by route, capacity, model, etc.")
    public ResponseEntity<ApiResponse<Page<PublicVehicleResponse>>> searchVehicles(
            @Valid @ModelAttribute PublicVehicleSearchRequest searchRequest,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort criteria") @RequestParam(defaultValue = "id,asc") String sort) {

        // Validate and create pagination
        size = Math.min(size, 100);
        Sort sortObj = createSortFromString(sort);
        Pageable pageable = PageRequest.of(page, size, sortObj);

        Page<PublicVehicleResponse> vehicles = publicVehicleService.searchVehicles(searchRequest, pageable);
        
        return ResponseEntity.ok(ApiResponse.success("Vehicle search completed successfully", vehicles));
    }

    /**
     * Get vehicles assigned to a specific route.
     */
    @GetMapping("/routes/{routeId}/vehicles")
    @PreAuthorize("hasRole('USER') or hasRole('DRIVER') or hasRole('MANAGER')")
    @Operation(summary = "Get vehicles by route", description = "Retrieve all active vehicles assigned to a specific route")
    public ResponseEntity<ApiResponse<Page<PublicVehicleResponse>>> getVehiclesByRoute(
            @Parameter(description = "Route ID") @PathVariable Long routeId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort criteria") @RequestParam(defaultValue = "plateNumber,asc") String sort) {

        size = Math.min(size, 100);
        Sort sortObj = createSortFromString(sort);
        Pageable pageable = PageRequest.of(page, size, sortObj);

        Page<PublicVehicleResponse> vehicles = publicVehicleService.getVehiclesByRoute(routeId, pageable);
        
        return ResponseEntity.ok(ApiResponse.success("Route vehicles retrieved successfully", vehicles));
    }

    // ========================================
    // ROUTE ENDPOINTS
    // ========================================

    /**
     * Get all routes with pagination.
     */
    @GetMapping("/routes")
    @PreAuthorize("hasRole('USER') or hasRole('DRIVER') or hasRole('MANAGER')")
    @Operation(summary = "Get all routes", description = "Retrieve a paginated list of all available routes")
    public ResponseEntity<ApiResponse<Page<PublicRouteResponse>>> getAllRoutes(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort criteria") @RequestParam(defaultValue = "code,asc") String sort,
            @Parameter(description = "Include vehicle information") @RequestParam(defaultValue = "false") boolean includeVehicles) {

        size = Math.min(size, 100);
        Sort sortObj = createSortFromString(sort);
        Pageable pageable = PageRequest.of(page, size, sortObj);

        Page<PublicRouteResponse> routes;
        if (includeVehicles) {
            routes = publicRouteService.getAllRoutesWithVehicles(pageable);
        } else {
            routes = publicRouteService.getAllRoutes(pageable);
        }
        
        return ResponseEntity.ok(ApiResponse.success("Routes retrieved successfully", routes));
    }

    /**
     * Get a specific route by ID.
     */
    @GetMapping("/routes/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('DRIVER') or hasRole('MANAGER')")
    @Operation(summary = "Get route by ID", description = "Retrieve detailed information about a specific route")
    public ResponseEntity<ApiResponse<PublicRouteResponse>> getRouteById(
            @Parameter(description = "Route ID") @PathVariable Long id,
            @Parameter(description = "Include vehicle information") @RequestParam(defaultValue = "false") boolean includeVehicles) {

        Optional<PublicRouteResponse> route;
        if (includeVehicles) {
            route = publicRouteService.getRouteByIdWithVehicles(id);
        } else {
            route = publicRouteService.getRouteById(id);
        }
        
        if (route.isPresent()) {
            return ResponseEntity.ok(ApiResponse.success("Route retrieved successfully", route.get()));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Search routes with filtering criteria.
     */
    @GetMapping("/routes/search")
    @PreAuthorize("hasRole('USER') or hasRole('DRIVER') or hasRole('MANAGER')")
    @Operation(summary = "Search routes", description = "Search and filter routes by code, name, etc.")
    public ResponseEntity<ApiResponse<Page<PublicRouteResponse>>> searchRoutes(
            @Valid @ModelAttribute PublicRouteSearchRequest searchRequest,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort criteria") @RequestParam(defaultValue = "code,asc") String sort) {

        size = Math.min(size, 100);
        Sort sortObj = createSortFromString(sort);
        Pageable pageable = PageRequest.of(page, size, sortObj);

        Page<PublicRouteResponse> routes = publicRouteService.searchRoutes(searchRequest, pageable);
        
        return ResponseEntity.ok(ApiResponse.success("Route search completed successfully", routes));
    }

    // ========================================
    // UTILITY METHODS
    // ========================================

    /**
     * Create Sort object from string representation.
     * 
     * @param sortStr Sort string in format "field,direction"
     * @return Sort object
     */
    private Sort createSortFromString(String sortStr) {
        try {
            String[] sortParts = sortStr.split(",");
            String field = sortParts[0];
            Sort.Direction direction = sortParts.length > 1 && "desc".equalsIgnoreCase(sortParts[1])
                    ? Sort.Direction.DESC
                    : Sort.Direction.ASC;
            return Sort.by(direction, field);
        } catch (Exception e) {
            // Default sort if parsing fails
            return Sort.by(Sort.Direction.ASC, "id");
        }
    }
}