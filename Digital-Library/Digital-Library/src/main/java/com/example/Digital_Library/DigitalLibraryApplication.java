/**
 * Clarify the requirements from the customer!
 *
 * PLan!
 * Identify the entites
 * Find the real world constrinats & rules
 * Find the relationships between the entities
 *
 * Design
 * Find a design pattern, MVC or Controller-Service-Repository Pattern
 * Repository - Data Access
 * Service - Business Logic
 * Controller - API Gateways -> Receives HTTP Requests
 *
 * Implement
 * First Model classes
 * THen Repository Layer
 * Service layer --> It will inject the repositories
 * Controller  ---> It will inject the services
 */

package com.example.Digital_Library;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class DigitalLibraryApplication {

	public static void main(String[] args) {
		SpringApplication.run(DigitalLibraryApplication.class, args);
	}
}
