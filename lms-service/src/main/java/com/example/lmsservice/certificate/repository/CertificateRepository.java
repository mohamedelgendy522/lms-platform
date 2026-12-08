package com.example.lmsservice.certificate.repository;

import com.example.lmsservice.certificate.entity.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {
}
