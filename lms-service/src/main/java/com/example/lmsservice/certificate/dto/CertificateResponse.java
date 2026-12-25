package com.example.lmsservice.certificate.dto;

import com.example.lmsservice.certificate.entity.Certificate;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CertificateResponse(
        String studentName,
        String courseTitle,
        BigDecimal finalGrade,
        LocalDateTime issuedAt
) {
    public static CertificateResponse from(Certificate certificate) {
        return new CertificateResponse(
                certificate.getEnrollment().getStudent().getFullName(),
                certificate.getEnrollment().getCohort().getCourse().getTitle(),
                certificate.getFinalGrade(),
                certificate.getIssuedAt()
        );
    }
}