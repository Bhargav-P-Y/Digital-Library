package com.example.Digital_Library.controller;

import com.example.Digital_Library.DTO.StudentRegistrationDTO;
import com.example.Digital_Library.exception.ResourceNotFoundException;
import com.example.Digital_Library.model.User;
import com.example.Digital_Library.model.Student;
import com.example.Digital_Library.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.Digital_Library.service.StudentService;
import org.springframework.security.core.Authentication;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;
    private final UserService userService;

    @Autowired
    public StudentController(StudentService studentService, UserService userService) {
        this.studentService = studentService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<Student> createStudent(@Valid @RequestBody Student student) {
        Student createdStudent = studentService.createStudent(student);
        return new ResponseEntity<>(createdStudent, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        Optional<Student> student = studentService.findById(id);
        return student.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
    // Note: The User object from the security context must be the one that implements UserDetails.
    // In our case, the User model implements UserDetails.

    /**
     * Retrieves the details of the currently logged-in student.
     * This API does not require an ID as it uses the security context.
     */

    // Example method in your StudentController (or a dedicated registration controller)

    @PostMapping("/register") // Endpoint for student self-registration
    public ResponseEntity<Student> registerStudent(@RequestBody StudentRegistrationDTO registrationDto) {
        // This DTO must contain Student fields, plus username and password

        // Delegate creation and security setup to the UserService
        Student createdStudent = userService.createStudent(registrationDto);

        return new ResponseEntity<>(createdStudent, HttpStatus.CREATED);
    }

    @GetMapping("/me") // A common convention for endpoints returning current user details
    public Student getLoggedInStudent(Authentication authentication) {
        // 1. Get the User Principal from the Security Context
        User loggedInUser = (User) authentication.getPrincipal();
        Long studentId = loggedInUser.getStudent().getId(); // Get the ID from the proxy

        // Use service to fetch the complete entity
        return studentService.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
    }
}
