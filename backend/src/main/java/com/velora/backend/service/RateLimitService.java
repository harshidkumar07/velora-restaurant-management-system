package com.velora.backend.service;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class RateLimitService {

    private static final int MAX_REQUESTS = 5;
    private static final long WINDOW_MS = Duration.ofMinutes(10).toMillis();

    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

    public void checkLimit(String action, HttpServletRequest request) {
        String key = action + ":" + request.getRemoteAddr();
        long now = System.nanoTime();

        AtomicBoolean allowed = new AtomicBoolean(false);

        buckets.compute(key, (k, bucket) -> {
            if (bucket == null || now - bucket.windowStart >= WINDOW_MS * 1_000_000) {
                allowed.set(true);
                return new Bucket(now, 1);
            }

            if (bucket.count < MAX_REQUESTS) {
                allowed.set(true);
                return new Bucket(bucket.windowStart, bucket.count + 1);
            }

            return bucket;
        });

        if (!allowed.get()) {
            throw new ResponseStatusException(
                HttpStatus.TOO_MANY_REQUESTS,
                "Too many requests. Please try again later."
            );
        }
    }

    private record Bucket(long windowStart, int count) {}
}
