package com.example.smssender.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.example.smssender.model.SmsLog;

import lombok.extern.slf4j.Slf4j;


@Service
@Slf4j
public class KafkaProducerService implements ProducerService{
    private final KafkaTemplate<String, SmsLog> kafkaTemplate;

    @Value("${app.kafka.topic.sms-logs}")
    private String topicName;

    public KafkaProducerService(KafkaTemplate<String, SmsLog> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void sendSmsLog(SmsLog smsLog) {
        // We use the phone number as the 'Key' to ensure all logs for 
        // the same number go to the same Kafka partition (Order Guarantee)
        kafkaTemplate.send(topicName, smsLog.getPhoneNumber(), smsLog)
            .addCallback(
                result -> log.info("Kafka: Message sent to partition {} with offset {}", 
                            result.getRecordMetadata().partition(), 
                            result.getRecordMetadata().offset()),
                ex -> log.error("Kafka: Failed to publish log for {}", smsLog.getPhoneNumber(), ex)
            );
    }
}
