package com.example.lmsservice.certificate.event;

import java.math.BigDecimal;

public record CertificateIssuedEvent(
        Long certificateId,
        String verificationCode,
        Long studentId,
        String studentEmail,
        Long cohortId,
        BigDecimal finalGrade
) {}