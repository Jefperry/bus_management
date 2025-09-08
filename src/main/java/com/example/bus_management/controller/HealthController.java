package com.example.bus_management.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * A simple health check controller to verify the application is running correctly.
 */
@RestController
@Tag(name = "Health", description = "Health check endpoints")
public class HealthController {

    /**
     * Simple health check endpoint
     *
     * @return a 200 OK response with a simple message
     */
    @GetMapping("/health")
    @Operation(summary = "Check if the API is running", description = "Returns a 200 OK response if the API is running")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "API is running",
                content = @Content(mediaType = "text/plain", schema = @Schema(type = "string")))
    })
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("PTFMS API is running");
    }
}
