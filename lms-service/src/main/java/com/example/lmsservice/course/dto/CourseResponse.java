package com.example.lmsservice.course.dto;

import com.example.lmsservice.course.entity.Course;
import com.example.lmsservice.course.entity.CourseLevel;
import com.example.lmsservice.course.entity.CourseStatus;
import com.example.lmsservice.course.entity.Tag;
import com.example.lmsservice.lesson.dto.LessonResponse;
import com.example.lmsservice.lesson.entity.Lesson;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record CourseResponse (
        Long id,
        String title,
        String description,
        CourseLevel level,
        CourseStatus status,
        String instructorName,
        Set<String> tags,
        List<LessonResponse> lessons,
        LocalDateTime createdAt
) implements Serializable {
    public static CourseResponse from(Course course) {
        return new CourseResponse(
                course.getId(),
                course.getTitle(),
                course.getDescription(),
                course.getLevel(),
                course.getStatus(),
                course.getInstructor().getFullName(),
                course.getTags().stream().map(Tag::getName).collect(Collectors.toSet()),
                null,
                course.getCreatedAt()
        );
    }

    public static CourseResponse withLessons(Course course) {
        List<LessonResponse> sortedLessons = course.getLessons().stream()
                .sorted(Comparator.comparing(Lesson::getOrderIndex))
                .map(LessonResponse::from)
                .toList();

        return new CourseResponse(
                course.getId(),
                course.getTitle(),
                course.getDescription(),
                course.getLevel(),
                course.getStatus(),
                course.getInstructor().getFullName(),
                course.getTags().stream().map(Tag::getName).collect(Collectors.toSet()),
                sortedLessons,
                course.getCreatedAt()
        );
    }
}