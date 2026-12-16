package com.velora.backend.config;

import com.velora.backend.service.AdminService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AdminDataInitializer {

    @Bean
    public CommandLineRunner createInitialAdmin(
            AdminService adminService,
            @Value("${app.admin.username:}") String username,
            @Value("${app.admin.password:}") String password) {

        return args -> {
            System.out.println("Admin initializer started.");
            System.out.println("Username configured: " + !username.isBlank());
            System.out.println("Password configured: " + !password.isBlank());

            if (username.isBlank() || password.isBlank()) {
                System.out.println("Admin creation skipped: missing environment variables.");
                return;
            }

            if (password.length() < 12) {
                throw new IllegalStateException(
                        "Initial admin password must be at least 12 characters"
                );
            }

            try {
                adminService.createAdmin(username, password);
                System.out.println("Initial admin account created.");
            } catch (IllegalArgumentException exception) {
                if ("Username already exists".equals(exception.getMessage())) {
                    System.out.println("Admin account already exists.");
                } else {
                    throw exception;
                }
            }
        };
    }
}
