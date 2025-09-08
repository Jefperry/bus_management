package com.example.bus_management.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object for user login requests.
 * Contains user credentials (email and password) for authentication.
 * 
 * This DTO is used in the login endpoint to receive user credentials
 * and validate them before processing authentication.
 * 
 * Validation rules:
 * - Email must be valid format and not blank
 * - Password must be present and meet minimum length requirements
 */
public class LoginRequest {

    /**
     * User's email address, used as username in our system.
     * Must be valid email format and not blank.
     */
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    /**
     * User's password for authentication.
     * Must be present and meet minimum security requirements.
     */
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters long")
    private String password;

    /**
     * Default constructor for JSON deserialization
     */
    public LoginRequest() {}

    /**
     * Constructor with all fields for testing and manual creation
     * 
     * @param email User's email address
     * @param password User's password
     */
    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    // Getters and Setters

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Override toString for logging (exclude password for security)
     * 
     * @return String representation without sensitive data
     */
    @Override
    public String toString() {
        return "LoginRequest{" +
                "email='" + email + '\'' +
                ", password='[PROTECTED]'" +
                '}';
    }
}
