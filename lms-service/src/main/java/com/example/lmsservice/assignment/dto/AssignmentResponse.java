package com.example.lmsservice.assignment.dto;

import com.example.lmsservice.assignment.entity.Assignment;
import com.example.lmsservice.assignment.entity.LatePolicy;

import java.time.LocalDateTime;

public record AssignmentResponse(
        Long id,
        Long cohortId,
        String title,
        String description,
        Integer maxScore,
        LocalDateTime dueAt,
        LatePolicy latePolicy,
        Integer penaltyPercent
) {
    public static AssignmentResponse from(Assignment assignment) {
        return new AssignmentResponse(
                assignment.getId(),
                assignment.getCohort().getId(),
                assignment.getTitle(),
                assignment.getDescription(),
                assignment.getMaxScore(),
                assignment.getDueAt(),
                assignment.getLatePolicy(),
                assignment.getPenaltyPercent()
        );
    }
}