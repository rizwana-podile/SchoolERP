package com.scholario.controller;

import com.scholario.dto.ApiResponse;
import com.scholario.dto.PagedResponse;
import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;
import com.scholario.repository.SchoolRepository;
import com.scholario.service.AuthGovService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthGovController {

    private final AuthGovService authGovService;
    private final SchoolRepository schoolRepo;

    @GetMapping("/health")
    public ApiResponse<Map<String, String>> health() {
        return ApiResponse.ok(Map.of("status", "UP", "service", "SCHOLARIO-ERP"));
    }

    @GetMapping("/public/schools")
    public ApiResponse<List<School>> publicSchools() {
        return ApiResponse.ok(schoolRepo.findByDeletedFalseOrderByIdAsc());
    }

    @PostMapping("/auth/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        return ApiResponse.ok("Login successful", authGovService.login(req));
    }

    @PostMapping("/auth/refresh")
    public ApiResponse<AuthResponse> refresh(@Valid @RequestBody RefreshRequest req) {
        return ApiResponse.ok(authGovService.refresh(req));
    }

    @PostMapping("/auth/logout")
    public ApiResponse<Void> logout(@RequestBody(required = false) Map<String, String> body) {
        authGovService.logout(body != null ? body.get("refreshToken") : null);
        return ApiResponse.ok("Logged out", null);
    }

    @PostMapping("/auth/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
        return ApiResponse.ok("Registration successful", authGovService.register(req));
    }

    @PostMapping("/auth/forgot-password")
    public ApiResponse<Map<String, String>> forgot(@Valid @RequestBody ForgotPasswordRequest req) {
        return ApiResponse.ok(authGovService.forgotPassword(req));
    }

    @PostMapping("/auth/reset-password")
    public ApiResponse<Void> reset(@Valid @RequestBody ResetPasswordRequest req) {
        authGovService.resetPassword(req);
        return ApiResponse.ok("Password updated", null);
    }

    @PostMapping("/auth/change-password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest req) {
        authGovService.changePassword(req);
        return ApiResponse.ok("Password changed successfully", null);
    }

    @GetMapping("/auth/me")
    public ApiResponse<AuthUserDto> me() {
        return ApiResponse.ok(authGovService.me());
    }

    @GetMapping("/schools")
    public ApiResponse<List<School>> schools() {
        return ApiResponse.ok(authGovService.listSchools());
    }

    @PostMapping("/schools")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ApiResponse<School> createSchool(@Valid @RequestBody SchoolRequest req) {
        return ApiResponse.ok("School registered", authGovService.createSchool(req));
    }

    @PutMapping("/schools/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<School> updateSchool(@PathVariable Long id, @Valid @RequestBody SchoolRequest req) {
        return ApiResponse.ok("School updated", authGovService.updateSchool(id, req));
    }

    @PatchMapping("/schools/{id}/status")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ApiResponse<School> toggleSchool(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ApiResponse.ok(authGovService.toggleSchoolStatus(id, body.getOrDefault("status", "ACTIVE")));
    }

    @GetMapping("/users")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','HR_MANAGER')")
    public ApiResponse<PagedResponse<AuthUserDto>> users(
            @RequestParam(required = false) Long schoolId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(authGovService.listUsers(schoolId, page, size));
    }

    @PostMapping("/users")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN')")
    public ApiResponse<AuthUserDto> createUser(@Valid @RequestBody CreateUserRequest req) {
        return ApiResponse.ok("User created", authGovService.createUser(req));
    }

    @PatchMapping("/users/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN')")
    public ApiResponse<AuthUserDto> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ApiResponse.ok(authGovService.updateUserStatus(id, body.getOrDefault("status", "ACTIVE")));
    }

    @GetMapping("/roles")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN')")
    public ApiResponse<List<Role>> roles() {
        return ApiResponse.ok(authGovService.listRoles());
    }

    @GetMapping("/audit-logs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<PagedResponse<AuditLog>> auditLogs(
            @RequestParam(required = false) Long schoolId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size) {
        return ApiResponse.ok(authGovService.listAuditLogs(schoolId, page, size));
    }

    @GetMapping("/settings")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<List<SystemSetting>> settings(@RequestParam(required = false) Long schoolId) {
        return ApiResponse.ok(authGovService.listSettings(schoolId));
    }

    @PutMapping("/settings")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN')")
    public ApiResponse<SystemSetting> upsertSetting(@RequestBody Map<String, Object> body) {
        Long sid = body.get("schoolId") != null ? Long.valueOf(body.get("schoolId").toString()) : null;
        return ApiResponse.ok(authGovService.upsertSetting(
                sid,
                String.valueOf(body.get("settingKey")),
                String.valueOf(body.get("settingValue")),
                body.get("description") != null ? String.valueOf(body.get("description")) : null));
    }
}
