package com.example.lmsservice.course.dto;

import com.example.lmsservice.course.entity.CourseLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record CourseRequest(
        @NotBlank
        @Size(min = 3, max = 150)
        String title,

        @NotBlank
        String description,

        @NotNull
        CourseLevel level,

        Long prerequisiteId,

        Set<@NotBlank String> tags
) {}