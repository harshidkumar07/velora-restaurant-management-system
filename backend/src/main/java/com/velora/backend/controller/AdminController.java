package com.velora.backend.controller;

import com.velora.backend.dto.AdminLoginRequest;
import com.velora.backend.dto.ChangePasswordRequest;
import com.velora.backend.entity.Admin;
import com.velora.backend.service.AdminService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/login")
    public Map<String, String> login(
            @Valid @RequestBody AdminLoginRequest request,
            HttpServletRequest httpRequest) {

        Admin admin;

        try {
            admin = adminService.authenticate(
                    request.getUsername(), request.getPassword()
            );
        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(
                    HttpStatus.LOCKED, exception.getMessage()
            );
        }

        if (admin == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Invalid username or password"
            );
        }

        HttpSession oldSession = httpRequest.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }

        HttpSession session = httpRequest.getSession(true);
        session.setAttribute("adminId", admin.getId());
        session.setAttribute("adminUsername", admin.getUsername());

        return Map.of(
                "message", "Login successful",
                "username", admin.getUsername()
        );
    }

    @PostMapping("/logout")
    public Map<String, String> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        return Map.of("message", "Logged out successfully");
    }

    @GetMapping("/me")
    public Map<String, String> currentAdmin(HttpSession session) {
        Object username = session.getAttribute("adminUsername");

        if (username == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Not logged in"
            );
        }

        return Map.of("username", username.toString());
    }

    @PutMapping("/password")
    public Map<String, String> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            HttpSession session) {

        String username = session.getAttribute("adminUsername").toString();

        adminService.changePassword(
                username,
                request.getCurrentPassword(),
                request.getNewPassword()
        );

        return Map.of("message", "Password changed successfully");
    }
}
