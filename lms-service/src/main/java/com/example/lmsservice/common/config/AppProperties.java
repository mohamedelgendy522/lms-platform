package com.example.lmsservice.common.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app")
public record AppProperties(
        @Valid @NotNull Jwt jwt,
        @Valid @NotNull Cors cors,
        @Valid @NotNull Assistant assistant
) {
    public record Jwt(
            @NotBlank String secret,
            @Min(60000) long accessTokenExpirationMs,
            @Min(60000) long refreshTokenExpirationMs
    ) {}

    public record Cors(
            @NotBlank String allowedOrigin
    ) {}

    public record Assistant(
            @NotBlank String url,
            @NotBlank String internalKey,
            @Min(1) int rateLimitPerHour
    ) {}
}