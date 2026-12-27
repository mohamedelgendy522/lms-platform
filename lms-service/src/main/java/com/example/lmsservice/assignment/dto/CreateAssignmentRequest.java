package com.example.lmsservice.assignment.dto;

import com.example.lmsservice.assignment.entity.LatePolicy;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record CreateAssignmentRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must not exceed 200 characters")
        String title,

        @NotBlank(message = "Description is required")
        String description,

        @NotNull(message = "Max score is required")
        @Min(value = 1, message = "Max score must be greater than 0")
        Integer maxScore,

        @NotNull(message = "Due date is required")
        LocalDateTime dueAt,

        @NotNull(message = "Late policy is required")
        LatePolicy latePolicy,

        @Min(value = 0, message = "Penalty percent must be between 0 and 50")
        @Max(value = 50, message = "Penalty percent must be between 0 and 50")
        Integer penaltyPercent
) {}