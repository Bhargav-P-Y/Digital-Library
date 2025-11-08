package com.example.Digital_Library.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// This annotation tells Spring to automatically return an HTTP 404 Not Found response
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    // Constructor to accept a custom message (e.g., "Student not found with ID: 5")
    public ResourceNotFoundException(String message) {
        super(message);
    }

    // Optional: Constructor for a specific resource and field (e.g., Student, id, 5)
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s not found with %s : '%s'", resourceName, fieldName, fieldValue));
    }
}
