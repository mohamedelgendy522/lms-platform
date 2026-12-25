package com.example.lmsservice.enrollment.dto;

import com.example.lmsservice.enrollment.entity.Enrollment;
import com.example.lmsservice.enrollment.entity.EnrollmentStatus;

import java.time.LocalDateTime;

public record EnrollmentResponse(
        Long id,
        Long studentId,
        Long cohortId,
        EnrollmentStatus status,
        LocalDateTime enrolledAt
) {
    public static EnrollmentResponse from(Enrollment enrollment) {
        return new EnrollmentResponse(
                enrollment.getId(),
                enrollment.getStudent().getId(),
                enrollment.getCohort().getId(),
                enrollment.getStatus(),
                enrollment.getEnrolledAt()
        );
    }
}
