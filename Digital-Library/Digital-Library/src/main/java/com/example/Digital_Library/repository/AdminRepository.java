package com.example.Digital_Library.repository;

import com.example.Digital_Library.model.Admin;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {
    @Query("SELECT a FROM Admin a LEFT JOIN a.requests r GROUP BY a ORDER BY COUNT(r) ASC LIMIT 1")
    Optional<Admin> findAdminWithLeastRequests();

    // Find the Admin by the linked User ID, eagerly fetching the User details
    @Query("SELECT a FROM Admin a JOIN FETCH a.user u WHERE u.id = :userId")
    Optional<Admin> findByUserIdWithUser(@Param("userId") Long userId);
}
