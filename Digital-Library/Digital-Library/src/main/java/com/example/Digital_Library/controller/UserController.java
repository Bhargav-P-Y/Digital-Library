package com.example.Digital_Library.controller;

import com.example.Digital_Library.DTO.AdminCreationDTO;
import com.example.Digital_Library.DTO.LoginRequestDTO;
import com.example.Digital_Library.DTO.StudentRegistrationDTO;
import com.example.Digital_Library.model.Admin;
import com.example.Digital_Library.model.Student;
import com.example.Digital_Library.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class UserController {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;

    @Autowired
    public UserController(AuthenticationManager authenticationManager, UserService userService) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
    }

    /**
     * Handles user registration, creating a User and Student entity, and caching the Student.
     * @param registrationDto DTO containing registration details.
     * @return 201 Created on success, 400 Bad Request on failure.
     */
    @PostMapping("/register")
    public ResponseEntity<Student> registerStudent(
            @RequestBody StudentRegistrationDTO registrationDto
    ) {
        try {
            // Calls the service logic to save to DB and cache
            Student savedStudent = userService.createStudent(registrationDto);
            return new ResponseEntity<>(savedStudent, HttpStatus.CREATED); // Returns 201 Created
        } catch (Exception e) {
            // In a real app, you'd check for duplicate usernames (DataIntegrityViolationException)
            System.err.println("Registration failed: " + e.getMessage());
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Handles Admin registration. This is usually only accessible to other Admins,
     * but is public here for initial setup and testing.
     */
    @PostMapping("/register/admin") // <-- NEW ENDPOINT PATH
    public ResponseEntity<Admin> registerAdmin(
            @RequestBody AdminCreationDTO adminCreationDto
    ) {
        try {
            Admin savedAdmin = userService.createAdmin(adminCreationDto);
            return new ResponseEntity<>(savedAdmin, HttpStatus.CREATED); // Returns 201 Created
        } catch (Exception e) {
            System.err.println("Admin registration failed: " + e.getMessage());
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }


    /**
     * Authenticates the user and manually establishes a Spring Security session.
     * @param loginRequest DTO containing username and password.
     * @param request HttpServletRequest for session management.
     * @return 200 OK on successful login, 401 Unauthorized on failure.
     */
    @PostMapping("/login")
    public ResponseEntity<String> login(
            @RequestBody LoginRequestDTO loginRequest,
            HttpServletRequest request
    ) {
        // 1. Create the token
        Authentication authenticationToken =
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                );

        try {
            // 2. Manually authenticate the user (triggers UserService::loadUserByUsername and password check)
            Authentication authentication = authenticationManager.authenticate(authenticationToken);

            // 3. Set the security context in the thread
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 4. CRITICAL FIX: Manually save the security context to the HTTP Session
            HttpSession session = request.getSession(true);
            session.setAttribute(
                    HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                    SecurityContextHolder.getContext()
            );

            // 5. Return a successful response
            return ResponseEntity.ok("User logged in successfully! Session established. Authority: " + authentication.getAuthorities());

        } catch (AuthenticationException e) {
            // 6. ERROR HANDLING: If authentication fails, return 401 Unauthorized
            System.err.println("Authentication failed for user " + loginRequest.getUsername() + ": " + e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED) // Return 401 Unauthorized
                    .body("Authentication failed: Invalid username or password.");
        }
    }
}