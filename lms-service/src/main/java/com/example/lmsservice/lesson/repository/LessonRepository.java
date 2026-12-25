package com.example.lmsservice.lesson.repository;

import com.example.lmsservice.lesson.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LessonRepository extends JpaRepository<Lesson, Long> {
    boolean existsByCourseIdAndOrderIndex(Long courseId, Integer orderIndex);
    boolean existsByCourseId(Long courseId);
    Long countByCourseId(Long courseId);
}
