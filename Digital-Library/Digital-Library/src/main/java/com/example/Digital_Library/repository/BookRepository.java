package com.example.Digital_Library.repository;

import com.example.Digital_Library.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    // Spring Data JPA automatically provides methods like findById, findAll, save, & delete etc.
}
