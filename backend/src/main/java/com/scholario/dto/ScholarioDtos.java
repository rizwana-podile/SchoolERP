package com.scholario.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public final class ScholarioDtos {
    private ScholarioDtos() {}

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record RefreshRequest(@NotBlank String refreshToken) {}
    public record RegisterRequest(@NotBlank String fullName, @NotBlank @Email String email,
                                  @NotBlank String phone, @NotBlank @Size(min = 6) String password,
                                  Long schoolId) {}
    public record ForgotPasswordRequest(@NotBlank @Email String email) {}
    public record ResetPasswordRequest(@NotBlank @Email String email, @NotBlank String token,
                                          @NotBlank @Size(min = 6) String newPassword) {}
    public record ChangePasswordRequest(@NotBlank String currentPassword,
                                        @NotBlank @Size(min = 6) String newPassword) {}

    public record AuthUserDto(Long id, Long schoolId, String schoolName, String fullName, String email,
                              String phone, String role, String status, List<String> permissions) {}
    public record AuthResponse(String accessToken, String refreshToken, AuthUserDto user) {}

    public record SchoolRequest(@NotBlank String code, @NotBlank String name, String registrationNumber,
                                String address, String city, String district, String stateName,
                                String pinCode, String contactNumber, String email, String website,
                                String principalName, String affiliationBoard, String schoolType,
                                String workingDays, String schoolTimings, String subscriptionPlan) {}

    public record CreateUserRequest(Long schoolId, @NotBlank String fullName, @NotBlank @Email String email,
                                    String phone, @NotBlank String password, @NotBlank String roleCode) {}

    public record AdmissionRequest(Long schoolId, Long academicYearId, @NotBlank String applicantName,
                                   @NotNull LocalDate dateOfBirth, @NotBlank String gender,
                                   Long targetClassId, @NotBlank String parentName,
                                   @NotBlank String parentPhone, @NotBlank @Email String parentEmail,
                                   String address, String previousSchool, String previousGrade, String remarks) {}

    public record AdmissionApproveRequest(@NotNull Long classRoomId, @NotNull Long sectionId,
                                          Integer rollNumber, boolean createAccounts) {}

    public record StudentRequest(Long schoolId, @NotBlank String fullName, @NotNull LocalDate dateOfBirth,
                                 @NotBlank String gender, String bloodGroup, String phone, String email,
                                 String address, String emergencyContact, String previousSchool,
                                 @NotNull Long classRoomId, @NotNull Long sectionId, Integer rollNumber,
                                 String category, String medicalNotes,
                                 String parentName, String parentEmail, String parentPhone) {}

    public record PromoteStudentsRequest(@NotNull List<Long> studentIds, @NotNull Long targetAcademicYearId,
                                         @NotNull Long targetClassRoomId, @NotNull Long targetSectionId) {}

    public record AttendanceMarkItem(@NotNull Long studentId, @NotBlank String status, String remarks) {}
    public record BulkAttendanceRequest(@NotNull Long classRoomId, @NotNull Long sectionId,
                                        @NotNull LocalDate attendanceDate,
                                        @NotEmpty List<AttendanceMarkItem> records) {}
    public record AttendanceCorrectionRequest(@NotNull Long attendanceId, @NotBlank String requestedStatus,
                                              @NotBlank String reason) {}

    public record MarksEntryItem(@NotNull Long studentId, @NotNull Long subjectId,
                                 @Min(0) double obtainedMarks, String remarks) {}
    public record BulkMarksRequest(@NotNull Long examinationId, @NotEmpty List<MarksEntryItem> entries) {}

    public record CreateOrderRequest(@NotNull Long invoiceId, @NotNull @DecimalMin("1.00") BigDecimal amount) {}
    public record VerifyPaymentRequest(@NotNull Long paymentId, @NotBlank String gatewayOrderId,
                                       @NotBlank String gatewayPaymentId, @NotBlank String gatewaySignature) {}
    public record OfflinePaymentRequest(@NotNull Long invoiceId, @NotNull @DecimalMin("1.00") BigDecimal amount,
                                        @NotBlank String paymentMethod, String remarks) {}

    public record PayrollProcessRequest(@NotNull Long employeeId, @Min(1) @Max(12) int payMonth,
                                        @Min(2020) int payYear, BigDecimal bonus) {}

    public record TimetablePeriodRequest(@NotNull Long classRoomId, @NotNull Long sectionId,
                                         @NotBlank String dayOfWeek, @Min(1) int periodNumber,
                                         @NotBlank String startTime, @NotBlank String endTime,
                                         Long subjectId, Long teacherId, Long substituteTeacherId,
                                         String roomNumber, boolean breakPeriod) {}

    public record DashboardSummary(String role, Map<String, Object> kpis, List<Map<String, Object>> chartData,
                                   List<Map<String, Object>> secondaryChart, boolean demoModeNotice) {}
}
