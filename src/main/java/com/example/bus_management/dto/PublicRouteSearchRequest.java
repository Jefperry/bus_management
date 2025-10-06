package com.example.bus_management.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO for public route search and filtering criteria.
 * Used by passengers to search for routes based on various parameters.
 * 
 * @author PTFMS Development Team
 * @version 1.0
 * @since Phase 4
 */
@Schema(description = "Search criteria for filtering routes")
public class PublicRouteSearchRequest {

    @Schema(description = "Route code to search for", example = "R001")
    private String code;

    @Schema(description = "Route name to search for (partial match)", example = "Downtown")
    private String name;

    @Schema(description = "Whether to include vehicle information", example = "true")
    private Boolean includeVehicles = false;

    // Constructors
    public PublicRouteSearchRequest() {}

    // Getters and Setters
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Boolean getIncludeVehicles() { return includeVehicles; }
    public void setIncludeVehicles(Boolean includeVehicles) { this.includeVehicles = includeVehicles; }
}