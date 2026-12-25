package com.example.lmsservice.lesson.controller;

import com.example.lmsservice.cohort.service.cohortService;
import com.example.lmsservice.lesson.dto.LessonProgressResponse;
import com.example.lmsservice.lesson.service.LessonService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/enrollment")
@RequiredArgsConstructor
public class LessonController {
    private final LessonService lessonService;

    @PostMapping("/enrollments/{id}/lessons/{lessonId}/complete")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<LessonProgressResponse> completeLesson(
            Authentication authentication,
            @PathVariable Long id,
            @PathVariable Long lessonId
    ) {
        return ResponseEntity.ok(
                lessonService.completeLesson(authentication.getName(), id, lessonId)
        );
    }
}
