package com.example.Digital_Library.service;

import com.example.Digital_Library.model.Admin;
import com.example.Digital_Library.model.Request;
import com.example.Digital_Library.model.RequestStatus; // for the status enum
import com.example.Digital_Library.model.Loan;
import com.example.Digital_Library.repository.AdminRepository;
import com.example.Digital_Library.repository.LoanRepository;
import com.example.Digital_Library.repository.RequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.time.LocalDate;
import java.util.Optional;

//This class is responsible for creating & approving requests
@Service
public class RequestService {

    private final RequestRepository requestRepository;
    private final AdminRepository adminRepository;
    private final LoanRepository loanRepository;

    @Autowired
    public RequestService(RequestRepository requestRepository, AdminRepository adminRepository, LoanRepository loanRepository) {
        this.requestRepository = requestRepository;
        this.adminRepository = adminRepository;
        this.loanRepository = loanRepository;
    }

    public Optional<Request> createRequest(Request request) {
        Optional<Admin> optionalAdmin = adminRepository.findAdminWithLeastRequests();

        if (optionalAdmin.isPresent()) {
            Admin assignedAdmin = optionalAdmin.get();
            request.setAdmin(assignedAdmin);
            Request savedRequest = requestRepository.save(request);
            return Optional.of(savedRequest);
        } else
            return Optional.empty();
    }

    /**
     * Approves a PENDING request and creates a new loan record.
     * @param requestId The ID of the request to approve.
     * @return An Optional containing the approved Request if successful, or empty otherwise.
     */
    public Optional<Request> approveRequest(Long requestId) {
        // 1. Fetch the Request from the database
        Optional<Request> optionalRequest = requestRepository.findById(requestId);

        if (optionalRequest.isEmpty())
            return Optional.empty(); // Request not found

        Request request = optionalRequest.get();

        // 2. Check if the request status is PENDING
        if (request.getStatus().compareTo(RequestStatus.PENDING) != 0)
            return Optional.empty(); // Request cannot be approved if not in PENDING state

        // 3. Change status to APPROVED
        request.setStatus(RequestStatus.APPROVED);

        // 4. Create a new Loan object and populate its details
        Loan newLoan = new Loan();
        newLoan.setBook(request.getBook());
        newLoan.setStudent(request.getStudent());
        newLoan.setIssueDate(LocalDate.now());
        newLoan.setDueDate(LocalDate.now().plusDays(15)); // Due in 15 days

        // 5. Save the new Loan object
        loanRepository.save(newLoan);

        // 6. Save the updated Request object
        Request updatedRequest = requestRepository.save(request);

        return Optional.of(updatedRequest);
    }

    public Optional<Request> findById(Long requestId) {
        return requestRepository.findById(requestId);
    }

    public Request save(Request request) {
        return requestRepository.save(request);
    }
}