package com.example.lmsservice.assignment.repository;

import com.example.lmsservice.assignment.entity.Submission;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
}
