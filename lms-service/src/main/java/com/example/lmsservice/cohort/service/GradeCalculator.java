package com.example.lmsservice.cohort.service;

import com.example.lmsservice.assignment.entity.Assignment;
import com.example.lmsservice.assignment.entity.Submission;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

@Component
public class GradeCalculator {

    public BigDecimal calculateFinalGrade(List<Assignment> assignments, List<Submission> submissions) {
        if (assignments == null || assignments.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal totalMaxScore = assignments.stream()
                .map(a -> BigDecimal.valueOf(a.getMaxScore()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalMaxScore.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal totalFinalScore = submissions == null ? BigDecimal.ZERO : submissions.stream()
                .map(Submission::getFinalScore)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return totalFinalScore
                .multiply(BigDecimal.valueOf(100))
                .divide(totalMaxScore, 2, RoundingMode.HALF_UP);
    }
}