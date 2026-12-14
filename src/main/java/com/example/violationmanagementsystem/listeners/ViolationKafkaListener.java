package com.example.violationmanagementsystem.listeners;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class ViolationKafkaListener {

    @KafkaListener(topics = "violations", groupId = "vms")
    public void onNewViolationDetected(ConsumerRecord<String, String> record) {
        log.info("Received violation: {}", record);
        log.info("Violation Headers: {}", record.headers());
        log.info("Violation Key: {}", record.key());
        log.info("Violation Value: {}", record.value());
    }
}
