package com.example.violationmanagementsystem.service;

import com.example.violationmanagementsystem.dto.message.ViolationMessage;
import com.example.violationmanagementsystem.entity.Violation;
import com.example.violationmanagementsystem.enums.SourceCode;
import com.example.violationmanagementsystem.factory.CctvViolationFactory;
import com.example.violationmanagementsystem.factory.ManualViolationFactory;
import com.example.violationmanagementsystem.factory.VimViolationFactory;
import com.example.violationmanagementsystem.factory.ViolationFactory;
import com.example.violationmanagementsystem.repo.VimViolationRepo;
import com.example.violationmanagementsystem.utils.MessageValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class IngestViolationService {


    private final ViolationService violationService;
    private final MessageValidator messageValidator;

    /**
     * private final VimViolationFactory vimViolationFactory;
     * private final CctvViolationFactory cctvViolationFactory;
     * private final ManualViolationFactory manualViolationFactory;
     */

    public <M extends ViolationMessage, E extends Violation> void ingest(
            M message,
            ViolationFactory<M, E> factory
    ) {
        messageValidator.validate(message);
        if (factory.alreadyIngested(message)) {
            log.info("Duplicate event {}, skipping.", message.eventId());
            return;
        }
        violationService.create(factory.toDraft(message), factory.newEntity(message));
    }

//    private Violation transform(ConsumerRecord<String, String> record) {
//        return record.toString();
//    }
//
//    private void ingest(Violation violation) {
//        violationService.ingestViolation
//    }
}
