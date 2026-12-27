package com.example.lmsservice.assignment.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface LateStrategy {

    boolean handleSubmission(LocalDateTime submittedAt, LocalDateTime dueAt);

    BigDecimal calculateFinalScore(BigDecimal score, Integer penaltyPercent, boolean isLate);
}