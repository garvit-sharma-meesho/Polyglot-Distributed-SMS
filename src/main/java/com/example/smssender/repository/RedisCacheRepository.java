package com.example.smssender.repository;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import com.example.smssender.exception.SmsCacheException;

@Repository
public class RedisCacheRepository implements CacheRepository {
    private StringRedisTemplate redisTemplate;

    public RedisCacheRepository(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void save(String key, String value) {
        try {
            redisTemplate.opsForValue().set(key, value);
        } catch (Exception e) {
            throw new SmsCacheException("Failed to save data to the cache.");
        }
    }

    @Override
    public String get(String key) {
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            throw new SmsCacheException("Failed to get data from the cache.");
        }
    }
}
