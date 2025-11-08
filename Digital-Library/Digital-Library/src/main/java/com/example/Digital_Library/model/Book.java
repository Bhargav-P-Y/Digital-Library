package com.example.Digital_Library.model;


import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.io.Serializable;
import java.util.List;

@Entity
@Table(name = "books")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Book implements Serializable { // <-- 1. Implement Serializable

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    // A Book has one Author, but an Author can write many Books
    //Get the author only when needed
    //Conserve system resources and improves efficiency
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;

    // A Book can be part of many Loans

    /**
     * The side that has the foreign key is the owner
     * because it's responsible for managing the relationship in the database.
     * When you save or update an entity on the "owning" side,
     * JPA knows to automatically set or update the foreign key column
     * in the corresponding database table.
     * The "non-owning" side, marked with mappedBy, simply
     * references the relationship managed by the owner.
     *
     */
    @OneToMany(mappedBy = "book")
    @JsonIgnoreProperties("book")
    private List<Loan> loans;
}

