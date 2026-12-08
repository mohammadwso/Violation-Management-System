package com.example.violationmanagementsystem.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;

@RequiredArgsConstructor
@Slf4j
@Service
public class SchedulerService {

    private final ViolationService violationService;

    @Scheduled(cron = "0 0 */6 * * *")
    private void releaseAssignedViolations() {
        log.info("Releasing Exceeded assignment..., {}", Instant.now());
        violationService.releaseAssignedViolations();
        log.info("Finished Releasing Exceeded assignments., {}", Instant.now());
    }

    @Scheduled(cron = "0 0 0 * * *")
    private void releaseExpiredViolations() {
        violationService.releaseExpiredViolations();
    }
}
