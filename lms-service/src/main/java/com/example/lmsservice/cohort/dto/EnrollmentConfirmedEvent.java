package com.example.lmsservice.cohort.dto;

public record EnrollmentConfirmedEvent(
        Long studentId,
        String studentEmail,
        Long cohortId,
        String cohortName
) {}