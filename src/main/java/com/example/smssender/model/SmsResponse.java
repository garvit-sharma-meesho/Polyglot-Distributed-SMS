package com.example.smssender.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SmsResponse {
    private boolean success;
    private String messageId;
    private String status;
} 
