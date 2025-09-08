package com.example.bus_management.exception;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Global exception handler for the PTFMS application.
 * Provides consistent error responses using RFC 7807 Problem Details format.
 * Temporarily disabled due to Spring Boot 4.0-SNAPSHOT compatibility issues
 */
// @ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handle ResourceNotFoundException
     * 
     * @param ex the exception
     * @return a ResponseEntity with a problem detail
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleResourceNotFoundException(ResourceNotFoundException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setType(URI.create("https://ptfms/errors/not-found"));
        problemDetail.setTitle("Resource Not Found");
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problemDetail);
    }
    
    /**
     * Handle ResourceAlreadyExistsException
     * 
     * @param ex the exception
     * @return a ResponseEntity with a problem detail
     */
    @ExceptionHandler(ResourceAlreadyExistsException.class)
    public ResponseEntity<ProblemDetail> handleResourceAlreadyExistsException(ResourceAlreadyExistsException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problemDetail.setType(URI.create("https://ptfms/errors/conflict"));
        problemDetail.setTitle("Resource Already Exists");
        
        return ResponseEntity.status(HttpStatus.CONFLICT).body(problemDetail);
    }
    
    /**
     * Handle validation exceptions from @Valid annotations
     * 
     * @param ex the exception
     * @return a ResponseEntity with a problem detail
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidationExceptions(MethodArgumentNotValidException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST, 
            "Validation error"
        );
        problemDetail.setType(URI.create("https://ptfms/errors/validation"));
        problemDetail.setTitle("Validation Failed");
        
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        
        problemDetail.setProperty("errors", errors);
        
        return ResponseEntity.badRequest().body(problemDetail);
    }
    
    /**
     * Handle generic exceptions
     * 
     * @param ex the exception
     * @return a ResponseEntity with a problem detail
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleGenericException(Exception ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.INTERNAL_SERVER_ERROR, 
            "An unexpected error occurred"
        );
        problemDetail.setType(URI.create("https://ptfms/errors/server-error"));
        problemDetail.setTitle("Internal Server Error");
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problemDetail);
    }
}
