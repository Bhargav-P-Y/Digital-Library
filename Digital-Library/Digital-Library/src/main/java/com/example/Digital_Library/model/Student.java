package com.example.Digital_Library.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.io.Serializable;
import java.util.List;

//Tells that the class maps to a table of the same name
@Entity
//Overrides the default behavior and explicitly tells which table name to map to
@Table(name = "students")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Student implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @NotBlank(message = "Name cannot be blank") // Validation annotation
    @Size(min = 2, max = 50, message = "Name must be between 2 and 100 characters")
    private String name;

    @OneToOne
    @JoinColumn(name = "student_id", nullable = false)
    private User user; //User is the base table having the primary key, student_id is the foreign key the owner of the relationship

    @OneToMany(mappedBy = "student")
    @JsonIgnoreProperties("student") // Breaks the infinite loop
    private List<Loan> loans;
}
