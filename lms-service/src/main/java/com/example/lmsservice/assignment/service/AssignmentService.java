package com.example.lmsservice.assignment.service;

import com.example.lmsservice.assignment.dto.*;
import com.example.lmsservice.assignment.entity.Assignment;
import com.example.lmsservice.assignment.entity.LatePolicy;
import com.example.lmsservice.assignment.entity.Submission;
import com.example.lmsservice.assignment.entity.SubmissionStatus;
import com.example.lmsservice.assignment.repository.AssignmentRepository;
import com.example.lmsservice.assignment.repository.SubmissionRepository;
import com.example.lmsservice.cohort.entity.Cohort;
import com.example.lmsservice.cohort.repository.CohortRepository;
import com.example.lmsservice.course.entity.Course;
import com.example.lmsservice.enrollment.entity.EnrollmentStatus;
import com.example.lmsservice.enrollment.repository.EnrollmentRepository;
import com.example.lmsservice.user.entity.Role;
import com.example.lmsservice.user.entity.User;
import com.example.lmsservice.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AssignmentService {
    private final AssignmentRepository assignmentRepository;
    private final CohortRepository cohortRepository;
    private final UserRepository userRepository;
    public final SubmissionRepository submissionRepository;
    public final LatePolicyFactory latePolicyFactory;
    private final EnrollmentRepository enrollmentRepository;

    //     * 1. Create an assignment (POST /api/v1/cohorts/{id}/assignments)
//            *    - Allowed: The course's instructor ONLY.
    @Transactional
    public AssignmentResponse createAssignment(CreateAssignmentRequest request, Long cohortId, String username) {
        Cohort cohort = cohortRepository.findById(cohortId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cohort not found"));

        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (!cohort.getCourse().getInstructor().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User is not the course's instructor");
        }

        if (request.latePolicy() == LatePolicy.FIXED_PENALTY && request.penaltyPercent() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Penalty percent is required for FIXED_PENALTY");
        }

        Assignment assignment = new Assignment();
        assignment.setCohort(cohort);
        assignment.setTitle(request.title());
        assignment.setDescription(request.description());
        assignment.setMaxScore(request.maxScore());
        assignment.setDueAt(request.dueAt());
        assignment.setLatePolicy(request.latePolicy());
        assignment.setPenaltyPercent(
                request.latePolicy() == LatePolicy.FIXED_PENALTY ? request.penaltyPercent() : null
        );

        Assignment saved = assignmentRepository.save(assignment);
        return AssignmentResponse.from(saved);


    }

    @Transactional
    public SubmissionResponse submitAssignment(CreateSubmissionRequest request, Long assignmentId, String username) {
        User student = userRepository.findByEmail(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Assignment not found"));

        boolean isActiveEnrolled = enrollmentRepository.existsByStudentIdAndCohortIdAndStatus(
                student.getId(),
                assignment.getCohort().getId(),
                EnrollmentStatus.ACTIVE
        );
        if (!isActiveEnrolled) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Student does not have an active enrollment in this cohort");
        }

        if (submissionRepository.existsByAssignmentIdAndStudentId(assignmentId, student.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You have already submitted this assignment");
        }

        LocalDateTime submittedAt = LocalDateTime.now();
        boolean isLate = latePolicyFactory
                .getLateStrategy(assignment.getLatePolicy())
                .handleSubmission(submittedAt, assignment.getDueAt());

        Submission submission = new Submission();
        submission.setAssignment(assignment);
        submission.setStudent(student);
        submission.setContent(request.content());
        submission.setSubmittedAt(submittedAt);
        submission.setLate(isLate);
        submission.setStatus(SubmissionStatus.SUBMITTED);

        Submission saved = submissionRepository.save(submission);
        return SubmissionResponse.from(saved);
    }

    public SubmissionResponse getSubmission(Long id, String username) {
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        Submission submission = submissionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Submission not found"));

        boolean isStudent = submission.getStudent().getId().equals(user.getId());
        boolean isInstructor = submission.getAssignment().getCohort().getCourse().getInstructor().getId().equals(user.getId());
        boolean isAdmin = user.getRole() == Role.ADMIN;

        if (!isStudent && !isInstructor && !isAdmin) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Submission not found");
        }

        return SubmissionResponse.from(submission);
    }

    @Transactional
    public SubmissionResponse updateGrade(GradeSubmissionRequest gradeRequest, Long id, String username) {
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        Submission submission = submissionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Submission not found"));

        Assignment assignment = submission.getAssignment();

        boolean isInstructor = assignment.getCohort().getCourse().getInstructor().getId().equals(user.getId());
        if (!isInstructor) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the course's instructor can grade this submission");
        }

        if (gradeRequest.score().compareTo(BigDecimal.valueOf(assignment.getMaxScore())) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Score cannot exceed maxScore");
        }

        BigDecimal finalScore = latePolicyFactory
                .getLateStrategy(assignment.getLatePolicy())
                .calculateFinalScore(gradeRequest.score(), assignment.getPenaltyPercent(), submission.getLate());

        submission.setScore(gradeRequest.score());
        submission.setFinalScore(finalScore);
        submission.setFeedback(gradeRequest.feedback());
        submission.setStatus(SubmissionStatus.GRADED);

        Submission saved = submissionRepository.save(submission);

        return SubmissionResponse.from(saved);
    }
//     * 3. Grade (PUT /api/v1/submissions/{id}/grade)
//            *    - Allowed: The course's instructor ONLY.
//            *    - Score between 0 and maxScore, plus written feedback.
//            *    - finalScore = score, reduced by penaltyPercent when the submission is late under FIXED_PENALTY.
}
/*
 * ============================================================
 * ASSIGNMENTS, SUBMISSIONS & GRADE CALCULATOR REQUIREMENTS
 * ============================================================
 *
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
 * 4. View a submission (GET /api/v1/submissions/{id})
 *    - Allowed: The student who wrote it, the course's instructor, or ADMIN.
 *    - Anyone else gets 404 (NOT 403), so they cannot learn that the submission exists.
 *
 * 5. Grade calculator
 *    - Final grade = (sum of student's finalScores / sum of maxScores of all cohort's assignments) * 100.
 *    - A missing submission counts as 0.
 *    - Use BigDecimal, 2 decimal places, rounding HALF_UP. Use streams.
 *    - TDD: Build it test-first -> commit the failing tests BEFORE the implementation (Git history will be checked!).
 */