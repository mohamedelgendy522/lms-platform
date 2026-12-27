package com.example.lmsservice.cohort.service;

import com.example.lmsservice.assignment.entity.Assignment;
import com.example.lmsservice.assignment.entity.Submission;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class GradeCalculator {

    public BigDecimal calculateFinalGrade(List<Assignment> assignments, List<Submission> submissions) {
        return BigDecimal.ZERO;
    }
}