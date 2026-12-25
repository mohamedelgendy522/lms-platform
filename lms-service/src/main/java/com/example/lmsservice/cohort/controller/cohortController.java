package com.example.lmsservice.cohort.controller;

import com.example.lmsservice.certificate.dto.CertificateResponse;
import com.example.lmsservice.cohort.dto.CohortRequest;
import com.example.lmsservice.cohort.dto.CohortResponse;
import com.example.lmsservice.cohort.dto.LeaderboardEntryResponse;
import com.example.lmsservice.cohort.entity.CohortStatus;
import com.example.lmsservice.cohort.service.cohortService;
import com.example.lmsservice.enrollment.dto.EnrollmentResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/")
@RequiredArgsConstructor
public class cohortController {
    private final cohortService cohortService;

    @PostMapping("/admin/cohorts")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CohortResponse> openCohort(@Valid @RequestBody CohortRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cohortService.openCohort(request));
    }

    @PatchMapping("/admin/cohorts/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CohortResponse> updateCohortStatus(@PathVariable Long id,
                                                             @Valid @RequestBody CohortStatus status) {
        return ResponseEntity.ok(cohortService.updateCohortStatus(id,status));
    }

    @PostMapping("/cohorts/{id}/enrollments")
    @PreAuthorize("hasRole('STUDENTS')")
    public ResponseEntity<EnrollmentResponse> enrollStudent(Authentication authentication
                                                           ,@PathVariable Long id) {
        return ResponseEntity.ok(cohortService.enrollStudent(authentication.getName(), id));
    }

    @DeleteMapping("/enrollments/{id}")
    public ResponseEntity<EnrollmentResponse> withdraw(Authentication authentication
            , @PathVariable Long id){
        return ResponseEntity.ok(cohortService.withdraw(authentication.getName(), id));
    }

    @GetMapping("/enrollments/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<EnrollmentResponse>> myEnrollments(Authentication authentication) {
        return ResponseEntity.ok(cohortService.myEnrollments(authentication.getName()));
    }

    @GetMapping("/admin/cohorts/{id}/enrollments")
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public ResponseEntity<Page<EnrollmentResponse>> getCohortEnrollments(@PathVariable Long id,
            Authentication authentication,
            @PageableDefault(size = 20) Pageable pageable)
    {
        return ResponseEntity.ok(cohortService.getCohortEnrollments(id, authentication.getName(), pageable));
    }

    @PostMapping("/admin/cohorts/{id}/close")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CohortResponse> closeCohort(@PathVariable Long id) {
        return ResponseEntity.ok(cohortService.closeCohort(id));
    }

    @GetMapping("/certificates/verify/{code}")
    public ResponseEntity<CertificateResponse> verifyCertificate(@PathVariable String code) {
        return ResponseEntity.ok(cohortService.verifyCertificate(code));
    }

    @GetMapping("/cohorts/{id}/leaderboard")
    @PreAuthorize("hasAnyRole('STUDENT', 'INSTRUCTOR')")
    public ResponseEntity<List<LeaderboardEntryResponse>> getLeaderboard(
            Authentication authentication,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(cohortService.getLeaderboard(authentication.getName(), id));
    }
}
