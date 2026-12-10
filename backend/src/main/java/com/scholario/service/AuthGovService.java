package com.scholario.service;

import com.scholario.dto.PagedResponse;
import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;
import java.util.List;
import java.util.Map;

public interface AuthGovService {
    AuthResponse login(LoginRequest req);
    AuthResponse refresh(RefreshRequest req);
    void logout(String refreshToken);
    AuthResponse register(RegisterRequest req);
    Map<String, String> forgotPassword(ForgotPasswordRequest req);
    void resetPassword(ResetPasswordRequest req);
    void changePassword(ChangePasswordRequest req);
    AuthUserDto me();

    List<School> listSchools();
    School createSchool(SchoolRequest req);
    School updateSchool(Long id, SchoolRequest req);
    School toggleSchoolStatus(Long id, String status);

    PagedResponse<AuthUserDto> listUsers(Long schoolId, int page, int size);
    AuthUserDto createUser(CreateUserRequest req);
    AuthUserDto updateUserStatus(Long userId, String status);
    List<Role> listRoles();
    PagedResponse<AuditLog> listAuditLogs(Long schoolId, int page, int size);
    List<SystemSetting> listSettings(Long schoolId);
    SystemSetting upsertSetting(Long schoolId, String key, String value, String description);
}
