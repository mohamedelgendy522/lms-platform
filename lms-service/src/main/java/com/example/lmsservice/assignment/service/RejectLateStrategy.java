package com.example.lmsservice.assignment.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Component("rejectLateStrategy")
public class RejectLateStrategy implements LateStrategy {

    @Override
    public boolean handleSubmission(LocalDateTime submittedAt, LocalDateTime dueAt) {
        if (submittedAt.isAfter(dueAt)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "DEADLINE_PASSED");
        }
        return false;
    }

    @Override
    public BigDecimal calculateFinalScore(BigDecimal score, Integer penaltyPercent, boolean isLate) {
        return score.setScale(2, RoundingMode.HALF_UP);
    }
}