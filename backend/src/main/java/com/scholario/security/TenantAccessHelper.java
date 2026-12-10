package com.scholario.security;

import com.scholario.entity.*;
import com.scholario.exception.GlobalExceptionHandler.AppException;
import com.scholario.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class TenantAccessHelper {

    private final AuditLogRepository auditRepo;
    private final StudentRepository studentRepo;
    private final ParentRepository parentRepo;
    private final StudentParentRepository spRepo;
    private final TeacherRepository teacherRepo;
    private final TeacherAssignmentRepository taRepo;
    private final SectionRepository sectionRepo;

    public UserPrincipal current() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal up)) {
            throw AppException.unauthorized("Authentication required");
        }
        return up;
    }

    public Long resolveSchoolId(Long requestedSchoolId) {
        UserPrincipal p = current();
        if (p.isSuperAdmin() && requestedSchoolId != null) {
            return requestedSchoolId;
        }
        return p.getSchoolId();
    }

    public void assertSchoolMatch(Long entitySchoolId) {
        UserPrincipal p = current();
        if (!p.isSuperAdmin() && entitySchoolId != null && !entitySchoolId.equals(p.getSchoolId())) {
            throw AppException.forbidden("Cross-school data access is forbidden");
        }
    }

    public List<Long> getLinkedChildIds(Long parentUserId) {
        Parent parent = parentRepo.findByUserId(parentUserId)
                .orElseThrow(() -> AppException.forbidden("Parent profile not found"));
        return spRepo.findByParentId(parent.getId()).stream().map(StudentParent::getStudentId).toList();
    }

    public Student getOwnStudentOrThrow(Long userId) {
        return studentRepo.findByUserId(userId)
                .orElseThrow(() -> AppException.notFound("Student profile not linked to current user"));
    }

    public void assertStudentAccess(Student student) {
        UserPrincipal p = current();
        assertSchoolMatch(student.getSchoolId());
        String role = p.getRoleCode();
        if (Set.of("SUPER_ADMIN", "SCHOOL_ADMIN", "PRINCIPAL", "RECEPTIONIST", "ACCOUNTANT", "LIBRARIAN", "TRANSPORT_MANAGER", "HOSTEL_WARDEN").contains(role)) {
            return;
        }
        if ("STUDENT".equals(role)) {
            if (!p.getId().equals(student.getUserId())) {
                throw AppException.forbidden("Students may only access their own records");
            }
            return;
        }
        if ("PARENT".equals(role)) {
            List<Long> childIds = getLinkedChildIds(p.getId());
            if (!childIds.contains(student.getId())) {
                throw AppException.forbidden("Parents may only access linked children");
            }
            return;
        }
        if ("TEACHER".equals(role)) {
            Teacher teacher = teacherRepo.findByUserId(p.getId())
                    .orElseThrow(() -> AppException.forbidden("Teacher profile not found"));
            boolean assigned = taRepo.existsByTeacherIdAndSectionId(teacher.getId(), student.getCurrentSectionId());
            boolean isClassTeacher = sectionRepo.findByClassTeacherId(teacher.getId()).stream()
                    .anyMatch(s -> s.getId().equals(student.getCurrentSectionId()));
            if (!assigned && !isClassTeacher) {
                throw AppException.forbidden("Teachers may only access students in assigned classes/sections");
            }
            return;
        }
        throw AppException.forbidden("Role is not authorized to view student record");
    }

    public boolean canViewMedicalNotes(UserPrincipal p) {
        return Set.of("SUPER_ADMIN", "SCHOOL_ADMIN", "PRINCIPAL", "TEACHER", "PARENT", "STUDENT", "HOSTEL_WARDEN").contains(p.getRoleCode());
    }

    public void audit(Long schoolId, String action, String entityName, Long entityId, String details) {
        UserPrincipal p = null;
        try { p = current(); } catch (Exception ignored) {}
        auditRepo.save(AuditLog.builder()
                .schoolId(schoolId != null ? schoolId : (p != null ? p.getSchoolId() : null))
                .actorUserId(p != null ? p.getId() : null)
                .actorEmail(p != null ? p.getEmail() : "SYSTEM")
                .action(action)
                .entityName(entityName)
                .entityId(entityId)
                .details(details)
                .build());
    }
}
