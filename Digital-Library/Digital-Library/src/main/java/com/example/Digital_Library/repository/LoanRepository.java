package com.example.Digital_Library.repository;

import com.example.Digital_Library.model.Book;
import com.example.Digital_Library.model.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    //It's a SQL query --> nativeQuery = true
    //?1 Positional parameter, meaning the first parameter in the method is used here
    @Query(value = "SELECT * FROM loan WHERE book_id = ?1 AND return_date IS NULL ORDER BY issue_date DESC LIMIT 1", nativeQuery = true)
    Optional<Loan> findLastSuccessfulIssueLoanForBook(Book book);
}
