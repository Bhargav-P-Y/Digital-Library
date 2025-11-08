package com.example.Digital_Library.service;

import com.example.Digital_Library.DTO.AdminCreationDTO;
import com.example.Digital_Library.DTO.StudentRegistrationDTO;
import com.example.Digital_Library.model.Student;
import com.example.Digital_Library.model.User;
import com.example.Digital_Library.model.Admin;

import com.example.Digital_Library.repository.AdminRepository;
import com.example.Digital_Library.repository.UserRepository;
import com.example.Digital_Library.repository.StudentRepository;
import com.example.Digital_Library.repository.StudentCacheRepository;
import com.example.Digital_Library.repository.AdminCacheRepository;


import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AdminRepository adminRepository;
    private final StudentRepository studentRepository;
    private final StudentCacheRepository studentCacheRepository;
    private final AdminCacheRepository adminCacheRepository;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, AdminRepository adminRepository,
                       StudentRepository studentRepository, StudentCacheRepository studentCacheRepository, AdminCacheRepository adminCacheRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminRepository = adminRepository;
        this.studentRepository = studentRepository;
        this.studentCacheRepository = studentCacheRepository;
        this.adminCacheRepository = adminCacheRepository;
    }

    /**
     * Locates the user based on the username. In the actual implementation, the search
     * might be case-sensitive, or other custom criteria might be applied.
     *
     * @param username The username to load.
     * @return A fully populated UserDetails object (which is your User entity).
     * @throws UsernameNotFoundException if the user could not be found.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<User> userOptional = userRepository.findByUsername(username);

        if (userOptional.isEmpty()) {
            throw new UsernameNotFoundException("User not found with username: " + username);
        }

        User user = userOptional.get();

        // --- TEMPORARY DEBUG PRINT ---
        System.out.println("User loaded: " + user.getUsername());
        System.out.println("Authorities loaded: " + user.getAuthorities());
        // --- END DEBUG PRINT ---

        return user;
    }

    @Transactional
    public Admin createAdmin(AdminCreationDTO adminCreationDto) {
        // 1-3. User creation and save
        User user = new User();
        user.setUsername(adminCreationDto.getUsername());
        user.setPassword(passwordEncoder.encode(adminCreationDto.getPassword()));
        user.setAuthorities("ADMIN");
        User savedUser = userRepository.save(user);

        // 4-5. Admin entity creation and link
        Admin newAdmin = new Admin();
        newAdmin.setName(adminCreationDto.getName());
        newAdmin.setUser(savedUser);

        // 6. Save the Admin entity and ASSIGN the result!
        Admin savedAdmin = adminRepository.save(newAdmin); // FIX: Assignment here

        // 7. Save to Redis Cache
        // Now 'savedAdmin' is a fully persisted entity with an ID.
        adminCacheRepository.saveAdminInCache(savedAdmin);

        return savedAdmin;
    }

    @Transactional
    public Student createStudent(StudentRegistrationDTO studentRegistrationDto) {
        // 1. Create and configure the User object
        User user = new User();
        user.setUsername(studentRegistrationDto.getUsername());
        user.setPassword(passwordEncoder.encode(studentRegistrationDto.getPassword()));
        user.setAuthorities("STUDENT");

        // 2. Save the User entity to get the User ID
        User savedUser = userRepository.save(user);

        // 3. Create and configure the Student entity
        Student newStudent = new Student();
        newStudent.setName(studentRegistrationDto.getName());
        newStudent.setUser(savedUser);

        // 4. Save the Student entity to the database to get the Student ID
        Student savedStudent = studentRepository.save(newStudent); // <-- Use the saved object!

        // 5. TASK 21: Save the Student to the Redis cache
        // IMP: This must happen AFTER saving to the DB so the Student object has its generated ID.
        studentCacheRepository.saveStudentInCache(savedStudent); // <-- NEW LINE

        return savedStudent;
    }

    @Transactional(readOnly = true)
    public Optional<Student> findStudentById(Long studentId) {
        // 1. Check the Redis Cache first
        Student student = studentCacheRepository.getStudentFromCache(studentId);
        if (student != null) {
            System.out.println("--- FETCHING STUDENT ID " + studentId + " FROM REDIS CACHE ---");
            return Optional.of(student);
        }

        // 2. If not found in cache, fetch from the database
        System.out.println("--- FETCHING STUDENT ID " + studentId + " FROM DATABASE ---");
        Optional<Student> studentOptional = studentRepository.findById(studentId);

        // 3. If found in DB, save it back to the cache before returning (Cache-Aside Pattern)
        studentOptional.ifPresent(studentCacheRepository::saveStudentInCache);

        return studentOptional;
    }

    public Optional<Admin> findById(Long adminId) {
        return adminRepository.findById(adminId);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    // 2. Update findAdminByUserId (Cache Lookup)
    @Transactional(readOnly = true)
    public Optional<Admin> findAdminByUserId(Long userId) {
        // In a production app, you would cache by User ID, but for simplicity,
        // we'll assume the User ID is the Admin's ID after lookup/association.

        // First, fetch the Admin record to get its primary key (ID)
        Optional<Admin> adminOptional = adminRepository.findByUserIdWithUser(userId);

        if (adminOptional.isEmpty()) {
            return Optional.empty();
        }

        Long adminId = adminOptional.get().getId();

        // Check the Redis Cache
        Admin admin = adminCacheRepository.getAdminFromCache(adminId);
        if (admin != null) {
            System.out.println("--- FETCHING ADMIN ID " + adminId + " FROM REDIS CACHE ---");
            return Optional.of(admin);
        }

        // If not found in cache, save the DB result to cache and return
        adminOptional.ifPresent(adminCacheRepository::saveAdminInCache);

        return adminOptional;
    }
}
