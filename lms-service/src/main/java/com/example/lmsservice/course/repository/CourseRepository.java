package com.example.lmsservice.course.repository;

import com.example.lmsservice.course.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {
}
