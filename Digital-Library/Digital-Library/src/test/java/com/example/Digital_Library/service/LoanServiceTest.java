package com.example.Digital_Library.service;

import com.example.Digital_Library.model.Book;
import com.example.Digital_Library.model.Loan;
import com.example.Digital_Library.model.Student;
import com.example.Digital_Library.repository.LoanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @InjectMocks
    private LoanService loanService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createLoan_shouldCreateAndSaveLoan() {
        // Given - set up our test data
        Book mockBook = new Book(); // Mock book and student objects
        Student mockStudent = new Student();

        Loan expectedLoan = new Loan(); // The loan we expect to be saved
        expectedLoan.setBook(mockBook);
        expectedLoan.setStudent(mockStudent);
        expectedLoan.setIssueDate(LocalDate.now());
        expectedLoan.setDueDate(LocalDate.now().plusDays(15));

        // When - define the behavior of the mocked repository
        // We tell Mockito that when loanRepository.save() is called with any Loan object,
        // it should return our expectedLoan.
        when(loanRepository.save(any(Loan.class))).thenReturn(expectedLoan);

        // Then - execute the method under test
        Loan createdLoan = loanService.createLoan(mockBook, mockStudent);

        // Verify - check the results
        // 1. Assert that the returned object is not null.
        assertNotNull(createdLoan);

        // 2. Assert that the book and student were correctly set on the returned loan.
        assertEquals(mockBook, createdLoan.getBook());
        assertEquals(mockStudent, createdLoan.getStudent());

        // 3. Verify that the save method was called on the mock repository exactly once.
        verify(loanRepository, times(1)).save(any(Loan.class));
    }
}
