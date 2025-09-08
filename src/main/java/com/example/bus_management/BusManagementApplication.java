package com.example.bus_management;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Main application class for the Public Fleet Transport Management System (PTFMS).
 * This application provides functionality for managing public transport fleets,
 * drivers, and passenger access.
 * 
 * @author Jef Perry
 * @version 1.0
 */
@SpringBootApplication
@EnableJpaAuditing
public class BusManagementApplication {

	/**
	 * Main method to start the Spring Boot application
	 * 
	 * @param args command line arguments
	 */
	public static void main(String[] args) {
		SpringApplication.run(BusManagementApplication.class, args);
	}

}
