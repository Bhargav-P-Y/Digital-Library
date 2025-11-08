package com.example.Digital_Library.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Request implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Use an enum for the request type for better type safety
    @Enumerated(EnumType.STRING)
    private RequestType type;

    // Use an enum for the status field
    @Enumerated(EnumType.STRING)
    private RequestStatus status;

    private LocalDateTime requestDate;
    private String adminComment; // Corrected field name

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne
    @JoinColumn(name = "admin_id") // Can be null if not yet assigned
    private Admin admin;

    @ManyToOne
    @JoinColumn(name = "book_id")
    private Book book;
}