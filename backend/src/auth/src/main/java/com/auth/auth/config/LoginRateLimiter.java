package com.auth.auth.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class LoginRateLimiter {
    private static final int MAX_ATTEMPTS = 30;
    public static final long WINDOW_SECONDS = 60;
    private static final Duration WINDOW = Duration.ofSeconds(WINDOW_SECONDS);

    private final Cache<String, Attempts> attempts = Caffeine.newBuilder()
        .maximumSize(10_000)
        .expireAfterWrite(WINDOW)
        .build();

    public boolean tryAcquire(String source) {
        Attempts updated = attempts.asMap().compute(source, (key, previous) -> {
            long now = System.nanoTime();
            if (previous == null || now - previous.startedAt() >= WINDOW.toNanos()) {
                return new Attempts(now, 1);
            }
            return new Attempts(previous.startedAt(), Math.min(MAX_ATTEMPTS + 1, previous.count() + 1));
        });
        return updated.count() <= MAX_ATTEMPTS;
    }

    private record Attempts(long startedAt, int count) {}
}
