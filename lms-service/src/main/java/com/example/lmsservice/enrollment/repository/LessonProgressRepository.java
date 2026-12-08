package com.example.lmsservice.enrollment.repository;

import com.example.lmsservice.enrollment.entity.LessonProgress;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {
}
