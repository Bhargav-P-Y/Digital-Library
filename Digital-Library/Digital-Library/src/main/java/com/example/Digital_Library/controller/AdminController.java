package com.example.Digital_Library.controller;

import com.example.Digital_Library.DTO.AdminCreationDTO;
import com.example.Digital_Library.exception.ResourceNotFoundException;
import com.example.Digital_Library.model.User;
import com.example.Digital_Library.model.Book;
import com.example.Digital_Library.model.Request;
import com.example.Digital_Library.model.RequestStatus;
import com.example.Digital_Library.model.RequestType;
import com.example.Digital_Library.model.Admin;

import com.example.Digital_Library.DTO.AdminProcessRequest;
import com.example.Digital_Library.DTO.AdminProcessResponse;

import com.example.Digital_Library.service.BookService;
import com.example.Digital_Library.service.LoanService;
import com.example.Digital_Library.service.RequestService;
import com.example.Digital_Library.service.UserService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.Authentication;


@RestController
@RequestMapping("/admin")
public class AdminController {

    private final RequestService requestService;
    private final LoanService loanService;
    private final BookService bookService;
    private final UserService userService;


    @Autowired
    public AdminController(RequestService requestService, LoanService loanService, BookService bookService, UserService userService) {
        this.requestService = requestService;
        this.loanService = loanService;
        this.bookService = bookService;
        this.userService = userService;
    }

    @GetMapping("/me")
    public Admin getLoggedInAdmin(Authentication authentication) {
        // 1. Get the authenticated User principal (which contains the ID)
        User loggedInUser = (User) authentication.getPrincipal();

        // 2. Call the transactional service method to fetch the Admin entity,
        //    ensuring the linked User entity is eagerly JOIN FETCHED.
        //    We use the User's ID to look up the Admin record.
        return userService.findAdminByUserId(loggedInUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Admin data not found",
                        "User ID",
                        loggedInUser.getId().toString()
                ));
    }

    @PostMapping
    public ResponseEntity<Admin> createAdmin(@RequestBody AdminCreationDTO adminCreationDto) {
        // Delegate the creation, linking, and encoding to the UserService
        Admin createdAdmin = userService.createAdmin(adminCreationDto);
        return new ResponseEntity<>(createdAdmin, HttpStatus.CREATED);
    }



    @PostMapping("/process_request/{requestId}")
    public ResponseEntity<AdminProcessResponse> processRequest(
            @PathVariable Long requestId,
            @Valid @RequestBody AdminProcessRequest adminProcessRequest,
            Authentication authentication) { // ADDED Authentication parameter

        // --- 1. Get Logged-in Admin's ID from Security Context (NEW LOGIC) ---
        User loggedInUser = (User) authentication.getPrincipal();
        Long loggedInAdminId = loggedInUser.getAdmin().getId();

        // Check 1: Find the request by ID
        Request request = requestService.findById(requestId)
                .orElse(null);

        if (request == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        // Check 2: Admin should not process a request not assigned to them
        // Replaced: request.getAdmin().getId().equals(adminProcessRequest.getAdminId())
        if (!request.getAdmin().getId().equals(loggedInAdminId)) {
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }

        // Check 3: Admin is allowed to process only PENDING requests
        if (request.getStatus() != RequestStatus.PENDING) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        // Update the request with the admin's comment
        if (adminProcessRequest.getAdminComment() != null) {
            // FIX: The DTO setter should be used on the request object if you want to save it later
            request.setAdminComment(adminProcessRequest.getAdminComment());
        }

        // --- Core Logic based on Action (APPROVED vs. REJECTED) ---

        RequestStatus finalStatus;
        if (adminProcessRequest.getAction() == RequestStatus.APPROVED) {
            // Case: APPROVED
            request.setStatus(RequestStatus.APPROVED);
            requestService.save(request); // Save the updated request status

            // Process based on request type (ISSUE or RETURN)
            Book book = request.getBook();
            if (request.getType() == RequestType.ISSUE) {

                // REMOVED: bookService.save(book);
                // Book-Student assignment is now ONLY managed by the Loan entity.

                // Create and save the new loan record
                loanService.createLoan(book, request.getStudent());

            } else if (request.getType() == RequestType.RETURN) {

                // REMOVED: bookService.save(book);
                // Book-Student unassignment is now ONLY managed by the Loan entity.

                // Create, calculate fine, and save the loan record
                loanService.processReturn(book, request.getStudent());
            }

            finalStatus = RequestStatus.APPROVED;

        } else if (adminProcessRequest.getAction() == RequestStatus.REJECTED) {
            // Case: REJECTED
            request.setStatus(RequestStatus.REJECTED);
            requestService.save(request); // Save the updated request status

            finalStatus = RequestStatus.REJECTED;

        } else {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        // Return the final response to the admin
        AdminProcessResponse response = new AdminProcessResponse(
                requestId,
                finalStatus,
                request.getAdminComment() // Use the updated comment from the request object
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}