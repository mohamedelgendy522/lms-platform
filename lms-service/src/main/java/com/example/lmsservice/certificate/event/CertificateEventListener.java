package com.example.lmsservice.certificate.event;

import com.example.lmsservice.certificate.event.CertificateIssuedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CertificateEventListener {

    @EventListener
    public void handleCertificateIssued(CertificateIssuedEvent event) {
        log.info("Certificate issued [code={}] for student {} (ID: {}) in cohort {} with grade {}",
                event.verificationCode(),
                event.studentEmail(),
                event.studentId(),
                event.cohortId(),
                event.finalGrade());
    }
}