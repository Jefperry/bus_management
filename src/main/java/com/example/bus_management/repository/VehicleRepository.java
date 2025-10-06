package com.example.bus_management.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.bus_management.model.User;
import com.example.bus_management.model.Vehicle;
import com.example.bus_management.model.Vehicle.VehicleStatus;

/**
 * Repository interface for Vehicle entity operations
 * Enhanced for Phase 2 implementation with pagination and advanced queries
 */
@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long>, JpaSpecificationExecutor<Vehicle> {
    
    /**
     * Find a vehicle by its plate number
     * 
     * @param plateNumber the plate number to search for
     * @return an Optional containing the vehicle if found
     */
    Optional<Vehicle> findByPlateNumber(String plateNumber);
    
    /**
     * Check if a vehicle with the given plate number exists
     * 
     * @param plateNumber the plate number to check
     * @return true if a vehicle with the plate number exists, false otherwise
     */
    boolean existsByPlateNumber(String plateNumber);
    
    /**
     * Find all vehicles with a specific status (with pagination)
     * 
     * @param status the status to filter by
     * @param pageable pagination information
     * @return a page of vehicles with the specified status
     */
    Page<Vehicle> findByStatus(VehicleStatus status, Pageable pageable);
    
    /**
     * Find all vehicles with a specific status (without pagination)
     * 
     * @param status the status to filter by
     * @return a list of vehicles with the specified status
     */
    List<Vehicle> findByStatus(VehicleStatus status);
    
    /**
     * Find all vehicles assigned to a specific route
     * 
     * @param routeId the ID of the route to filter by
     * @return a list of vehicles assigned to the specified route
     */
    List<Vehicle> findByRouteId(Long routeId);
    
    /**
     * Find all vehicles assigned to a specific driver (by driver ID)
     * 
     * @param driverId the ID of the driver to filter by
     * @return a list of vehicles assigned to the specified driver
     */
    List<Vehicle> findByPrimaryDriverId(Long driverId);
    
    /**
     * Find all vehicles assigned to a specific driver (by User entity) with pagination
     * 
     * @param driver the driver User entity
     * @param pageable pagination information
     * @return a page of vehicles assigned to the specified driver
     */
    Page<Vehicle> findByPrimaryDriver(User driver, Pageable pageable);
    
    /**
     * Find vehicles by plate number containing (case insensitive) with pagination
     * 
     * @param plateNumber partial plate number to search
     * @param pageable pagination information
     * @return a page of vehicles with plate numbers containing the search term
     */
    Page<Vehicle> findByPlateNumberContainingIgnoreCase(String plateNumber, Pageable pageable);
    
    /**
     * Find vehicles by model containing (case insensitive) with pagination
     * 
     * @param model partial model name to search
     * @param pageable pagination information
     * @return a page of vehicles with models containing the search term
     */
    Page<Vehicle> findByModelContainingIgnoreCase(String model, Pageable pageable);
    
    /**
     * Count vehicles grouped by status for statistics
     * 
     * @return list of Object arrays containing [status, count]
     */
    @Query("SELECT v.status, COUNT(v) FROM Vehicle v GROUP BY v.status")
    List<Object[]> countVehiclesByStatus();
    
    /**
     * Find available vehicles (ACTIVE status and no primary driver assigned)
     * 
     * @param pageable pagination information
     * @return a page of available vehicles
     */
    @Query("SELECT v FROM Vehicle v WHERE v.status = 'ACTIVE' AND v.primaryDriver IS NULL")
    Page<Vehicle> findAvailableVehicles(Pageable pageable);
    
    /**
     * Find a vehicle by ID and status
     * 
     * @param id the vehicle ID
     * @param status the vehicle status
     * @return Optional containing the vehicle if found with the specified status
     */
    Optional<Vehicle> findByIdAndStatus(Long id, VehicleStatus status);
    
    /**
     * Find vehicles by route ID and status with pagination
     * 
     * @param routeId the route ID
     * @param status the vehicle status
     * @param pageable pagination information
     * @return a page of vehicles assigned to the route with the specified status
     */
    Page<Vehicle> findByRouteIdAndStatus(Long routeId, VehicleStatus status, Pageable pageable);
}
