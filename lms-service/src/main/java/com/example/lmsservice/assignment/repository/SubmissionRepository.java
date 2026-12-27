package com.example.lmsservice.assignment.repository;

import com.example.lmsservice.assignment.entity.Submission;
import com.example.lmsservice.assignment.entity.SubmissionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    Optional<Submission> findById(Long id);
    boolean existsByAssignmentIdAndStudentId(Long assignmentId, Long studentId);
    List<Submission> findByStudentIdAndAssignmentCohortIdAndStatus(Long studentId, Long cohortId, SubmissionStatus status);
}
