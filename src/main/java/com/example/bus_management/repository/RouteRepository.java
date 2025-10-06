package com.example.bus_management.repository;

import com.example.bus_management.model.Route;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Route entity operations
 */
@Repository
public interface RouteRepository extends JpaRepository<Route, Long>, JpaSpecificationExecutor<Route> {
    
    /**
     * Find a route by its code
     * 
     * @param code the route code to search for
     * @return an Optional containing the route if found
     */
    Optional<Route> findByCode(String code);
    
    /**
     * Check if a route with the given code exists
     * 
     * @param code the route code to check
     * @return true if a route with the code exists, false otherwise
     */
    boolean existsByCode(String code);
}
