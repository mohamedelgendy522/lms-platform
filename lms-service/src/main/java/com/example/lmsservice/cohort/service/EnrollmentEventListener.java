package com.example.lmsservice.cohort.service;

import com.example.lmsservice.cohort.dto.EnrollmentConfirmedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EnrollmentEventListener {

    @EventListener
    public void handleEnrollmentConfirmed(EnrollmentConfirmedEvent event) {
        log.info("Welcome {}! You have been successfully enrolled in cohort '{}' (ID: {})",
                event.studentEmail(), event.cohortName(), event.cohortId());
    }
}
