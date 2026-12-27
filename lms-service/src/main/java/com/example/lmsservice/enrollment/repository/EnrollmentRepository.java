package com.example.lmsservice.enrollment.repository;

import com.example.lmsservice.enrollment.entity.Enrollment;
import com.example.lmsservice.enrollment.entity.EnrollmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Range;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    boolean existsByStudentIdAndCohortId(Long studentId, Long cohortId);
    @Query("""
    SELECT COUNT(e) > 0
    FROM Enrollment e
    WHERE e.student.id = :studentId
      AND e.status = :status
      AND e.cohort.id IN (
          SELECT c.id
          FROM Cohort c
          WHERE c.course.id = :prerequisiteCourseId
      )
""")
    boolean hasPassedPrerequisite(
            @Param("studentId") Long studentId,
            @Param("prerequisiteCourseId") Long prerequisiteCourseId,
            @Param("status") EnrollmentStatus status
    );

    long countByCohortIdAndStatus(Long cohortId, EnrollmentStatus status);

    List<Enrollment> findByStudentId(Long studentId);

    Page<Enrollment> findByCohortId(Long cohortId, Pageable pageable);

    List<Enrollment> findByCohortIdAndStatus(Long cohortId, EnrollmentStatus status);
    Optional<List<Enrollment>> findByCohortId(Long cohortId);

    @Query("""
    SELECT CASE
        WHEN SUM(a.maxScore) IS NULL OR SUM(a.maxScore) = 0 THEN 0
        ELSE (SUM(COALESCE(s.finalScore, 0)) * 100.0) / SUM(a.maxScore)
    END
    FROM Enrollment e
    LEFT JOIN Assignment a ON a.cohort.id = e.cohort.id
    LEFT JOIN Submission s ON s.assignment.id = a.id
        AND s.student.id = e.student.id
        AND s.status = com.example.lmsservice.assignment.entity.SubmissionStatus.GRADED
    WHERE e.id = :enrollmentId
""")
    BigDecimal computeFinalGrade(@Param("enrollmentId") Long enrollmentId);

    boolean existsByStudentIdAndCohortIdAndStatus(Long studentId, Long cohortId, EnrollmentStatus status);
}
