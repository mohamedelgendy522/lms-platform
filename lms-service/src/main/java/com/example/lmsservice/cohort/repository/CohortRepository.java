package com.example.lmsservice.cohort.repository;

import com.example.lmsservice.cohort.entity.Cohort;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CohortRepository extends JpaRepository<Cohort, Long> {
}
