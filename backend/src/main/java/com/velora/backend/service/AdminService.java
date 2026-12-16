package com.velora.backend.service;

import com.velora.backend.entity.Admin;
import com.velora.backend.repository.AdminRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

@Service
public class AdminService {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCK_TIME_MS = 15 * 60 * 1000;

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    private final ConcurrentHashMap<String, LoginAttempt> loginAttempts =
            new ConcurrentHashMap<>();

    public AdminService(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Admin createAdmin(String username, String password) {
        if (username == null || username.isBlank()
                || password == null || password.length() < 12) {
            throw new IllegalArgumentException(
                    "Valid username and a password of at least 12 characters are required"
            );
        }

        username = username.trim();

        if (adminRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists");
        }

        Admin admin = new Admin();
        admin.setUsername(username);
        admin.setPassword(passwordEncoder.encode(password));

        return adminRepository.save(admin);
    }

    public Admin authenticate(String username, String password) {
        if (username == null || password == null
                || username.isBlank() || password.isBlank()) {
            return null;
        }

        String key = username.trim().toLowerCase();
        long now = System.currentTimeMillis();

        LoginAttempt attempt = loginAttempts.get(key);

        if (attempt != null && attempt.lockedUntil > now) {
            throw new IllegalStateException(
                    "Account temporarily locked. Try again after 15 minutes."
            );
        }

        if (attempt != null && attempt.lockedUntil > 0
                && attempt.lockedUntil <= now) {
            loginAttempts.remove(key);
        }

        Admin admin = adminRepository.findByUsername(username.trim())
                .orElse(null);

        if (admin != null && passwordEncoder.matches(
                password, admin.getPassword())) {

            loginAttempts.remove(key);
            return admin;
        }

        loginAttempts.compute(key, (k, current) -> {
            if (current == null || current.lockedUntil > 0) {
                return new LoginAttempt(1, 0);
            }

            int failures = current.failedAttempts + 1;

            if (failures >= MAX_FAILED_ATTEMPTS) {
                return new LoginAttempt(
                        failures, now + LOCK_TIME_MS
                );
            }

            return new LoginAttempt(failures, 0);
        });

        return null;
    }

    public void changePassword(
            String username,
            String currentPassword,
            String newPassword) {

        Admin admin = adminRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException("Admin not found"));

        if (currentPassword == null
                || !passwordEncoder.matches(
                        currentPassword, admin.getPassword())) {
            throw new IllegalArgumentException(
                    "Current password is incorrect"
            );
        }

        if (newPassword == null || newPassword.length() < 12) {
            throw new IllegalArgumentException(
                    "New password must be at least 12 characters"
            );
        }

        admin.setPassword(passwordEncoder.encode(newPassword));
        adminRepository.save(admin);
    }

    private static class LoginAttempt {
        private final int failedAttempts;
        private final long lockedUntil;

        private LoginAttempt(int failedAttempts, long lockedUntil) {
            this.failedAttempts = failedAttempts;
            this.lockedUntil = lockedUntil;
        }
    }
}
