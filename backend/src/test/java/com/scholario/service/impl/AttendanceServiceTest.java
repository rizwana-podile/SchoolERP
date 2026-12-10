package com.scholario.service.impl;

import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;
import com.scholario.exception.GlobalExceptionHandler.AppException;
import com.scholario.repository.*;
import com.scholario.security.TenantAccessHelper;
import com.scholario.security.UserPrincipal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {

    @Mock private AttendanceRepository attRepo;
    @Mock private AttendanceCorrectionRepository corrRepo;
    @Mock private StudentRepository stuRepo;
    @Mock private AcademicYearRepository ayRepo;
    @Mock private TeacherRepository teacherRepo;
    @Mock private TeacherAssignmentRepository taRepo;
    @Mock private SectionRepository sectionRepo;
    @Mock private StudentParentRepository spRepo;
    @Mock private ParentRepository parentRepo;
    @Mock private NotificationRepository notifRepo;
    @Mock private TenantAccessHelper tenant;

    @InjectMocks
    private AttendanceServiceImpl attendanceService;

    @Test
    void computesAttendancePercentageAndTriggersLowAttendanceAlert() {
        when(stuRepo.findById(1L)).thenReturn(Optional.of(Student.builder().id(1L).schoolId(1L).build()));
        when(attRepo.countByStudentId(1L)).thenReturn(20L);
        when(attRepo.countByStudentIdAndStatusIn(eq(1L), any())).thenReturn(12L);

        Map<String, Object> summary = attendanceService.studentAttendanceSummary(1L);
        assertEquals(60.0, (Double) summary.get("percentage"), 0.01);
        assertEquals(true, summary.get("lowAttendanceAlert"));
    }

    @Test
    void preventsUnauthorizedTeacherFromMarkingUnassignedSection() {
        UserPrincipal up = mock(UserPrincipal.class);
        when(up.getId()).thenReturn(4L);
        when(up.getRoleCode()).thenReturn("TEACHER");
        when(tenant.current()).thenReturn(up);
        when(teacherRepo.findByUserId(4L)).thenReturn(Optional.of(Teacher.builder().id(9L).userId(4L).build()));
        when(taRepo.existsByTeacherIdAndSectionId(9L, 3L)).thenReturn(false);
        when(sectionRepo.findByClassTeacherId(9L)).thenReturn(List.of());

        BulkAttendanceRequest req = new BulkAttendanceRequest(2L, 3L, LocalDate.now(),
                List.of(new AttendanceMarkItem(1L, "PRESENT", null)));
        assertThrows(AppException.class, () -> attendanceService.markBulkAttendance(req));
    }
}
