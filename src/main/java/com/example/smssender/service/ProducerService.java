package com.example.smssender.service;

import com.example.smssender.model.SmsLog;

public interface ProducerService {
    public void sendSmsLog(SmsLog smsLog);
}
