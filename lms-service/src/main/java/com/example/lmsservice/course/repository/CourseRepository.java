package com.example.lmsservice.course.repository;

import com.example.lmsservice.course.entity.Course;
import com.example.lmsservice.course.entity.CourseLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {
    boolean existsByTitleIgnoreCase(String title);
    boolean existsByTitleIgnoreCaseAndIdNot(String title, Long id);
    @Query("""
        SELECT DISTINCT c FROM Course c
        LEFT JOIN c.tags t
        WHERE c.status = com.example.lmsservice.course.entity.CourseStatus.PUBLISHED
          AND (:titlePattern IS NULL OR LOWER(c.title) LIKE :titlePattern)
          AND (:level IS NULL OR c.level = :level)
          AND (:tag IS NULL OR LOWER(t.name) = :tag)
        """)
    Page<Course> findPublishedCourses(
            @Param("titlePattern") String titlePattern,
            @Param("level") CourseLevel level,
            @Param("tag") String tag,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"instructor", "tags", "lessons"})
    Optional<Course> findWithDetailsById(Long id);
}
