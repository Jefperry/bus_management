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

import com.example.bus_management.model.Vehicle;
import com.example.bus_management.service.VehicleService;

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
 * REST Controller for vehicle management operations.
 * Provides comprehensive CRUD operations and search functionality for fleet vehicles.
 * 
 * This controller implements role-based access control:
 * - GET operations: Accessible to all authenticated users (USER, DRIVER, MANAGER)
 * - POST/PUT/DELETE operations: Restricted to MANAGER role only
 * 
 * All endpoints require JWT authentication via Bearer token.
 * 
 * Features:
 * - Full CRUD operations for vehicles
 * - Advanced search and filtering capabilities
 * - Pagination support for large datasets
 * - Comprehensive error handling and validation
 * - OpenAPI documentation with security annotations
 * 
 * Base path: /vehicles
 * 
 * @author PTFMS Development Team
 * @version 1.0
 * @since Phase 2
 */
@RestController
@RequestMapping("/vehicles")
@Tag(name = "Vehicles", description = "Vehicle fleet management operations")
@SecurityRequirement(name = "bearerAuth")
public class VehicleController {

    /**
     * Vehicle service for handling business logic operations
     */
    @Autowired
    private VehicleService vehicleService;

    /**
     * Retrieves all vehicles with pagination support.
     * 
     * This endpoint supports pagination and sorting to handle large vehicle fleets efficiently.
     * Default page size is 20 vehicles. Results are sorted by vehicle ID by default.
     * 
     * Access: All authenticated users (USER, DRIVER, MANAGER)
     * 
     * @param page Page number (0-based, default: 0)
     * @param size Page size (default: 20, max: 100)
     * @param sortBy Field to sort by (default: id)
     * @param sortDir Sort direction (asc/desc, default: asc)
     * @return Paginated list of vehicles
     */
    @GetMapping
    @Operation(
        summary = "Get all vehicles", 
        description = "Retrieve paginated list of all vehicles in the fleet"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Vehicles retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Page.class)
            )
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Authentication required",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Access denied",
            content = @Content(mediaType = "application/json")
        )
    })
    @PreAuthorize("hasAnyRole('USER', 'DRIVER', 'MANAGER')")
    public ResponseEntity<Page<Vehicle>> getAllVehicles(
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            
            @Parameter(description = "Page size (max 100)")
            @RequestParam(defaultValue = "20") int size,
            
            @Parameter(description = "Field to sort by")
            @RequestParam(defaultValue = "id") String sortBy,
            
            @Parameter(description = "Sort direction (asc/desc)")
            @RequestParam(defaultValue = "asc") String sortDir
    ) {
        try {
            // Validate page size limits
            if (size > 100) size = 100;
            if (size < 1) size = 1;
            
            // Create sort direction
            Sort.Direction direction = sortDir.equalsIgnoreCase("desc") 
                ? Sort.Direction.DESC 
                : Sort.Direction.ASC;
            
            // Create pageable object
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
            
            // Get paginated vehicles
            Page<Vehicle> vehicles = vehicleService.getAllVehicles(pageable);
            
            return ResponseEntity.ok(vehicles);
            
        } catch (Exception e) {
            // Log error and return 500
            throw new RuntimeException("Failed to retrieve vehicles: " + e.getMessage());
        }
    }

    /**
     * Retrieves a specific vehicle by its ID.
     * 
     * Access: All authenticated users (USER, DRIVER, MANAGER)
     * 
     * @param id Vehicle ID
     * @return Vehicle details
     */
    @GetMapping("/{id}")
    @Operation(
        summary = "Get vehicle by ID", 
        description = "Retrieve detailed information about a specific vehicle"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Vehicle found",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Vehicle.class)
            )
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "Vehicle not found",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Authentication required",
            content = @Content(mediaType = "application/json")
        )
    })
    @PreAuthorize("hasAnyRole('USER', 'DRIVER', 'MANAGER')")
    public ResponseEntity<Vehicle> getVehicleById(
            @Parameter(description = "Vehicle ID", required = true)
            @PathVariable Long id
    ) {
        try {
            Vehicle vehicle = vehicleService.getVehicleById(id);
            return ResponseEntity.ok(vehicle);
            
        } catch (RuntimeException e) {
            // Vehicle not found - return 404
            throw new RuntimeException("Vehicle not found with ID: " + id);
        }
    }

    /**
     * Creates a new vehicle in the fleet.
     * 
     * Only managers can add new vehicles to the fleet.
     * The vehicle data is validated before creation.
     * 
     * Access: MANAGER role only
     * 
     * @param vehicle Vehicle data to create
     * @return Created vehicle with assigned ID
     */
    @PostMapping
    @Operation(
        summary = "Create new vehicle", 
        description = "Add a new vehicle to the fleet (Manager only)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201", 
            description = "Vehicle created successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Vehicle.class)
            )
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "Invalid vehicle data",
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
            description = "Vehicle with license plate already exists",
            content = @Content(mediaType = "application/json")
        )
    })
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Vehicle> createVehicle(
            @Parameter(description = "Vehicle data", required = true)
            @Valid @RequestBody Vehicle vehicle
    ) {
        try {
            Vehicle createdVehicle = vehicleService.createVehicle(vehicle);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdVehicle);
            
        } catch (RuntimeException e) {
            // Business logic error (duplicate license plate, etc.)
            throw new RuntimeException("Failed to create vehicle: " + e.getMessage());
        }
    }

    /**
     * Updates an existing vehicle.
     * 
     * Only managers can update vehicle information.
     * Partial updates are supported - only provided fields will be updated.
     * 
     * Access: MANAGER role only
     * 
     * @param id Vehicle ID to update
     * @param vehicle Updated vehicle data
     * @return Updated vehicle
     */
    @PutMapping("/{id}")
    @Operation(
        summary = "Update vehicle", 
        description = "Update existing vehicle information (Manager only)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Vehicle updated successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Vehicle.class)
            )
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "Invalid vehicle data",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "Vehicle not found",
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
    public ResponseEntity<Vehicle> updateVehicle(
            @Parameter(description = "Vehicle ID", required = true)
            @PathVariable Long id,
            
            @Parameter(description = "Updated vehicle data", required = true)
            @Valid @RequestBody Vehicle vehicle
    ) {
        try {
            Vehicle updatedVehicle = vehicleService.updateVehicle(id, vehicle);
            return ResponseEntity.ok(updatedVehicle);
            
        } catch (RuntimeException e) {
            // Vehicle not found or business logic error
            throw new RuntimeException("Failed to update vehicle: " + e.getMessage());
        }
    }

    /**
     * Deletes a vehicle from the fleet.
     * 
     * Only managers can delete vehicles.
     * This is a soft delete - the vehicle is marked as inactive rather than physically deleted.
     * 
     * Access: MANAGER role only
     * 
     * @param id Vehicle ID to delete
     * @return Success confirmation
     */
    @DeleteMapping("/{id}")
    @Operation(
        summary = "Delete vehicle", 
        description = "Remove vehicle from fleet (Manager only)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Vehicle deleted successfully",
            content = @Content(mediaType = "text/plain")
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "Vehicle not found",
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
            description = "Cannot delete vehicle currently in use",
            content = @Content(mediaType = "application/json")
        )
    })
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<String> deleteVehicle(
            @Parameter(description = "Vehicle ID", required = true)
            @PathVariable Long id
    ) {
        try {
            vehicleService.deleteVehicle(id);
            return ResponseEntity.ok("Vehicle deleted successfully");
            
        } catch (RuntimeException e) {
            // Vehicle not found or cannot be deleted
            throw new RuntimeException("Failed to delete vehicle: " + e.getMessage());
        }
    }

    /**
     * Searches vehicles by license plate.
     * 
     * Performs partial matching - returns vehicles whose license plates contain the search term.
     * Search is case-insensitive.
     * 
     * Access: All authenticated users (USER, DRIVER, MANAGER)
     * 
     * @param licensePlate License plate to search for
     * @return List of matching vehicles
     */
    @GetMapping("/search/license-plate")
    @Operation(
        summary = "Search vehicles by license plate", 
        description = "Find vehicles with matching license plate (partial match)"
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
    public ResponseEntity<List<Vehicle>> searchByLicensePlate(
            @Parameter(description = "License plate to search for", required = true)
            @RequestParam String licensePlate
    ) {
        try {
            // Validate search parameter
            if (licensePlate == null || licensePlate.trim().isEmpty()) {
                throw new RuntimeException("License plate parameter is required");
            }
            
            List<Vehicle> vehicles = vehicleService.findByLicensePlateContaining(licensePlate.trim());
            return ResponseEntity.ok(vehicles);
            
        } catch (Exception e) {
            throw new RuntimeException("Search failed: " + e.getMessage());
        }
    }

    /**
     * Filters vehicles by status.
     * 
     * Returns all vehicles with the specified status (ACTIVE, IN_MAINTENANCE, etc.).
     * 
     * Access: All authenticated users (USER, DRIVER, MANAGER)
     * 
     * @param status Vehicle status to filter by
     * @return List of vehicles with the specified status
     */
    @GetMapping("/filter/status")
    @Operation(
        summary = "Filter vehicles by status", 
        description = "Get all vehicles with a specific status"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Filtering completed successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = List.class)
            )
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "Invalid vehicle status",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Authentication required",
            content = @Content(mediaType = "application/json")
        )
    })
    @PreAuthorize("hasAnyRole('USER', 'DRIVER', 'MANAGER')")
    public ResponseEntity<List<Vehicle>> filterByStatus(
            @Parameter(description = "Vehicle status", required = true)
            @RequestParam Vehicle.VehicleStatus status
    ) {
        try {
            List<Vehicle> vehicles = vehicleService.findByStatus(status);
            return ResponseEntity.ok(vehicles);
            
        } catch (Exception e) {
            throw new RuntimeException("Filter failed: " + e.getMessage());
        }
    }

    /**
     * Gets all available vehicles (not assigned to routes).
     * 
     * Returns vehicles that are currently available for route assignment.
     * Useful for route planning and vehicle assignment operations.
     * 
     * Access: All authenticated users (USER, DRIVER, MANAGER)
     * 
     * @return List of available vehicles
     */
    @GetMapping("/available")
    @Operation(
        summary = "Get available vehicles", 
        description = "Get all vehicles available for route assignment"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Available vehicles retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = List.class)
            )
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Authentication required",
            content = @Content(mediaType = "application/json")
        )
    })
    @PreAuthorize("hasAnyRole('USER', 'DRIVER', 'MANAGER')")
    public ResponseEntity<List<Vehicle>> getAvailableVehicles() {
        try {
            List<Vehicle> availableVehicles = vehicleService.findAvailableVehicles();
            return ResponseEntity.ok(availableVehicles);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to retrieve available vehicles: " + e.getMessage());
        }
    }

    /**
     * Gets vehicles assigned to a specific route.
     * 
     * Returns all vehicles currently assigned to the specified route ID.
     * 
     * Access: All authenticated users (USER, DRIVER, MANAGER)
     * 
     * @param routeId Route ID to search for
     * @return List of vehicles assigned to the route
     */
    @GetMapping("/route/{routeId}")
    @Operation(
        summary = "Get vehicles by route", 
        description = "Get all vehicles assigned to a specific route"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Route vehicles retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = List.class)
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
    public ResponseEntity<List<Vehicle>> getVehiclesByRoute(
            @Parameter(description = "Route ID", required = true)
            @PathVariable Long routeId
    ) {
        try {
            List<Vehicle> routeVehicles = vehicleService.findByRouteId(routeId);
            return ResponseEntity.ok(routeVehicles);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to retrieve route vehicles: " + e.getMessage());
        }
    }

    /**
     * Assigns a driver to a vehicle.
     * 
     * Creates a primary driver assignment for the specified vehicle.
     * Only managers can assign drivers to vehicles.
     * 
     * Access: MANAGER role only
     * 
     * @param vehicleId Vehicle ID to assign driver to
     * @param driverId Driver ID to assign
     * @return Updated vehicle with driver assignment
     */
    @PostMapping("/{vehicleId}/assign-driver/{driverId}")
    @Operation(
        summary = "Assign driver to vehicle", 
        description = "Assign a primary driver to a vehicle (Manager only)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Driver assigned successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Vehicle.class)
            )
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "Vehicle or driver not found",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "Invalid driver assignment",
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
    public ResponseEntity<Vehicle> assignDriver(
            @Parameter(description = "Vehicle ID", required = true)
            @PathVariable Long vehicleId,
            
            @Parameter(description = "Driver ID", required = true)
            @PathVariable Long driverId
    ) {
        try {
            Vehicle updatedVehicle = vehicleService.assignDriver(vehicleId, driverId);
            return ResponseEntity.ok(updatedVehicle);
            
        } catch (Exception e) {
            throw new RuntimeException("Driver assignment failed: " + e.getMessage());
        }
    }

    /**
     * Unassigns the driver from a vehicle.
     * 
     * Removes the primary driver assignment from the specified vehicle.
     * Only managers can unassign drivers from vehicles.
     * 
     * Access: MANAGER role only
     * 
     * @param vehicleId Vehicle ID to unassign driver from
     * @return Updated vehicle without driver assignment
     */
    @DeleteMapping("/{vehicleId}/unassign-driver")
    @Operation(
        summary = "Unassign driver from vehicle", 
        description = "Remove driver assignment from a vehicle (Manager only)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Driver unassigned successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Vehicle.class)
            )
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "Vehicle not found",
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
    public ResponseEntity<Vehicle> unassignDriver(
            @Parameter(description = "Vehicle ID", required = true)
            @PathVariable Long vehicleId
    ) {
        try {
            Vehicle updatedVehicle = vehicleService.unassignDriver(vehicleId);
            return ResponseEntity.ok(updatedVehicle);
            
        } catch (Exception e) {
            throw new RuntimeException("Driver unassignment failed: " + e.getMessage());
        }
    }

    /**
     * Assigns a route to a vehicle.
     * 
     * Creates a route assignment for the specified vehicle.
     * Only managers can assign routes to vehicles.
     * 
     * Access: MANAGER role only
     * 
     * @param vehicleId Vehicle ID to assign route to
     * @param routeId Route ID to assign
     * @return Updated vehicle with route assignment
     */
    @PostMapping("/{vehicleId}/assign-route/{routeId}")
    @Operation(
        summary = "Assign route to vehicle", 
        description = "Assign a route to a vehicle (Manager only)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Route assigned successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Vehicle.class)
            )
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "Vehicle or route not found",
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
    public ResponseEntity<Vehicle> assignRoute(
            @Parameter(description = "Vehicle ID", required = true)
            @PathVariable Long vehicleId,
            
            @Parameter(description = "Route ID", required = true)
            @PathVariable Long routeId
    ) {
        try {
            Vehicle updatedVehicle = vehicleService.assignRoute(vehicleId, routeId);
            return ResponseEntity.ok(updatedVehicle);
            
        } catch (Exception e) {
            throw new RuntimeException("Route assignment failed: " + e.getMessage());
        }
    }

    /**
     * Unassigns the route from a vehicle.
     * 
     * Removes the route assignment from the specified vehicle.
     * Only managers can unassign routes from vehicles.
     * 
     * Access: MANAGER role only
     * 
     * @param vehicleId Vehicle ID to unassign route from
     * @return Updated vehicle without route assignment
     */
    @DeleteMapping("/{vehicleId}/unassign-route")
    @Operation(
        summary = "Unassign route from vehicle", 
        description = "Remove route assignment from a vehicle (Manager only)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Route unassigned successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Vehicle.class)
            )
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "Vehicle not found",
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
    public ResponseEntity<Vehicle> unassignRoute(
            @Parameter(description = "Vehicle ID", required = true)
            @PathVariable Long vehicleId
    ) {
        try {
            Vehicle updatedVehicle = vehicleService.unassignRoute(vehicleId);
            return ResponseEntity.ok(updatedVehicle);
            
        } catch (Exception e) {
            throw new RuntimeException("Route unassignment failed: " + e.getMessage());
        }
    }
}
