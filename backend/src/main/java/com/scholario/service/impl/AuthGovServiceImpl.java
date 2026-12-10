package com.scholario.service.impl;

import com.scholario.dto.PagedResponse;
import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;
import com.scholario.exception.GlobalExceptionHandler.AppException;
import com.scholario.repository.*;
import com.scholario.security.JwtTokenProvider;
import com.scholario.security.TenantAccessHelper;
import com.scholario.security.UserPrincipal;
import com.scholario.service.AuthGovService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AuthGovServiceImpl implements AuthGovService {

    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final SchoolRepository schoolRepo;
    private final ParentRepository parentRepo;
    private final RefreshTokenRepository refreshRepo;
    private final AuditLogRepository auditRepo;
    private final SystemSettingRepository settingRepo;
    private final PasswordEncoder encoder;
    private final JwtTokenProvider jwtProvider;
    private final TenantAccessHelper tenant;

    @Override
    @Transactional
    public AuthResponse login(LoginRequest req) {
        User u = userRepo.findByEmail(req.email().trim().toLowerCase())
                .orElseThrow(() -> AppException.unauthorized("Invalid email or password"));
        if (!"ACTIVE".equalsIgnoreCase(u.getStatus()) || u.isDeleted()) {
            throw AppException.forbidden("Account is inactive");
        }
        if (!encoder.matches(req.password(), u.getPasswordHash())) {
            throw AppException.unauthorized("Invalid email or password");
        }
        return issueTokens(u);
    }

    @Override
    @Transactional
    public AuthResponse refresh(RefreshRequest req) {
        RefreshToken rt = refreshRepo.findByToken(req.refreshToken())
                .orElseThrow(() -> AppException.unauthorized("Invalid refresh token"));
        if (rt.isRevoked() || rt.getExpiresAt().isBefore(Instant.now())) {
            throw AppException.unauthorized("Refresh token expired or revoked");
        }
        rt.setRevoked(true);
        refreshRepo.save(rt);
        User u = userRepo.findById(rt.getUserId())
                .orElseThrow(() -> AppException.unauthorized("User not found"));
        return issueTokens(u);
    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            refreshRepo.findByToken(refreshToken).ifPresent(rt -> {
                rt.setRevoked(true);
                refreshRepo.save(rt);
            });
        }
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (userRepo.existsByEmail(email)) {
            throw AppException.conflict("Email is already registered");
        }
        School school = req.schoolId() != null
                ? schoolRepo.findById(req.schoolId()).orElseThrow(() -> AppException.notFound("School not found"))
                : schoolRepo.findByDeletedFalseOrderByIdAsc().stream().findFirst()
                .orElseThrow(() -> AppException.badRequest("No active school configured"));
        Role parentRole = roleRepo.findByCode("PARENT").orElseThrow();
        User u = userRepo.save(User.builder()
                .schoolId(school.getId())
                .fullName(req.fullName().trim())
                .email(email)
                .phone(req.phone().trim())
                .passwordHash(encoder.encode(req.password()))
                .status("ACTIVE")
                .roles(Set.of(parentRole))
                .build());
        parentRepo.save(Parent.builder()
                .schoolId(school.getId())
                .userId(u.getId())
                .fullName(u.getFullName())
                .email(u.getEmail())
                .phone(u.getPhone())
                .build());
        tenant.audit(school.getId(), "REGISTER", "User", u.getId(), "Self-registered Parent account: " + email);
        return issueTokens(u);
    }

    @Override
    @Transactional
    public Map<String, String> forgotPassword(ForgotPasswordRequest req) {
        User u = userRepo.findByEmail(req.email().trim().toLowerCase())
                .orElseThrow(() -> AppException.notFound("No account found for email"));
        String token = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        u.setResetToken(token);
        u.setResetTokenExpiry(Instant.now().plusSeconds(1800));
        userRepo.save(u);
        return Map.of("message", "Reset token generated", "devResetToken", token);
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest req) {
        User u = userRepo.findByEmail(req.email().trim().toLowerCase())
                .orElseThrow(() -> AppException.notFound("Account not found"));
        if (u.getResetToken() == null || !u.getResetToken().equals(req.token().trim())
                || u.getResetTokenExpiry() == null || u.getResetTokenExpiry().isBefore(Instant.now())) {
            throw AppException.badRequest("Invalid or expired password reset token");
        }
        u.setPasswordHash(encoder.encode(req.newPassword()));
        u.setResetToken(null);
        u.setResetTokenExpiry(null);
        userRepo.save(u);
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordRequest req) {
        UserPrincipal up = tenant.current();
        User u = userRepo.findById(up.getId()).orElseThrow(() -> AppException.notFound("Account not found"));
        if (!encoder.matches(req.currentPassword(), u.getPasswordHash())) {
            throw AppException.badRequest("Current password is incorrect");
        }
        u.setPasswordHash(encoder.encode(req.newPassword()));
        userRepo.save(u);
        tenant.audit(u.getSchoolId(), "CHANGE_PASSWORD", "User", u.getId(), "User updated own password");
    }

    @Override
    public AuthUserDto me() {
        UserPrincipal up = tenant.current();
        User u = userRepo.findById(up.getId()).orElseThrow();
        return toDto(u);
    }

    @Override
    public List<School> listSchools() {
        UserPrincipal p = tenant.current();
        if (p.isSuperAdmin()) {
            return schoolRepo.findByDeletedFalseOrderByIdAsc();
        }
        return schoolRepo.findById(p.getSchoolId()).map(List::of).orElse(List.of());
    }

    @Override
    @Transactional
    public School createSchool(SchoolRequest req) {
        if (schoolRepo.findByCode(req.code().trim()).isPresent()) {
            throw AppException.conflict("School code already exists");
        }
        School s = schoolRepo.save(School.builder()
                .code(req.code().trim().toUpperCase())
                .name(req.name().trim())
                .registrationNumber(req.registrationNumber())
                .address(req.address()).city(req.city()).district(req.district())
                .stateName(req.stateName()).pinCode(req.pinCode())
                .contactNumber(req.contactNumber()).email(req.email()).website(req.website())
                .principalName(req.principalName())
                .affiliationBoard(req.affiliationBoard() != null ? req.affiliationBoard() : "CBSE")
                .schoolType(req.schoolType() != null ? req.schoolType() : "K12_PUBLIC")
                .workingDays(req.workingDays() != null ? req.workingDays() : "MON,TUE,WED,THU,FRI,SAT")
                .schoolTimings(req.schoolTimings() != null ? req.schoolTimings() : "08:00 AM - 02:30 PM")
                .subscriptionPlan(req.subscriptionPlan() != null ? req.subscriptionPlan() : "ENTERPRISE")
                .status("ACTIVE")
                .build());
        tenant.audit(s.getId(), "CREATE", "School", s.getId(), "Created school " + s.getName());
        return s;
    }

    @Override
    @Transactional
    public School updateSchool(Long id, SchoolRequest req) {
        tenant.assertSchoolMatch(id);
        School s = schoolRepo.findById(id).orElseThrow(() -> AppException.notFound("School not found"));
        s.setName(req.name().trim());
        s.setRegistrationNumber(req.registrationNumber());
        s.setAddress(req.address());
        s.setCity(req.city());
        s.setDistrict(req.district());
        s.setStateName(req.stateName());
        s.setPinCode(req.pinCode());
        s.setContactNumber(req.contactNumber());
        s.setEmail(req.email());
        s.setWebsite(req.website());
        s.setPrincipalName(req.principalName());
        if (req.affiliationBoard() != null) s.setAffiliationBoard(req.affiliationBoard());
        if (req.schoolType() != null) s.setSchoolType(req.schoolType());
        if (req.workingDays() != null) s.setWorkingDays(req.workingDays());
        if (req.schoolTimings() != null) s.setSchoolTimings(req.schoolTimings());
        if (req.subscriptionPlan() != null) s.setSubscriptionPlan(req.subscriptionPlan());
        School saved = schoolRepo.save(s);
        tenant.audit(saved.getId(), "UPDATE", "School", saved.getId(), "Updated school profile");
        return saved;
    }

    @Override
    @Transactional
    public School toggleSchoolStatus(Long id, String status) {
        School s = schoolRepo.findById(id).orElseThrow(() -> AppException.notFound("School not found"));
        s.setStatus(status.toUpperCase());
        School saved = schoolRepo.save(s);
        tenant.audit(saved.getId(), "STATUS_CHANGE", "School", saved.getId(), "School status -> " + saved.getStatus());
        return saved;
    }

    @Override
    public PagedResponse<AuthUserDto> listUsers(Long schoolId, int page, int size) {
        UserPrincipal p = tenant.current();
        PageRequest pr = PageRequest.of(page, Math.min(size, 100));
        Page<User> users = p.isSuperAdmin() && schoolId == null
                ? userRepo.findByDeletedFalse(pr)
                : userRepo.findBySchoolIdAndDeletedFalse(tenant.resolveSchoolId(schoolId), pr);
        return PagedResponse.from(users.map(this::toDto));
    }

    @Override
    @Transactional
    public AuthUserDto createUser(CreateUserRequest req) {
        String email = req.email().trim().toLowerCase();
        if (userRepo.existsByEmail(email)) {
            throw AppException.conflict("Email already exists");
        }
        Long sid = tenant.resolveSchoolId(req.schoolId());
        UserPrincipal actor = tenant.current();
        if ("SUPER_ADMIN".equals(req.roleCode()) && !actor.isSuperAdmin()) {
            throw AppException.forbidden("Only Super Admin can create Super Admin users");
        }
        Role r = roleRepo.findByCode(req.roleCode().trim().toUpperCase())
                .orElseThrow(() -> AppException.badRequest("Invalid role code"));
        User u = userRepo.save(User.builder()
                .schoolId(sid)
                .fullName(req.fullName().trim())
                .email(email)
                .phone(req.phone())
                .passwordHash(encoder.encode(req.password()))
                .status("ACTIVE")
                .roles(Set.of(r))
                .build());
        tenant.audit(sid, "CREATE", "User", u.getId(), "Created user " + email + " with role " + r.getCode());
        return toDto(u);
    }

    @Override
    @Transactional
    public AuthUserDto updateUserStatus(Long userId, String status) {
        User u = userRepo.findById(userId).orElseThrow(() -> AppException.notFound("User not found"));
        tenant.assertSchoolMatch(u.getSchoolId());
        u.setStatus(status.toUpperCase());
        User saved = userRepo.save(u);
        tenant.audit(saved.getSchoolId(), "STATUS_CHANGE", "User", saved.getId(), "User status -> " + saved.getStatus());
        return toDto(saved);
    }

    @Override
    public List<Role> listRoles() {
        return roleRepo.findAll();
    }

    @Override
    public PagedResponse<AuditLog> listAuditLogs(Long schoolId, int page, int size) {
        UserPrincipal p = tenant.current();
        PageRequest pr = PageRequest.of(page, Math.min(size, 100));
        Page<AuditLog> logs = p.isSuperAdmin() && schoolId == null
                ? auditRepo.findByOrderByCreatedAtDesc(pr)
                : auditRepo.findBySchoolIdOrderByCreatedAtDesc(tenant.resolveSchoolId(schoolId), pr);
        return PagedResponse.from(logs);
    }

    @Override
    public List<SystemSetting> listSettings(Long schoolId) {
        UserPrincipal p = tenant.current();
        if (p.isSuperAdmin() && schoolId == null) {
            return settingRepo.findBySchoolIdIsNull();
        }
        return settingRepo.findBySchoolId(tenant.resolveSchoolId(schoolId));
    }

    @Override
    @Transactional
    public SystemSetting upsertSetting(Long schoolId, String key, String value, String description) {
        UserPrincipal p = tenant.current();
        Long sid = (p.isSuperAdmin() && schoolId == null) ? null : tenant.resolveSchoolId(schoolId);
        Optional<SystemSetting> existing = sid == null
                ? settingRepo.findBySchoolIdIsNullAndSettingKey(key)
                : settingRepo.findBySchoolIdAndSettingKey(sid, key);
        SystemSetting s = existing.orElse(SystemSetting.builder().schoolId(sid).settingKey(key).build());
        s.setSettingValue(value);
        if (description != null) s.setDescription(description);
        return settingRepo.save(s);
    }

    private AuthResponse issueTokens(User u) {
        String role = u.getPrimaryRoleCode();
        String access = jwtProvider.generateToken(u.getEmail(), u.getId(), u.getSchoolId(), role);
        String refresh = UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
        refreshRepo.save(RefreshToken.builder()
                .userId(u.getId())
                .token(refresh)
                .expiresAt(Instant.now().plusMillis(jwtProvider.getRefreshExpirationMs()))
                .revoked(false)
                .build());
        return new AuthResponse(access, refresh, toDto(u));
    }

    private AuthUserDto toDto(User u) {
        String schoolName = u.getSchoolId() != null
                ? schoolRepo.findById(u.getSchoolId()).map(School::getName).orElse("SCHOLARIO")
                : "Platform Global";
        List<String> perms = u.getRoles().stream()
                .flatMap(r -> r.getPermissions().stream())
                .map(Permission::getCode)
                .distinct().sorted().toList();
        return new AuthUserDto(u.getId(), u.getSchoolId(), schoolName, u.getFullName(),
                u.getEmail(), u.getPhone(), u.getPrimaryRoleCode(), u.getStatus(), perms);
    }
}
