package com.example.Digital_Library.service;

import com.example.Digital_Library.model.Student;
import com.example.Digital_Library.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

//Specialization of @Component
//Holds the business logic for the application
@Service
public class StudentService {

    //final bcz --> guarantees that the dependency is set only once and is thread-safe.
    private final StudentRepository studentRepository;

    @Autowired
    //Automatically injects the StudentRepositroy bean it
    //created earlier into this class
    //Dependency injection & IoC
    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student createStudent(Student student) {
        // Here, you can add any business logic before saving,
        // such as validating the student's name or ID format.
        return studentRepository.save(student);
    }

    public Optional<Student> findById(Long id) {
        return studentRepository.findById(id);
    }
}
