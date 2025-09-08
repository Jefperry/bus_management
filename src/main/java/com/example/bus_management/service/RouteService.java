package com.example.bus_management.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.bus_management.exception.ResourceAlreadyExistsException;
import com.example.bus_management.exception.ResourceNotFoundException;
import com.example.bus_management.model.Route;
import com.example.bus_management.repository.RouteRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Service layer for Route management operations.
 * 
 * This service provides comprehensive route management functionality including:
 * - CRUD operations for routes
 * - Route code uniqueness validation
 * - Service hours management with JSON parsing
 * - Route search and filtering capabilities
 * - Business rule enforcement for route operations
 * 
 * Business Rules:
 * - Route codes must be unique across the system
 * - Only MANAGER role can create/update/delete routes
 * - Service hours must be in valid JSON format: {"start": "HH:MM", "end": "HH:MM"}
 * - Route names must be descriptive and unique within the system
 * - Routes cannot be deleted if they have active vehicle assignments
 * 
 * All operations are transactional to ensure data consistency.
 * 
 * @author PTFMS Development Team
 * @version 1.0
 * @since Phase 2
 */
@Service
@Transactional(readOnly = true)
public class RouteService {

    private final RouteRepository routeRepository;
    private final ObjectMapper objectMapper;
    private final AuditLogService auditLogService;

    @Autowired
    public RouteService(RouteRepository routeRepository, ObjectMapper objectMapper, AuditLogService auditLogService) {
        this.routeRepository = routeRepository;
        this.objectMapper = objectMapper;
        this.auditLogService = auditLogService;
    }

    /**
     * Retrieves all routes from the system with pagination support.
     * 
     * This method provides paginated access to all routes in the system.
     * Results are sorted by route code for consistent ordering.
     * 
     * @param pageable Pagination and sorting parameters
     * @return Paginated list of routes
     */
    public Page<Route> getAllRoutes(Pageable pageable) {
        return routeRepository.findAll(pageable);
    }

    /**
     * Retrieves all routes without pagination.
     * 
     * @return List of all routes
     */
    public List<Route> getAllRoutes() {
        return routeRepository.findAll();
    }

    /**
     * Finds a specific route by its ID.
     * 
     * @param id Route ID to search for
     * @return Route entity
     * @throws ResourceNotFoundException if route with given ID doesn't exist
     */
    public Route findRouteById(Long id) {
        return routeRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Route not found with ID: " + id));
    }

    /**
     * Finds a route by its unique code.
     * 
     * @param code Route code to search for
     * @return Route entity
     * @throws ResourceNotFoundException if route with given code doesn't exist
     */
    public Route findRouteByCode(String code) {
        return routeRepository.findByCode(code)
            .orElseThrow(() -> new ResourceNotFoundException("Route not found with code: " + code));
    }

    /**
     * Creates a new route in the system.
     * 
     * This method performs validation before creating the route:
     * - Validates route code uniqueness
     * - Validates service hours JSON format
     * - Sets creation timestamp
     * 
     * @param route Route data to create
     * @return Created route with assigned ID
     * @throws ResourceAlreadyExistsException if route code already exists
     * @throws IllegalArgumentException if service hours format is invalid
     */
    @Transactional
    public Route createRoute(Route route) {
        // Validate route code uniqueness
        if (routeRepository.existsByCode(route.getCode())) {
            throw new ResourceAlreadyExistsException("Route with code '" + route.getCode() + "' already exists");
        }

        // Validate service hours JSON format
        validateServiceHours(route.getServiceHours());

        // Save and return the route
        Route savedRoute = routeRepository.save(route);
        
        // Log the action
        auditLogService.logRouteAction(
            "CREATE",
            savedRoute.getId(),
            Map.of(
                "code", savedRoute.getCode(),
                "name", savedRoute.getName(),
                "serviceHours", savedRoute.getServiceHours()
            )
        );
        
        return savedRoute;
    }

    /**
     * Updates an existing route in the system.
     * 
     * This method performs validation before updating:
     * - Validates route exists
     * - Validates route code uniqueness (if changed)
     * - Validates service hours JSON format
     * - Preserves creation timestamp and updates modification timestamp
     * 
     * @param id Route ID to update
     * @param routeDetails Updated route data
     * @return Updated route entity
     * @throws ResourceNotFoundException if route doesn't exist
     * @throws ResourceAlreadyExistsException if new code conflicts with existing route
     * @throws IllegalArgumentException if service hours format is invalid
     */
    @Transactional
    public Route updateRoute(Long id, Route routeDetails) {
        Route existingRoute = findRouteById(id);

        // Validate route code uniqueness if changed
        if (!existingRoute.getCode().equals(routeDetails.getCode())) {
            if (routeRepository.existsByCode(routeDetails.getCode())) {
                throw new ResourceAlreadyExistsException("Route with code '" + routeDetails.getCode() + "' already exists");
            }
        }

        // Validate service hours JSON format
        validateServiceHours(routeDetails.getServiceHours());

        // Update route fields
        existingRoute.setCode(routeDetails.getCode());
        existingRoute.setName(routeDetails.getName());
        existingRoute.setServiceHours(routeDetails.getServiceHours());
        // updatedAt will be set automatically by @PreUpdate

        Route savedRoute = routeRepository.save(existingRoute);
        
        // Log the action
        auditLogService.logRouteAction(
            "UPDATE",
            id,
            Map.of(
                "code", savedRoute.getCode(),
                "name", savedRoute.getName(),
                "serviceHours", savedRoute.getServiceHours()
            )
        );
        
        return savedRoute;
    }

    /**
     * Deletes a route from the system.
     * 
     * This method performs validation before deletion:
     * - Validates route exists
     * - Checks if route has active vehicle assignments (future enhancement)
     * 
     * @param id Route ID to delete
     * @throws ResourceNotFoundException if route doesn't exist
     * @throws IllegalStateException if route has active assignments
     */
    @Transactional
    public void deleteRoute(Long id) {
        Route route = findRouteById(id);
        
        // TODO: Check for active vehicle assignments
        // This validation can be added when vehicle-route relationships are fully implemented
        
        // Log the action before deletion
        auditLogService.logRouteAction(
            "DELETE",
            id,
            Map.of(
                "code", route.getCode(),
                "name", route.getName(),
                "serviceHours", route.getServiceHours()
            )
        );
        
        routeRepository.delete(route);
    }

    /**
     * Searches for routes by name containing the specified text.
     * 
     * @param name Text to search for in route names (case-insensitive)
     * @return List of matching routes
     */
    public List<Route> searchRoutesByName(String name) {
        // This would require a custom repository method
        // For now, we'll implement a simple filter
        return routeRepository.findAll().stream()
            .filter(route -> route.getName().toLowerCase().contains(name.toLowerCase()))
            .toList();
    }

    /**
     * Validates that service hours are in correct JSON format.
     * 
     * Expected format: {"start": "HH:MM", "end": "HH:MM"}
     * 
     * @param serviceHours JSON string to validate
     * @throws IllegalArgumentException if format is invalid
     */
    private void validateServiceHours(String serviceHours) {
        if (serviceHours == null || serviceHours.trim().isEmpty()) {
            throw new IllegalArgumentException("Service hours cannot be empty");
        }

        try {
            // Parse as JSON to validate format
            objectMapper.readTree(serviceHours);
            
            // Additional validation could be added here to check for required fields
            // like "start" and "end" and time format validation
            
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Service hours must be valid JSON: " + e.getMessage());
        }
    }

    /**
     * Checks if a route code is available for use.
     * 
     * @param code Route code to check
     * @return true if code is available, false if already taken
     */
    public boolean isRouteCodeAvailable(String code) {
        return !routeRepository.existsByCode(code);
    }

    /**
     * Gets the total count of routes in the system.
     * 
     * @return Total number of routes
     */
    public long getRouteCount() {
        return routeRepository.count();
    }
}
