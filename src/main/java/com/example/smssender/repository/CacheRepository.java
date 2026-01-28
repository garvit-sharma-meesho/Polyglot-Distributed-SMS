package com.example.smssender.repository;

public interface CacheRepository {
    void save(String key, String value);
    String get(String key);
}
