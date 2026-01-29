package com.example.smssender.model;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document(collection = "sms_logs")
public class SmsLog {
    @Id
    private String phoneNumber;
    private String message;
    private LocalDateTime timestamp;
}
