package com.example.lmsservice.user.dto;

import com.example.lmsservice.user.entity.Role;
import com.example.lmsservice.user.entity.User;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        Role role
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole()
        );
    }
}