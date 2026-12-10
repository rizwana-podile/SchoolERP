package com.scholario.service.impl;

import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;
import com.scholario.exception.GlobalExceptionHandler.AppException;
import com.scholario.repository.*;
import com.scholario.security.TenantAccessHelper;
import com.scholario.security.UserPrincipal;
import com.scholario.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attRepo;
    private final AttendanceCorrectionRepository corrRepo;
    private final StudentRepository studentRepo;
    private final AcademicYearRepository ayRepo;
    private final TeacherRepository teacherRepo;
    private final TeacherAssignmentRepository taRepo;
    private final SectionRepository sectionRepo;
    private final StudentParentRepository spRepo;
    private final ParentRepository parentRepo;
    private final NotificationRepository notifRepo;
    private final TenantAccessHelper tenant;

    @Override
    public List<Attendance> getAttendance(Long sectionId, LocalDate date, Long studentId) {
        UserPrincipal p = tenant.current();
        if ("STUDENT".equals(p.getRoleCode())) {
            Student own = tenant.getOwnStudentOrThrow(p.getId());
            return attRepo.findByStudentIdOrderByAttendanceDateDesc(own.getId());
        }
        if ("PARENT".equals(p.getRoleCode())) {
            List<Long> childIds = tenant.getLinkedChildIds(p.getId());
            if (studentId != null) {
                if (!childIds.contains(studentId)) throw AppException.forbidden("Not linked to this student");
                return attRepo.findByStudentIdOrderByAttendanceDateDesc(studentId);
            }
            return childIds.stream().flatMap(id -> attRepo.findByStudentIdOrderByAttendanceDateDesc(id).stream()).toList();
        }
        if (studentId != null) {
            Student stu = studentRepo.findById(studentId).orElseThrow(() -> AppException.notFound("Student not found"));
            tenant.assertStudentAccess(stu);
            return attRepo.findByStudentIdOrderByAttendanceDateDesc(studentId);
        }
        if (sectionId != null && date != null) {
            return attRepo.findBySchoolIdAndSectionIdAndAttendanceDate(p.getSchoolId(), sectionId, date);
        }
        return attRepo.findBySchoolIdAndAttendanceDate(p.getSchoolId(), date != null ? date : LocalDate.now());
    }

    @Override
    @Transactional
    public List<Attendance> markBulkAttendance(BulkAttendanceRequest req) {
        UserPrincipal p = tenant.current();
        Long sid = p.getSchoolId();
        if ("TEACHER".equals(p.getRoleCode())) {
            Teacher teacher = teacherRepo.findByUserId(p.getId())
                    .orElseThrow(() -> AppException.forbidden("Teacher profile not found"));
            boolean assigned = taRepo.existsByTeacherIdAndSectionId(teacher.getId(), req.sectionId())
                    || sectionRepo.findByClassTeacherId(teacher.getId()).stream().anyMatch(s -> s.getId().equals(req.sectionId()));
            if (!assigned) {
                throw AppException.forbidden("Teachers may only mark attendance for assigned sections");
            }
        }
        AcademicYear ay = ayRepo.findBySchoolIdAndCurrentTrue(sid)
                .orElseThrow(() -> AppException.badRequest("No active academic year"));
        List<Attendance> saved = new ArrayList<>();
        for (AttendanceMarkItem item : req.records()) {
            Student stu = studentRepo.findById(item.studentId())
                    .orElseThrow(() -> AppException.notFound("Student not found: " + item.studentId()));
            tenant.assertSchoolMatch(stu.getSchoolId());
            Attendance att = attRepo.findByStudentIdAndAttendanceDate(stu.getId(), req.attendanceDate())
                    .orElseGet(() -> Attendance.builder()
                            .schoolId(sid).academicYearId(ay.getId())
                            .studentId(stu.getId()).classRoomId(req.classRoomId())
                            .sectionId(req.sectionId()).attendanceDate(req.attendanceDate()).build());
            att.setStatus(item.status().toUpperCase());
            att.setRemarks(item.remarks());
            att.setMarkedBy(p.getId());
            saved.add(attRepo.save(att));

            if ("ABSENT".equalsIgnoreCase(att.getStatus())) {
                spRepo.findByStudentId(stu.getId()).forEach(sp -> parentRepo.findById(sp.getParentId()).ifPresent(par -> {
                    if (par.getUserId() != null) {
                        notifRepo.save(Notification.builder()
                                .schoolId(sid).userId(par.getUserId()).targetRole("PARENT")
                                .title("Student Absence Alert")
                                .message(stu.getFullName() + " was marked ABSENT on " + req.attendanceDate())
                                .channel("IN_APP").deliveryStatus("IN_APP_DELIVERED").build());
                    }
                }));
            }
        }
        tenant.audit(sid, "MARK_ATTENDANCE", "Attendance", req.sectionId(),
                "Marked " + saved.size() + " attendance records for " + req.attendanceDate());
        return saved;
    }

    @Override
    public Map<String, Object> studentAttendanceSummary(Long studentId) {
        Student stu = studentRepo.findById(studentId).orElseThrow(() -> AppException.notFound("Student not found"));
        tenant.assertStudentAccess(stu);
        long total = attRepo.countByStudentId(studentId);
        long present = attRepo.countByStudentIdAndStatusIn(studentId, List.of("PRESENT", "LATE", "APPROVED_LEAVE"));
        double pct = total == 0 ? 100.0 : Math.round((present * 10000.0 / total)) / 100.0;
        return Map.of(
                "studentId", studentId,
                "totalDays", total,
                "presentDays", present,
                "percentage", pct,
                "lowAttendanceAlert", total > 0 && pct < 75.0);
    }

    @Override
    public List<AttendanceCorrection> listCorrections() {
        return corrRepo.findBySchoolIdOrderByCreatedAtDesc(tenant.current().getSchoolId());
    }

    @Override
    @Transactional
    public AttendanceCorrection requestCorrection(AttendanceCorrectionRequest req) {
        Attendance att = attRepo.findById(req.attendanceId()).orElseThrow(() -> AppException.notFound("Attendance record not found"));
        tenant.assertSchoolMatch(att.getSchoolId());
        return corrRepo.save(AttendanceCorrection.builder()
                .schoolId(att.getSchoolId())
                .attendanceId(att.getId())
                .requestedBy(tenant.current().getId())
                .requestedStatus(req.requestedStatus().toUpperCase())
                .reason(req.reason())
                .approvalStatus("PENDING")
                .build());
    }

    @Override
    @Transactional
    public AttendanceCorrection reviewCorrection(Long id, String decision) {
        AttendanceCorrection c = corrRepo.findById(id).orElseThrow(() -> AppException.notFound("Correction request not found"));
        tenant.assertSchoolMatch(c.getSchoolId());
        c.setApprovalStatus(decision.toUpperCase());
        c.setReviewedBy(tenant.current().getId());
        if ("APPROVED".equalsIgnoreCase(decision)) {
            Attendance att = attRepo.findById(c.getAttendanceId()).orElseThrow();
            att.setStatus(c.getRequestedStatus());
            attRepo.save(att);
        }
        return corrRepo.save(c);
    }
}
