package com.example.Digital_Library.service;

import com.example.Digital_Library.model.Book;
import com.example.Digital_Library.model.Loan;
import com.example.Digital_Library.model.Student;
import com.example.Digital_Library.repository.LoanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Service
public class LoanService {

    private final LoanRepository loanRepository;

    @Autowired
    public LoanService(LoanRepository loanRepository) {
        this.loanRepository = loanRepository;
    }

    /**
     * Creates and saves a new loan record for a book issue request.
     * @param book The book being issued.
     * @param student The student borrowing the book.
     */
    @Transactional
    public Loan createLoan(Book book, Student student) {
        Loan newLoan = new Loan();
        newLoan.setBook(book);
        newLoan.setStudent(student);
        newLoan.setIssueDate(LocalDate.now());
        newLoan.setDueDate(LocalDate.now().plusDays(15)); // 15-day loan period
        return loanRepository.save(newLoan);
    }

    /**
     * Processes a book return request, finds the corresponding loan,
     * sets the return date, and calculates any potential fine.
     * @param book The book being returned.
     * @param student The student returning the book.
     */
    @Transactional
    public void processReturn(Book book, Student student) {
        Optional<Loan> optionalLoan = loanRepository.findLastSuccessfulIssueLoanForBook(book);

        if (optionalLoan.isPresent()) {
            Loan loan = optionalLoan.get();
            loan.setReturnDate(LocalDate.now());
            calculateFine(loan);
            loanRepository.save(loan);
        } else {
            // Log an error or throw an exception if the loan record is not found
            // This case should ideally not happen if the logic is sound.
        }
    }

    /**
     * Calculates the fine for a late loan and updates the loan entity.
     * @param loan The loan entity to calculate the fine for.
     */
    public void calculateFine(Loan loan) {
        // Predefined loan period (e.g., 15 days)
        long ALLOWED_DAYS = 15;
        double DAILY_FINE = 1.00;

        LocalDate issueDate = loan.getIssueDate();
        LocalDate returnDate = loan.getReturnDate();

        if (returnDate != null) {
            // Calculate the total duration of the loan
            long noOfDaysPassed = ChronoUnit.DAYS.between(issueDate, returnDate);

            if (noOfDaysPassed > ALLOWED_DAYS) {
                long daysLate = noOfDaysPassed - ALLOWED_DAYS;
                double fineAmount = daysLate * DAILY_FINE;
                loan.setFineAmount(fineAmount);
            } else {
                loan.setFineAmount(0.00); // No fine
            }
        }
    }
}