package com.example.smssender.service;

import com.example.smssender.repository.CacheRepository;
import com.example.smssender.util.CacheConstants;
import org.springframework.stereotype.Service;

@Service
public class SmsBlockService {

    private final CacheRepository cacheRepository;

    public SmsBlockService(CacheRepository cacheRepository) {
        this.cacheRepository = cacheRepository;
    }

    public void blockNumber(String phoneNumber) {
        String key = phoneNumber;
        cacheRepository.save(key, CacheConstants.STATUS_BLOCKED);
    }

    public boolean isNumberBlocked(String phoneNumber) {
        String key = phoneNumber;
        String status = cacheRepository.get(key);
        return CacheConstants.STATUS_BLOCKED.equals(status);
    }
}