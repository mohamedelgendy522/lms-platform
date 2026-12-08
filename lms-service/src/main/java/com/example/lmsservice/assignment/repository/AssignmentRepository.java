package com.example.lmsservice.assignment.repository;

import com.example.lmsservice.assignment.entity.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
}
