package com.example.lmsservice.lesson.service;

import com.example.lmsservice.cohort.entity.Cohort;
import com.example.lmsservice.cohort.entity.CohortStatus;
import com.example.lmsservice.enrollment.entity.Enrollment;
import com.example.lmsservice.enrollment.entity.EnrollmentStatus;
import com.example.lmsservice.enrollment.entity.LessonProgress;
import com.example.lmsservice.enrollment.repository.EnrollmentRepository;
import com.example.lmsservice.lesson.dto.LessonProgressResponse;
import com.example.lmsservice.lesson.entity.Lesson;
import com.example.lmsservice.lesson.repository.LessonRepository;
import com.example.lmsservice.user.entity.User;
import com.example.lmsservice.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import com.example.lmsservice.enrollment.repository.LessonProgressRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class LessonService {
    private final LessonRepository lessonRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final LessonProgressRepository lessonProgressRepository;
    @Transactional
    public LessonProgressResponse completeLesson(String username, Long enrollmentId, Long lessonId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enrollment not found"));

        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (!enrollment.getStudent().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only complete lessons for your own enrollment");
        }

        if (enrollment.getStatus() != EnrollmentStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Enrollment is not active");
        }

        Cohort cohort = enrollment.getCohort();
        if (cohort.getStatus() != CohortStatus.IN_PROGRESS) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cohort is not in progress");
        }

        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lesson not found"));

        Long courseId = cohort.getCourse().getId();
        if (!lesson.getCourse().getId().equals(courseId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Lesson does not belong to this cohort's course");
        }

        LessonProgress progress = lessonProgressRepository
                .findByEnrollmentIdAndLessonId(enrollmentId, lessonId)
                .orElseGet(() -> {
                    LessonProgress newProgress = new LessonProgress();
                    newProgress.setEnrollment(enrollment);
                    newProgress.setLesson(lesson);
                    newProgress.setCompletedAt(LocalDateTime.now());
                    return lessonProgressRepository.save(newProgress);
                });

        int percentage = calculateProgressPercentage(enrollmentId, courseId);
        return LessonProgressResponse.from(progress, percentage);
    }

    private int calculateProgressPercentage(Long enrollmentId, Long courseId) {
        long totalLessons = lessonRepository.countByCourseId(courseId);
        if (totalLessons == 0) {
            return 0;
        }
        long completedLessons = lessonProgressRepository.countByEnrollmentId(enrollmentId);
        return (int) Math.round((completedLessons * 100.0) / totalLessons);
    }
}
