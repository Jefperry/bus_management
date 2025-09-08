package com.example.bus_management.repository;

import com.example.bus_management.model.Vehicle;
import com.example.bus_management.model.Vehicle.VehicleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Vehicle entity operations
 */
@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    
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
     * Find all vehicles with a specific status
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
     * Find all vehicles assigned to a specific driver
     * 
     * @param driverId the ID of the driver to filter by
     * @return a list of vehicles assigned to the specified driver
     */
    List<Vehicle> findByPrimaryDriverId(Long driverId);
}
