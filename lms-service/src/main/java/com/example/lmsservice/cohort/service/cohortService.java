package com.example.lmsservice.cohort.service;

import com.example.lmsservice.certificate.dto.CertificateResponse;
import com.example.lmsservice.certificate.entity.Certificate;
import com.example.lmsservice.certificate.event.CertificateIssuedEvent;
import com.example.lmsservice.cohort.dto.CohortRequest;
import com.example.lmsservice.cohort.dto.CohortResponse;
import com.example.lmsservice.cohort.dto.EnrollmentConfirmedEvent;
import com.example.lmsservice.cohort.dto.LeaderboardEntryResponse;
import com.example.lmsservice.cohort.entity.Cohort;
import com.example.lmsservice.cohort.entity.CohortStatus;
import com.example.lmsservice.cohort.repository.CohortRepository;
import com.example.lmsservice.course.entity.Course;
import com.example.lmsservice.course.entity.CourseStatus;
import com.example.lmsservice.course.repository.CourseRepository;
import com.example.lmsservice.enrollment.dto.EnrollmentResponse;
import com.example.lmsservice.enrollment.entity.Enrollment;
import com.example.lmsservice.enrollment.entity.EnrollmentStatus;
import com.example.lmsservice.enrollment.repository.EnrollmentRepository;
import com.example.lmsservice.user.entity.Role;
import com.example.lmsservice.user.entity.User;
import com.example.lmsservice.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.example.lmsservice.certificate.repository.CertificateRepository;


import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class cohortService {
    private final CohortRepository cohortRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final CertificateRepository certificateRepository;

    @Transactional
    public CohortResponse openCohort(CohortRequest request) {
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));

        if (course.getStatus() != CourseStatus.PUBLISHED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cohort can only be opened for a PUBLISHED course");
        }

        Cohort cohort = new Cohort();
        cohort.setCourse(course);
        cohort.setName(request.name().trim());
        cohort.setStartDate(request.startDate());
        cohort.setEndDate(request.endDate());
        cohort.setCapacity(request.capacity());
        cohort.setStatus(CohortStatus.OPEN);

        Cohort savedCohort = cohortRepository.save(cohort);
        return CohortResponse.from(savedCohort);
    }

    @Transactional
    public CohortResponse updateCohortStatus(Long id, CohortStatus status) {
        Cohort cohort = cohortRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cohort not found"));

        if (cohort.getStatus() == CohortStatus.OPEN && status == CohortStatus.IN_PROGRESS) {
            cohort.setStatus(CohortStatus.IN_PROGRESS);
        } else if ((cohort.getStatus() == CohortStatus.OPEN || cohort.getStatus() == CohortStatus.IN_PROGRESS)
                && status == CohortStatus.CANCELLED) {
            cohort.setStatus(CohortStatus.CANCELLED);
        } else {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Invalid status change");
        }

        Cohort savedCohort = cohortRepository.save(cohort);
        return CohortResponse.from(savedCohort);
    }

    @Transactional
    public EnrollmentResponse enrollStudent(String username, Long id) {
        Cohort cohort = cohortRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cohort not found"));

        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (cohort.getStatus() != CohortStatus.OPEN) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cohort is not open for enrollment");
        }

        if (enrollmentRepository.existsByStudentIdAndCohortId(user.getId(), cohort.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Student is already enrolled in this cohort");
        }

        Course prerequisite = cohort.getCourse().getPrerequisite();
        if (prerequisite != null) {
            boolean passed = enrollmentRepository.hasPassedPrerequisite(
                    user.getId(),
                    prerequisite.getId(),
                    EnrollmentStatus.PASSED
            );
            if (!passed) {
                throw new BusinessException(
                        HttpStatus.UNPROCESSABLE_ENTITY,
                        "PREREQUISITE_NOT_MET",
                        "Student has not passed the prerequisite course"
                );
            }
        }

        long activeEnrollments = enrollmentRepository.countByCohortIdAndStatus(
                cohort.getId(),
                EnrollmentStatus.ACTIVE
        );

        if (activeEnrollments >= cohort.getCapacity()) {
            throw new BusinessException(
                    HttpStatus.CONFLICT,
                    "COHORT_FULL",
                    "Cohort has reached its maximum capacity"
            );
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(user);
        enrollment.setCohort(cohort);
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        Enrollment savedEnrollment = enrollmentRepository.save(enrollment);

        eventPublisher.publishEvent(new EnrollmentConfirmedEvent(
                user.getId(),
                user.getEmail(),
                cohort.getId(),
                cohort.getName()
        ));

        return EnrollmentResponse.from(savedEnrollment);
    }
    @Transactional
    public EnrollmentResponse withdraw(String username, Long id) {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enrollment not found"));

        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (!enrollment.getStudent().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only withdraw your own enrollment");
        }

        Cohort cohort = enrollment.getCohort();
        if (cohort.getStatus() == CohortStatus.COMPLETED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot withdraw after cohort is completed");
        }

        if (enrollment.getStatus() != EnrollmentStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only active enrollments can be withdrawn");
        }

        enrollment.setStatus(EnrollmentStatus.WITHDRAWN);
        Enrollment saved = enrollmentRepository.save(enrollment);

        return EnrollmentResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> myEnrollments(String username) {
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        return enrollmentRepository.findByStudentId(user.getId()).stream()
                .map(EnrollmentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<EnrollmentResponse> getCohortEnrollments(Long cohortId, String username, Pageable pageable) {
        Cohort cohort = cohortRepository.findById(cohortId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cohort not found"));

        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        boolean isAdmin = user.getRole() == Role.ADMIN;
        boolean isCourseInstructor = cohort.getCourse().getInstructor() != null
                && cohort.getCourse().getInstructor().getId().equals(user.getId());

        if (!isAdmin && !isCourseInstructor) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only ADMIN or the course's instructor can view the roster");
        }

        return enrollmentRepository.findByCohortId(cohortId, pageable)
                .map(EnrollmentResponse::from);
    }
    @Transactional
    public CohortResponse closeCohort(Long id) {
        Cohort cohort = cohortRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cohort not found"));

        if (cohort.getStatus() != CohortStatus.IN_PROGRESS) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cohort must be in Progress");
        }

        List<Enrollment> enrollments = enrollmentRepository.findByCohortIdAndStatus(cohort.getId(), EnrollmentStatus.ACTIVE);
        for (int i = 0 ; i < enrollments.size() ; i++) {
            BigDecimal finalGrade = enrollmentRepository.computeFinalGrade(enrollments.get(i).getId())
                    .setScale(2, RoundingMode.HALF_UP);

            enrollments.get(i).setFinalGrade(finalGrade);
            if(enrollments.get(i).getFinalGrade().compareTo(BigDecimal.valueOf(60)) >= 0) {
                enrollments.get(i).setStatus(EnrollmentStatus.PASSED);
                Certificate certificate = Certificate.builder()
                        .enrollment(enrollments.get(i))
                        .finalGrade(enrollments.get(i).getFinalGrade())
                        .issuedAt(LocalDateTime.now())
                        .build();
                Certificate savedCertificate = certificateRepository.save(certificate);

                eventPublisher.publishEvent(new CertificateIssuedEvent(
                        savedCertificate.getId(),
                        savedCertificate.getVerificationCode(),
                        enrollments.get(i).getStudent().getId(),
                        enrollments.get(i).getStudent().getEmail(),
                        cohort.getId(),
                        savedCertificate.getFinalGrade()
                ));
            }
            else{
                enrollments.get(i).setStatus(EnrollmentStatus.FAILED);
            }
        }
        enrollmentRepository.saveAll(enrollments);
        cohort.setStatus(CohortStatus.COMPLETED);
        Cohort saved = cohortRepository.save(cohort);
        return CohortResponse.from(saved);
    }

    public CertificateResponse verifyCertificate(String code) {
        Certificate certificate = certificateRepository.findByVerificationCode(code)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Certificate not found"));

        return CertificateResponse.from(certificate);
    }
    public List<LeaderboardEntryResponse> getLeaderboard(String username,Long cohortId) {
        List<Enrollment> enrollments = enrollmentRepository.findByCohortId(cohortId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cohort not found"));


        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        boolean isInstructor = enrollments.get(0).getCohort().getCourse().getInstructor().getId().equals(user.getId());
        boolean isStudent = enrollments.stream()
                .anyMatch(e -> e.getStudent().getId().equals(user.getId()));

        if (!isInstructor && !isStudent) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not allowed");
        }

        for (int i = 0; i < enrollments.size(); i++) {
            BigDecimal computed = enrollmentRepository.computeFinalGrade(enrollments.get(i).getId());
            BigDecimal finalGrade = (computed != null ? computed : BigDecimal.ZERO)
                    .setScale(2, RoundingMode.HALF_UP);

            enrollments.get(i).setFinalGrade(finalGrade);
        }

        Comparator<Enrollment> comparator = Comparator
                .comparing(Enrollment::getFinalGrade, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(e -> e.getStudent().getFullName(),
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
                );

        List<LeaderboardEntryResponse> leaderboard = enrollments.stream()
                .sorted(comparator)
                .limit(10)
                .map(LeaderboardEntryResponse::from)
                .toList();

        return leaderboard;
    }
}