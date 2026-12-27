package com.example.lmsservice.common.annotations;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.Pattern;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = {})
@Pattern(regexp = "^01[0125]\\d{8}$")
@ReportAsSingleViolation
public @interface EgyptianMobile {
    String message() default "Invalid Egyptian mobile number";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}