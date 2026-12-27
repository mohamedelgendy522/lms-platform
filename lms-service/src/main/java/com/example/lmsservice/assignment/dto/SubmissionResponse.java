package com.example.lmsservice.assignment.dto;

import com.example.lmsservice.assignment.entity.Submission;
import com.example.lmsservice.assignment.entity.SubmissionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SubmissionResponse(
        Long id,
        Long assignmentId,
        Long studentId,
        String studentName,
        String content,
        LocalDateTime submittedAt,
        Boolean late,
        BigDecimal score,
        BigDecimal finalScore,
        String feedback,
        SubmissionStatus status
) {
    public static SubmissionResponse from(Submission submission) {
        return new SubmissionResponse(
                submission.getId(),
                submission.getAssignment().getId(),
                submission.getStudent().getId(),
                submission.getStudent().getFullName(),
                submission.getContent(),
                submission.getSubmittedAt(),
                submission.getLate(),
                submission.getScore(),
                submission.getFinalScore(),
                submission.getFeedback(),
                submission.getStatus()
        );
    }
}