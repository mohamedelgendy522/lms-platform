package com.example.lmsservice.auth.controller;

import com.example.lmsservice.auth.dto.AuthResponse;
import com.example.lmsservice.auth.dto.LoginRequest;
import com.example.lmsservice.auth.dto.RegisterRequest;
import com.example.lmsservice.auth.service.AuthService;
import com.example.lmsservice.user.dto.UserResponse;
import com.example.lmsservice.user.entity.Role;
import com.example.lmsservice.user.entity.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest registerRequest) {
        UserResponse user = authService.register(registerRequest, Role.STUDENT);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        AuthResponse authResponse = authService.login(loginRequest);
        return ResponseEntity.ok(authResponse);
    }

}
