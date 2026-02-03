package com.example.smssender.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.example.smssender.model.SmsLog;
import com.example.smssender.model.SmsResponse;

@Service
public class SmsService {
    private final SmsBlockService blockService;
    private final ProducerService producerService;

    public SmsService(SmsBlockService blockService, ProducerService producerService) {
        this.blockService = blockService;
        this.producerService = producerService;
    }

    public SmsResponse sendSms(String phoneNumber, String message) {
        if(blockService.isNumberBlocked(phoneNumber)) {
            return new SmsResponse(false, "NA", "BLOCKED");
        }

        SmsResponse smsResponse = Sms3PService.sendSms(phoneNumber, message);

        if(smsResponse.isSuccess()) {
            SmsLog smsLog = new SmsLog();
            smsLog.setPhoneNumber(phoneNumber);
            smsLog.setMessage(message);
            smsLog.setTimestamp(LocalDateTime.now());

            //Produce SMS Log to Kafka
            producerService.sendSmsLog(smsLog);
        }

        return smsResponse;
    }
} 
