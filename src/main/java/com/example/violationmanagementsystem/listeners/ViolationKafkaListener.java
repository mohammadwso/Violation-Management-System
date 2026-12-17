package com.example.violationmanagementsystem.listeners;

import com.example.violationmanagementsystem.dto.message.VimViolationMessage;

import com.example.violationmanagementsystem.exception.InvalidViolationMessageException;
import com.example.violationmanagementsystem.factory.VimViolationFactory;
import com.example.violationmanagementsystem.service.IngestViolationService;
import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.databind.json.JsonMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;



@Slf4j
@RequiredArgsConstructor
@Component
public class ViolationKafkaListener {

    private final IngestViolationService ingestViolationService;
    private final VimViolationFactory vimViolationFactory;
    private final JsonMapper jsonMapper;

    // vim
    @KafkaListener(topics = "violations", groupId = "vms")
    public void onNewVimViolationDetected(String payload) {

        // 1. read the violation
        // 2. send to ingest service
        // 3. change the object into a (vim,cctv, etc.) violation object
        // 4. ingest it in the violations service


        try {
            VimViolationMessage vimViolationMessage = jsonMapper.readValue(payload, VimViolationMessage.class);

            log.info("Received violation: {}", vimViolationMessage);
            ingestViolationService.ingest(vimViolationMessage, vimViolationFactory);
        } catch (JacksonException e) {
            log.error("Exception consuming Kafka message: {}", payload);
            throw new InvalidViolationMessageException("Invalid JSON: " + e.getOriginalMessage());
        }

        /**
         *
         log.info("Received violation: {}", record);
         log.info("Violation Headers: {}", record.headers());
         log.info("Violation Key: {}", record.key());
         log.info("Violation Value: {}", record.value());
         */
    }

    private void onUnknownMessageConsumed(Object payload) {
        log.info("Received unknown message: {}", payload);

        // TODO: message logging
    }

    // consume dead letter into db
}
