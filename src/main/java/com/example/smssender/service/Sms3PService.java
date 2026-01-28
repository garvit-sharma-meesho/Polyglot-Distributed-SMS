package com.example.smssender.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.smssender.model.SmsResponse;
import com.example.smssender.util.Sms3PConstants;

@Service
public class Sms3PService {
    public static SmsResponse sendSms(String phoneNumber, String message) {
        System.out.println("Sending SMS to" + phoneNumber + "...");

        //MOCK SENDING LOGIC
        double probabilityOfSuccess = Math.random();
        if(probabilityOfSuccess < Sms3PConstants.SMS_FAILURE_PROBABILITY) {
            return new SmsResponse(false, "Failed to send SMS", "FAILED");
        }

        String messageId = UUID.randomUUID().toString();
        return new SmsResponse(true, messageId, "SENT");
    }
}
