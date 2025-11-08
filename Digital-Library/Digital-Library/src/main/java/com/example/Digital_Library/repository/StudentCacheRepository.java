package com.example.Digital_Library.repository;


import com.example.Digital_Library.model.Student;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.concurrent.TimeUnit;

@Repository
public class StudentCacheRepository {

    // Key used to store Student objects in the Redis Hash structure
    private static final String KEY = "STUDENT";

    // RedisTemplate injected to interact with Redis
    private final RedisTemplate<String, Object> redisTemplate;

    public StudentCacheRepository(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Saves a student object to the Redis cache.
     * The student is stored in a hash structure under the key "STUDENT".
     */
    public void saveStudentInCache(Student student) {
        // Use Redis Hash operations (opsForHash)
        // Hash Key: Student's ID
        // Hash Value: Student object (will be serialized to JSON)
        redisTemplate.opsForHash().put(KEY, student.getId().toString(), student);

        // Optional: Set a Time-To-Live (TTL) for the cache entry (e.g., 1 hour)
        redisTemplate.expire(KEY, 1, TimeUnit.HOURS);
    }

    /**
     * Retrieves a student object from the Redis cache by their ID.
     */
    public Student getStudentFromCache(Long studentId) {
        // Retrieve the student object from the hash
        return (Student) redisTemplate.opsForHash().get(KEY, studentId.toString());
    }

    /**
     * Deletes a student entry from the cache.
     */
    public void deleteStudentFromCache(Long studentId) {
        redisTemplate.opsForHash().delete(KEY, studentId.toString());
    }
}
