package com.example.Digital_Library.config;

import com.example.Digital_Library.DTO.AdminCreationDTO;
import com.example.Digital_Library.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AdminBootstrapRunner {

    /**
     * Creates a CommandLineRunner bean that executes the logic on startup.
     * The required UserService is injected as a parameter here, breaking the cycle.
     */
    @Bean
    // UserService is injected directly into the bean creation method by Spring.
    public CommandLineRunner createInitialAdmin(UserService userService) {
        return args -> {
            String initialUsername = "superadmin";
            String initialPassword = "adminpassword";
            String initialName = "System Administrator";

            if (userService.findByUsername(initialUsername).isEmpty()) {
                System.out.println("No initial admin found. Creating a new System Admin...");

                AdminCreationDTO adminDTO = new AdminCreationDTO(
                        initialUsername,
                        initialPassword,
                        initialName
                );

                userService.createAdmin(adminDTO);

                System.out.println("System Admin created successfully.");
            } else {
                System.out.println("System Admin already exists. Skipping bootstrap.");
            }
        };
    }
}