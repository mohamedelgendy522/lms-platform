package com.example.lmsservice.cohort.dto;

import com.example.lmsservice.enrollment.entity.Enrollment;
import java.math.BigDecimal;

public record LeaderboardEntryResponse(
        Long studentId,
        String studentName,
        BigDecimal finalGrade
) {
    public static LeaderboardEntryResponse from(Enrollment enrollment) {
        return new LeaderboardEntryResponse(
                enrollment.getStudent().getId(),
                enrollment.getStudent().getFullName(),
                enrollment.getFinalGrade()
        );
    }
}