package com.example.lmsservice.assignment.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Component("fixedPenaltyStrategy")
public class FixedPenaltyStrategy implements LateStrategy {

    @Override
    public boolean handleSubmission(LocalDateTime submittedAt, LocalDateTime dueAt) {
        return submittedAt.isAfter(dueAt);
    }

    @Override
    public BigDecimal calculateFinalScore(BigDecimal score, Integer penaltyPercent, boolean isLate) {
        if (!isLate) {
            return score.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal multiplier = BigDecimal.valueOf(100 - penaltyPercent)
                .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);

        return score.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
    }
}