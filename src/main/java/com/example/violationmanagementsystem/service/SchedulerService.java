package com.example.violationmanagementsystem.service;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Slf4j
@Service
public class SchedulerService {

    @Autowired
    ViolationService violationService;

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
