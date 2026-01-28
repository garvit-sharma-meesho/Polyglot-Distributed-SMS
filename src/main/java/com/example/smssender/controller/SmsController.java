package com.example.smssender.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.smssender.model.SmsResponse;
import com.example.smssender.service.SmsService;

@RestController
@RequestMapping("/api/v1/sms")
public class SmsController {
    private final SmsService smsService;

    public SmsController(SmsService smsService) {
        this.smsService = smsService;
    }

    @PostMapping("/send")
    public SmsResponse sendSms(@RequestParam String phoneNumber, @RequestParam String message) {
        return smsService.sendSms(phoneNumber, message);
    }
}
