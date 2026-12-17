package com.example.lmsservice.lesson.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LessonRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must not exceed 200 characters")
        String title,

        @NotBlank(message = "Content is required")
        String content,

        @NotNull(message = "orderIndex is required")
        @Min(value = 1, message = "orderIndex must be at least 1")
        Integer orderIndex,

        @NotNull(message = "durationMinutes is required")
        @Min(value = 1, message = "durationMinutes must be at least 1")
        Integer durationMinutes
) {}