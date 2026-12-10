package com.scholario.security;

import com.scholario.entity.*;
import com.scholario.exception.GlobalExceptionHandler.AppException;
import com.scholario.repository.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TenantAccessHelperTest {

    @Mock private AuditLogRepository auditRepo;
    @Mock private StudentRepository studentRepo;
    @Mock private ParentRepository parentRepo;
    @Mock private StudentParentRepository spRepo;
    @Mock private TeacherRepository teacherRepo;
    @Mock private TeacherAssignmentRepository taRepo;
    @Mock private SectionRepository sectionRepo;

    @InjectMocks
    private TenantAccessHelper helper;

    @AfterEach
    void clearCtx() {
        SecurityContextHolder.clearContext();
    }

    private void authenticateAs(Long userId, Long schoolId, String roleCode) {
        Role r = new Role();
        r.setCode(roleCode);
        User u = new User();
        u.setId(userId);
        u.setSchoolId(schoolId);
        u.setEmail(roleCode.toLowerCase() + "@test.local");
        u.setFullName(roleCode);
        u.setStatus("ACTIVE");
        u.setRoles(Set.of(r));
        UserPrincipal principal = new UserPrincipal(u);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    @Test
    void enforcesSchoolBoundaryForNonSuperAdmin() {
        authenticateAs(2L, 1L, "SCHOOL_ADMIN");
        assertThrows(AppException.class, () -> helper.assertSchoolMatch(2L));
        assertDoesNotThrow(() -> helper.assertSchoolMatch(1L));
    }

    @Test
    void enforcesStudentParentAndTeacherIsolationRules() {
        Student target = Student.builder().id(10L).schoolId(1L).userId(50L).currentSectionId(3L).build();

        authenticateAs(51L, 1L, "STUDENT");
        assertThrows(AppException.class, () -> helper.assertStudentAccess(target));

        authenticateAs(60L, 1L, "PARENT");
        when(parentRepo.findByUserId(60L)).thenReturn(Optional.of(Parent.builder().id(8L).userId(60L).build()));
        when(spRepo.findByParentId(8L)).thenReturn(List.of(StudentParent.builder().parentId(8L).studentId(99L).build()));
        assertThrows(AppException.class, () -> helper.assertStudentAccess(target));

        authenticateAs(70L, 1L, "TEACHER");
        when(teacherRepo.findByUserId(70L)).thenReturn(Optional.of(Teacher.builder().id(4L).userId(70L).build()));
        when(taRepo.existsByTeacherIdAndSectionId(4L, 3L)).thenReturn(false);
        when(sectionRepo.findByClassTeacherId(4L)).thenReturn(List.of());
        assertThrows(AppException.class, () -> helper.assertStudentAccess(target));

        authenticateAs(80L, 1L, "ACCOUNTANT");
        assertFalse(helper.canViewMedicalNotes(helper.current()));
    }
}
