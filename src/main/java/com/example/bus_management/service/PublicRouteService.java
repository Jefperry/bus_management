package com.example.bus_management.service;

import com.example.bus_management.dto.PublicRouteResponse;
import com.example.bus_management.dto.PublicRouteSearchRequest;
import com.example.bus_management.model.Route;
import com.example.bus_management.model.Vehicle;
import com.example.bus_management.repository.RouteRepository;
import com.example.bus_management.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service class for public route operations accessible to passengers.
 * Provides read-only access to route information with vehicle assignments.
 * 
 * @author PTFMS Development Team
 * @version 1.0
 * @since Phase 4
 */
@Service
@Transactional(readOnly = true)
public class PublicRouteService {

    @Autowired
    private RouteRepository routeRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    /**
     * Get all routes with pagination.
     * 
     * @param pageable Pagination information
     * @return Page of public route responses
     */
    public Page<PublicRouteResponse> getAllRoutes(Pageable pageable) {
        Page<Route> routes = routeRepository.findAll(pageable);
        return routes.map(this::convertToPublicResponse);
    }

    /**
     * Get all routes with vehicle information included.
     * 
     * @param pageable Pagination information
     * @return Page of public route responses with vehicle information
     */
    public Page<PublicRouteResponse> getAllRoutesWithVehicles(Pageable pageable) {
        Page<Route> routes = routeRepository.findAll(pageable);
        return routes.map(route -> convertToPublicResponseWithVehicles(route));
    }

    /**
     * Get a specific route by ID.
     * 
     * @param id Route ID
     * @return Optional PublicRouteResponse if route exists
     */
    public Optional<PublicRouteResponse> getRouteById(Long id) {
        Optional<Route> route = routeRepository.findById(id);
        return route.map(this::convertToPublicResponse);
    }

    /**
     * Get a specific route by ID with vehicle information.
     * 
     * @param id Route ID
     * @return Optional PublicRouteResponse with vehicle information if route exists
     */
    public Optional<PublicRouteResponse> getRouteByIdWithVehicles(Long id) {
        Optional<Route> route = routeRepository.findById(id);
        return route.map(this::convertToPublicResponseWithVehicles);
    }

    /**
     * Search routes based on criteria with pagination.
     * 
     * @param searchRequest Search criteria
     * @param pageable Pagination information
     * @return Page of matching routes
     */
    public Page<PublicRouteResponse> searchRoutes(PublicRouteSearchRequest searchRequest, Pageable pageable) {
        Specification<Route> spec = createRouteSpecification(searchRequest);
        Page<Route> routes = routeRepository.findAll(spec, pageable);
        
        if (Boolean.TRUE.equals(searchRequest.getIncludeVehicles())) {
            return routes.map(this::convertToPublicResponseWithVehicles);
        } else {
            return routes.map(this::convertToPublicResponse);
        }
    }

    /**
     * Get route by code.
     * 
     * @param code Route code
     * @return Optional PublicRouteResponse if route exists
     */
    public Optional<PublicRouteResponse> getRouteByCode(String code) {
        Optional<Route> route = routeRepository.findByCode(code);
        return route.map(this::convertToPublicResponse);
    }

    /**
     * Convert Route entity to PublicRouteResponse (without vehicle information).
     * 
     * @param route Route entity
     * @return PublicRouteResponse
     */
    private PublicRouteResponse convertToPublicResponse(Route route) {
        PublicRouteResponse response = new PublicRouteResponse(route);
        
        // Count assigned vehicles (only active ones)
        List<Vehicle> assignedVehicles = vehicleRepository.findByRouteIdAndStatus(
            route.getId(), 
            Vehicle.VehicleStatus.ACTIVE, 
            Pageable.unpaged()
        ).getContent();
        
        response.setAssignedVehicleCount(assignedVehicles.size());
        return response;
    }

    /**
     * Convert Route entity to PublicRouteResponse with vehicle information.
     * 
     * @param route Route entity
     * @return PublicRouteResponse with vehicle details
     */
    private PublicRouteResponse convertToPublicResponseWithVehicles(Route route) {
        PublicRouteResponse response = new PublicRouteResponse(route);
        
        // Get assigned vehicles (only active ones)
        List<Vehicle> assignedVehicles = vehicleRepository.findByRouteIdAndStatus(
            route.getId(), 
            Vehicle.VehicleStatus.ACTIVE, 
            Pageable.unpaged()
        ).getContent();
        
        response.setAssignedVehicleCount(assignedVehicles.size());
        
        // Convert vehicles to public vehicle info
        List<PublicRouteResponse.PublicVehicleInfo> vehicleInfoList = assignedVehicles.stream()
            .map(vehicle -> new PublicRouteResponse.PublicVehicleInfo(
                vehicle.getId(),
                vehicle.getPlateNumber(),
                vehicle.getModel(),
                vehicle.getCapacity(),
                vehicle.getStatus().toString()
            ))
            .collect(Collectors.toList());
        
        response.setAssignedVehicles(vehicleInfoList);
        return response;
    }

    /**
     * Create JPA Specification for route search criteria.
     * 
     * @param searchRequest Search criteria
     * @return JPA Specification for filtering
     */
    private Specification<Route> createRouteSpecification(PublicRouteSearchRequest searchRequest) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Filter by route code (exact match)
            if (searchRequest.getCode() != null && !searchRequest.getCode().trim().isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("code"), searchRequest.getCode().trim()));
            }

            // Filter by route name (partial match, case-insensitive)
            if (searchRequest.getName() != null && !searchRequest.getName().trim().isEmpty()) {
                String namePattern = "%" + searchRequest.getName().trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("name")), 
                    namePattern
                ));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}