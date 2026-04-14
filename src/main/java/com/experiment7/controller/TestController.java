package com.experiment7.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Test Controller to demonstrate:
 * - Part (b): Public vs Protected endpoints
 * - Part (c): Role-Based Access Control with @PreAuthorize
 */
@RestController
public class TestController {

    // ========== PUBLIC ENDPOINTS (no JWT needed) ==========

    @GetMapping("/api/public/hello")
    public Map<String, String> publicHello() {
        Map<String, String> response = new LinkedHashMap<>();
        response.put("message", "This is a PUBLIC endpoint - no authentication needed!");
        response.put("access", "Everyone can see this");
        return response;
    }

    @GetMapping("/api/public/status")
    public Map<String, String> serverStatus() {
        Map<String, String> response = new LinkedHashMap<>();
        response.put("status", "Server is running");
        response.put("auth", "Not required for this endpoint");
        return response;
    }

    // ========== PROTECTED ENDPOINTS (JWT required) ==========

    /**
     * Any authenticated user can access this
     */
    @GetMapping("/api/user/profile")
    public Map<String, Object> userProfile() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Welcome to your profile!");
        response.put("username", auth.getName());
        response.put("authorities", auth.getAuthorities().toString());
        response.put("access", "Any authenticated user (USER, ADMIN, MODERATOR)");
        return response;
    }

    /**
     * Any authenticated user - using @PreAuthorize
     */
    @GetMapping("/api/user/dashboard")
    @PreAuthorize("hasAuthority('ROLE_USER') or hasAuthority('ROLE_ADMIN')")
    public Map<String, String> userDashboard() {
        Map<String, String> response = new LinkedHashMap<>();
        response.put("message", "Welcome to USER dashboard");
        response.put("access", "ROLE_USER or ROLE_ADMIN");
        response.put("data", "Here is your personal dashboard data...");
        return response;
    }

    // ========== Part (c): ADMIN ONLY endpoints ==========

    /**
     * ADMIN only - secured via SecurityConfig URL pattern
     */
    @GetMapping("/api/admin/dashboard")
    public Map<String, String> adminDashboard() {
        Map<String, String> response = new LinkedHashMap<>();
        response.put("message", "Welcome to ADMIN dashboard");
        response.put("access", "ROLE_ADMIN only");
        response.put("data", "Admin-level system statistics and controls");
        return response;
    }

    /**
     * ADMIN only - secured via @PreAuthorize annotation
     */
    @GetMapping("/api/admin/users")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Map<String, String> adminManageUsers() {
        Map<String, String> response = new LinkedHashMap<>();
        response.put("message", "Admin: User Management Panel");
        response.put("access", "ROLE_ADMIN only (via @PreAuthorize)");
        response.put("action", "You can manage all users from here");
        return response;
    }

    /**
     * ADMIN only - delete operation
     */
    @DeleteMapping("/api/admin/users/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Map<String, String> adminDeleteUser(@PathVariable Long id) {
        Map<String, String> response = new LinkedHashMap<>();
        response.put("message", "User " + id + " would be deleted (demo only)");
        response.put("access", "ROLE_ADMIN only (via @PreAuthorize)");
        return response;
    }

    // ========== Part (c): MODERATOR endpoints ==========

    /**
     * MODERATOR or ADMIN - secured via SecurityConfig URL pattern
     */
    @GetMapping("/api/moderator/dashboard")
    public Map<String, String> moderatorDashboard() {
        Map<String, String> response = new LinkedHashMap<>();
        response.put("message", "Welcome to MODERATOR dashboard");
        response.put("access", "ROLE_MODERATOR or ROLE_ADMIN");
        response.put("data", "Content moderation tools and reports");
        return response;
    }

    /**
     * MODERATOR or ADMIN - using @PreAuthorize
     */
    @GetMapping("/api/moderator/reports")
    @PreAuthorize("hasAuthority('ROLE_MODERATOR') or hasAuthority('ROLE_ADMIN')")
    public Map<String, String> moderatorReports() {
        Map<String, String> response = new LinkedHashMap<>();
        response.put("message", "Content moderation reports");
        response.put("access", "ROLE_MODERATOR or ROLE_ADMIN (via @PreAuthorize)");
        return response;
    }
}
