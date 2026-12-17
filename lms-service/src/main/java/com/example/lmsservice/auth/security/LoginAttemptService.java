package com.example.lmsservice.auth.security;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {

    private static final int MAX_ATTEMPTS = 5;
    private static final Duration WINDOW = Duration.ofMinutes(15);

    private record Attempt(int count, Instant windowStart) {}

    private final ConcurrentHashMap<String, Attempt> attempts = new ConcurrentHashMap<>();

    public boolean isBlocked(String email) {
        if (email == null) return false;
        String key = normalize(email);
        Attempt attempt = attempts.get(key);
        if (attempt == null) {
            return false;
        }
        if (isExpired(attempt, Instant.now())) {
            attempts.remove(key, attempt);
            return false;
        }
        return attempt.count() >= MAX_ATTEMPTS;
    }

    public void recordFailure(String email) {
        String key = normalize(email);
        Instant now = Instant.now();
        attempts.compute(key, (k, existing) -> {
            if (existing == null || isExpired(existing, now)) {
                return new Attempt(1, now);
            }
            return new Attempt(existing.count() + 1, existing.windowStart());
        });
    }

    public void recordSuccess(String email) {
        attempts.remove(normalize(email));
    }

    private boolean isExpired(Attempt attempt, Instant now) {
        return !now.isBefore(attempt.windowStart().plus(WINDOW));
    }

    private String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}