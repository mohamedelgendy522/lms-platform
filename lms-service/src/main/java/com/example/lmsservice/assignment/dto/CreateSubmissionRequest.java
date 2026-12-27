package com.example.lmsservice.assignment.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateSubmissionRequest(
        @NotBlank(message = "Content is required")
        String content
) {}