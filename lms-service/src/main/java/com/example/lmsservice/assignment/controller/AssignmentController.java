package com.example.lmsservice.assignment.controller;

import com.example.lmsservice.assignment.dto.*;
import com.example.lmsservice.assignment.entity.Assignment;
import com.example.lmsservice.assignment.service.AssignmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AssignmentController {
    private final AssignmentService assignmentService;


    @PostMapping("/cohorts/{id}/assignments")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<AssignmentResponse> createAssignment(
            @Valid @RequestBody CreateAssignmentRequest assignmentRequest,
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assignmentService.createAssignment(assignmentRequest, id, authentication.getName()));
    }

    @PostMapping("/assignments/{id}/submissions")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<SubmissionResponse> submitAssignment(
            @Valid @RequestBody CreateSubmissionRequest request,
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assignmentService.submitAssignment(request, id, authentication.getName()));
    }


    @PutMapping("/submissions/{id}/grade")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<SubmissionResponse> updateGrade(
            @Valid @RequestBody GradeSubmissionRequest gradeRequest,
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(assignmentService.updateGrade(gradeRequest, id, authentication.getName()));
    }

    @GetMapping("/submissions/{id}")
    public ResponseEntity<SubmissionResponse> getSubmission(@PathVariable Long id,
                                                            Authentication authentication) {
        return ResponseEntity.ok(assignmentService.getSubmission(id,authentication.getName()));
    }
}
/*
 * ============================================================
 * ASSIGNMENTS, SUBMISSIONS & GRADE CALCULATOR REQUIREMENTS
 * ============================================================
 *
 * 1. Create an assignment (POST /api/v1/cohorts/{id}/assignments)
 *    - Allowed: The course's instructor ONLY.
 *
 * 2. Submit (POST /api/v1/assignments/{id}/submissions)
 *    - Allowed: STUDENT with an ACTIVE enrollment in that cohort.
 *    - One submission per student per assignment -> otherwise 409.
 *    - Late submissions follow the assignment's late policy:
 *        * REJECT_LATE   : late submission returns 422 DEADLINE_PASSED.
 *        * FIXED_PENALTY : late submission is accepted and marked late = true.
 *    - Architecture:
 *        * Implement each late policy as its own class behind one interface (Strategy pattern).
 *        * A factory picks the right one from the enum (Factory pattern).
 *        * Use @Qualifier to tell the two beans apart.
 *        * NO if/switch on the policy inside the submission service.
 *
 * 3. Grade (PUT /api/v1/submissions/{id}/grade)
 *    - Allowed: The course's instructor ONLY.
 *    - Score between 0 and maxScore, plus written feedback.
 *    - finalScore = score, reduced by penaltyPercent when the submission is late under FIXED_PENALTY.
 *
 *
 * 5. Grade calculator
 *    - Final grade = (sum of student's finalScores / sum of maxScores of all cohort's assignments) * 100.
 *    - A missing submission counts as 0.
 *    - Use BigDecimal, 2 decimal places, rounding HALF_UP. Use streams.
 *    - TDD: Build it test-first -> commit the failing tests BEFORE the implementation (Git history will be checked!).
 */