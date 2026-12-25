package com.example.lmsservice.lesson.dto;

import com.example.lmsservice.enrollment.entity.LessonProgress;
import java.time.LocalDateTime;

public record LessonProgressResponse(
        Long id,
        Long enrollmentId,
        Long lessonId,
        LocalDateTime completedAt,
        int progressPercentage
) {
    public static LessonProgressResponse from(LessonProgress progress, int progressPercentage) {
        return new LessonProgressResponse(
                progress.getId(),
                progress.getEnrollment().getId(),
                progress.getLesson().getId(),
                progress.getCompletedAt(),
                progressPercentage
        );
    }
}