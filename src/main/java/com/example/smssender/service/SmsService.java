package com.example.smssender.service;

import org.springframework.stereotype.Service;

import com.example.smssender.model.SmsResponse;

@Service
public class SmsService {
    private final SmsBlockService blockService;

    public SmsService(SmsBlockService blockService) {
        this.blockService = blockService;
    }

    public SmsResponse sendSms(String phoneNumber, String message) {
        if(blockService.isNumberBlocked(phoneNumber)) {
            return new SmsResponse(false, "NA", "BLOCKED");
        }

        return Sms3PService.sendSms(phoneNumber, message);
    }
}
