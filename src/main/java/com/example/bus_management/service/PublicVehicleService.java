package com.example.bus_management.service;

import com.example.bus_management.dto.PublicVehicleResponse;
import com.example.bus_management.dto.PublicVehicleSearchRequest;
import com.example.bus_management.model.Vehicle;
import com.example.bus_management.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service class for public vehicle operations accessible to passengers.
 * Provides read-only access to vehicle information with appropriate filtering.
 * 
 * @author PTFMS Development Team
 * @version 1.0
 * @since Phase 4
 */
@Service
@Transactional(readOnly = true)
public class PublicVehicleService {

    @Autowired
    private VehicleRepository vehicleRepository;

    /**
     * Get all active vehicles with pagination.
     * Only returns vehicles with ACTIVE status to passengers.
     * 
     * @param pageable Pagination information
     * @return Page of public vehicle responses
     */
    public Page<PublicVehicleResponse> getAllActiveVehicles(Pageable pageable) {
        Page<Vehicle> vehicles = vehicleRepository.findByStatus(Vehicle.VehicleStatus.ACTIVE, pageable);
        return vehicles.map(PublicVehicleResponse::new);
    }

    /**
     * Get a specific vehicle by ID if it's active.
     * 
     * @param id Vehicle ID
     * @return Optional PublicVehicleResponse if vehicle exists and is active
     */
    public Optional<PublicVehicleResponse> getActiveVehicleById(Long id) {
        Optional<Vehicle> vehicle = vehicleRepository.findByIdAndStatus(id, Vehicle.VehicleStatus.ACTIVE);
        return vehicle.map(PublicVehicleResponse::new);
    }

    /**
     * Search vehicles based on criteria with pagination.
     * Only returns ACTIVE vehicles to passengers.
     * 
     * @param searchRequest Search criteria
     * @param pageable Pagination information
     * @return Page of matching vehicles
     */
    public Page<PublicVehicleResponse> searchVehicles(PublicVehicleSearchRequest searchRequest, Pageable pageable) {
        Specification<Vehicle> spec = createVehicleSpecification(searchRequest);
        Page<Vehicle> vehicles = vehicleRepository.findAll(spec, pageable);
        return vehicles.map(PublicVehicleResponse::new);
    }

    /**
     * Get vehicles by route ID.
     * 
     * @param routeId Route ID
     * @param pageable Pagination information
     * @return Page of vehicles assigned to the route
     */
    public Page<PublicVehicleResponse> getVehiclesByRoute(Long routeId, Pageable pageable) {
        Page<Vehicle> vehicles = vehicleRepository.findByRouteIdAndStatus(routeId, Vehicle.VehicleStatus.ACTIVE, pageable);
        return vehicles.map(PublicVehicleResponse::new);
    }

    /**
     * Create JPA Specification for vehicle search criteria.
     * 
     * @param searchRequest Search criteria
     * @return JPA Specification for filtering
     */
    private Specification<Vehicle> createVehicleSpecification(PublicVehicleSearchRequest searchRequest) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Always filter by ACTIVE status for public access
            predicates.add(criteriaBuilder.equal(root.get("status"), Vehicle.VehicleStatus.ACTIVE));

            // Filter by route ID
            if (searchRequest.getRouteId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("route").get("id"), searchRequest.getRouteId()));
            }

            // Filter by route code
            if (searchRequest.getRouteCode() != null && !searchRequest.getRouteCode().trim().isEmpty()) {
                Join<Object, Object> routeJoin = root.join("route", JoinType.LEFT);
                predicates.add(criteriaBuilder.equal(routeJoin.get("code"), searchRequest.getRouteCode().trim()));
            }

            // Filter by minimum capacity
            if (searchRequest.getMinCapacity() != null && searchRequest.getMinCapacity() > 0) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("capacity"), searchRequest.getMinCapacity()));
            }

            // Filter by maximum capacity
            if (searchRequest.getMaxCapacity() != null && searchRequest.getMaxCapacity() > 0) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("capacity"), searchRequest.getMaxCapacity()));
            }

            // Filter by model (partial match, case-insensitive)
            if (searchRequest.getModel() != null && !searchRequest.getModel().trim().isEmpty()) {
                String modelPattern = "%" + searchRequest.getModel().trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("model")), 
                    modelPattern
                ));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}