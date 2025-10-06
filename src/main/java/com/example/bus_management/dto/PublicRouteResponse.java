package com.example.bus_management.dto;

import com.example.bus_management.model.Route;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * Public DTO for Route information exposed to passengers.
 * Contains route details and service information without sensitive data.
 * 
 * @author PTFMS Development Team
 * @version 1.0
 * @since Phase 4
 */
@Schema(description = "Public route information for passengers")
public class PublicRouteResponse {

    @Schema(description = "Route ID", example = "1")
    private Long id;

    @Schema(description = "Route code", example = "R001")
    private String code;

    @Schema(description = "Route name", example = "Downtown Express")
    private String name;

    @Schema(description = "Service hours configuration", example = "{\"weekdays\": \"06:00-22:00\", \"weekends\": \"07:00-20:00\"}")
    private String serviceHours;

    @Schema(description = "Number of vehicles assigned to this route")
    private Integer assignedVehicleCount;

    @Schema(description = "List of vehicles currently assigned to this route")
    private List<PublicVehicleInfo> assignedVehicles;

    /**
     * Nested class for vehicle information in route response
     */
    @Schema(description = "Basic vehicle information")
    public static class PublicVehicleInfo {
        
        @Schema(description = "Vehicle ID", example = "1")
        private Long id;
        
        @Schema(description = "Vehicle plate number", example = "ABC-1234")
        private String plateNumber;
        
        @Schema(description = "Vehicle model", example = "Mercedes-Benz Citaro")
        private String model;
        
        @Schema(description = "Passenger capacity", example = "45")
        private Integer capacity;
        
        @Schema(description = "Current status", example = "ACTIVE")
        private String status;

        // Constructors
        public PublicVehicleInfo() {}

        public PublicVehicleInfo(Long id, String plateNumber, String model, Integer capacity, String status) {
            this.id = id;
            this.plateNumber = plateNumber;
            this.model = model;
            this.capacity = capacity;
            this.status = status;
        }

        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getPlateNumber() { return plateNumber; }
        public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }

        public String getModel() { return model; }
        public void setModel(String model) { this.model = model; }

        public Integer getCapacity() { return capacity; }
        public void setCapacity(Integer capacity) { this.capacity = capacity; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    // Constructors
    public PublicRouteResponse() {}

    public PublicRouteResponse(Route route) {
        this.id = route.getId();
        this.code = route.getCode();
        this.name = route.getName();
        this.serviceHours = route.getServiceHours();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getServiceHours() { return serviceHours; }
    public void setServiceHours(String serviceHours) { this.serviceHours = serviceHours; }

    public Integer getAssignedVehicleCount() { return assignedVehicleCount; }
    public void setAssignedVehicleCount(Integer assignedVehicleCount) { this.assignedVehicleCount = assignedVehicleCount; }

    public List<PublicVehicleInfo> getAssignedVehicles() { return assignedVehicles; }
    public void setAssignedVehicles(List<PublicVehicleInfo> assignedVehicles) { this.assignedVehicles = assignedVehicles; }
}