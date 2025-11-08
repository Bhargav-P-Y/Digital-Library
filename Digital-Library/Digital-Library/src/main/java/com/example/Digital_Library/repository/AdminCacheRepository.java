package com.example.Digital_Library.repository;

import com.example.Digital_Library.model.Admin;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.concurrent.TimeUnit;

@Repository
public class AdminCacheRepository {

    private static final String KEY = "ADMIN";
    private final RedisTemplate<String, Object> redisTemplate;

    public AdminCacheRepository(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void saveAdminInCache(Admin admin) {
        redisTemplate.opsForHash().put(KEY, admin.getId().toString(), admin);
        redisTemplate.expire(KEY, 1, TimeUnit.HOURS);
    }

    public Admin getAdminFromCache(Long adminId) {
        return (Admin) redisTemplate.opsForHash().get(KEY, adminId.toString());
    }

    public void deleteAdminFromCache(Long adminId) {
        redisTemplate.opsForHash().delete(KEY, adminId.toString());
    }
}
