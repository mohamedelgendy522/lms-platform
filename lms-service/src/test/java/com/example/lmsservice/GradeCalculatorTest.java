package com.example.lmsservice;

import com.example.lmsservice.assignment.entity.Assignment;
import com.example.lmsservice.assignment.entity.Submission;
import com.example.lmsservice.cohort.service.GradeCalculator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GradeCalculatorTest {

    private final GradeCalculator calculator = new GradeCalculator();

    @Test
    void calculatesPercentageWhenAllAssignmentsSubmitted() {
        Assignment a1 = new Assignment();
        a1.setMaxScore(100);
        Assignment a2 = new Assignment();
        a2.setMaxScore(100);

        Submission s1 = new Submission();
        s1.setFinalScore(new BigDecimal("80"));
        Submission s2 = new Submission();
        s2.setFinalScore(new BigDecimal("90"));

        BigDecimal result = calculator.calculateFinalGrade(List.of(a1, a2), List.of(s1, s2));

        assertEquals(new BigDecimal("85.00"), result);
    }

    @Test
    void missingSubmissionCountsAsZero() {
        Assignment a1 = new Assignment();
        a1.setMaxScore(100);
        Assignment a2 = new Assignment();
        a2.setMaxScore(100);

        Submission s1 = new Submission();
        s1.setFinalScore(new BigDecimal("80"));

        BigDecimal result = calculator.calculateFinalGrade(List.of(a1, a2), List.of(s1));

        assertEquals(new BigDecimal("40.00"), result);
    }

    @Test
    void roundsToTwoDecimalPlacesHalfUp() {
        Assignment a1 = new Assignment();
        a1.setMaxScore(30);

        Submission s1 = new Submission();
        s1.setFinalScore(new BigDecimal("20"));

        BigDecimal result = calculator.calculateFinalGrade(List.of(a1), List.of(s1));

        assertEquals(new BigDecimal("66.67"), result);
    }

    @Test
    void returnsZeroWhenNoAssignments() {
        BigDecimal result = calculator.calculateFinalGrade(List.of(), List.of());

        assertEquals(new BigDecimal("0.00"), result);
    }
}