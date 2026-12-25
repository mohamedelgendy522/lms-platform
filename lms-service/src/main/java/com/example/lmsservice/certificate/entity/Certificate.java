package com.example.lmsservice.certificate.entity;

import com.example.lmsservice.enrollment.entity.Enrollment;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "certificates")
@Getter
@Setter
@NoArgsConstructor
public class Certificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enrollment_id", nullable = false, unique = true)
    private Enrollment enrollment;

    @Column(name = "verification_code", nullable = false, unique = true, length = 20)
    private String verificationCode;

    @Column(name = "final_grade", nullable = false, precision = 5, scale = 2)
    private BigDecimal finalGrade;

    @Column(name = "issued_at", nullable = false, updatable = false)
    private LocalDateTime issuedAt = LocalDateTime.now();

    private Certificate(Builder builder) {
        this.enrollment = builder.enrollment;
        this.finalGrade = builder.finalGrade;
        this.verificationCode = builder.verificationCode;
        this.issuedAt = builder.issuedAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Enrollment enrollment;
        private BigDecimal finalGrade;
        private String verificationCode;
        private LocalDateTime issuedAt;

        public Builder enrollment(Enrollment enrollment) {
            this.enrollment = enrollment;
            return this;
        }

        public Builder finalGrade(BigDecimal finalGrade) {
            this.finalGrade = finalGrade;
            return this;
        }

        public Builder verificationCode(String verificationCode) {
            this.verificationCode = verificationCode;
            return this;
        }

        public Builder issuedAt(LocalDateTime issuedAt) {
            this.issuedAt = issuedAt;
            return this;
        }

        public Certificate build() {
            if (this.enrollment == null) {
                throw new IllegalStateException("Enrollment is required");
            }
            if (this.finalGrade == null) {
                throw new IllegalStateException("Final grade is required");
            }
            if (this.verificationCode == null || this.verificationCode.isBlank()) {
                this.verificationCode = generateVerificationCode();
            }
            if (this.issuedAt == null) {
                this.issuedAt = LocalDateTime.now();
            }
            return new Certificate(this);
        }

        private String generateVerificationCode() {
            return "CERT-" + UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 12)
                    .toUpperCase();
        }
    }
}