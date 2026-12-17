package com.example.lmsservice.auth.repository;

import com.example.lmsservice.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthRepository extends JpaRepository<User, Long> {
}
