package com.scholario.service.impl;

import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.Timetable;
import com.scholario.entity.TimetablePeriod;
import com.scholario.entity.AcademicYear;
import com.scholario.exception.GlobalExceptionHandler.AppException;
import com.scholario.repository.*;
import com.scholario.security.TenantAccessHelper;
import com.scholario.security.UserPrincipal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AcademicTimetableServiceTest {

    @Mock private AcademicYearRepository ayRepo;
    @Mock private DepartmentRepository deptRepo;
    @Mock private ClassRoomRepository classRepo;
    @Mock private SectionRepository sectionRepo;
    @Mock private SubjectRepository subjectRepo;
    @Mock private ClassSubjectRepository classSubjRepo;
    @Mock private TeacherRepository teacherRepo;
    @Mock private TeacherAssignmentRepository taRepo;
    @Mock private TimetableRepository ttRepo;
    @Mock private TimetablePeriodRepository periodRepo;
    @Mock private SchoolRepository schoolRepo;
    @Mock private UserRepository userRepo;
    @Mock private RoleRepository roleRepo;
    @Mock private PasswordEncoder encoder;
    @Mock private TenantAccessHelper tenant;

    @InjectMocks
    private AcademicTimetableServiceImpl service;

    private UserPrincipal mockPrincipal() {
        UserPrincipal up = mock(UserPrincipal.class);
        when(up.getSchoolId()).thenReturn(1L);
        return up;
    }

    @Test
    void rejectsTeacherConflictAndRoomConflictForNonBreakPeriods() {
        UserPrincipal up = mockPrincipal();
        when(tenant.current()).thenReturn(up);
        when(ayRepo.findBySchoolIdAndCurrentTrue(1L)).thenReturn(Optional.of(AcademicYear.builder().id(1L).schoolId(1L).current(true).build()));
        when(ttRepo.findByAcademicYearIdAndSectionId(1L, 2L)).thenReturn(Optional.of(Timetable.builder().id(5L).schoolId(1L).build()));
        when(periodRepo.existsByTimetableIdAndDayOfWeekAndPeriodNumber(5L, "MONDAY", 1)).thenReturn(false);
        when(periodRepo.existsBySchoolIdAndTeacherIdAndDayOfWeekAndPeriodNumber(1L, 10L, "MONDAY", 1)).thenReturn(true);

        TimetablePeriodRequest teacherConflict = new TimetablePeriodRequest(
                2L, 2L, "MONDAY", 1, "09:00", "09:45", 1L, 10L, null, "R-101", false);
        assertThrows(AppException.class, () -> service.addTimetablePeriod(teacherConflict));

        when(periodRepo.existsBySchoolIdAndTeacherIdAndDayOfWeekAndPeriodNumber(1L, 10L, "MONDAY", 1)).thenReturn(false);
        when(periodRepo.existsBySchoolIdAndRoomNumberAndDayOfWeekAndPeriodNumber(1L, "R-101", "MONDAY", 1)).thenReturn(true);
        assertThrows(AppException.class, () -> service.addTimetablePeriod(teacherConflict));
    }

    @Test
    void savesBreakPeriodWithoutTeacherOrRoomConflictChecks() {
        UserPrincipal up = mockPrincipal();
        when(tenant.current()).thenReturn(up);
        when(ayRepo.findBySchoolIdAndCurrentTrue(1L)).thenReturn(Optional.of(AcademicYear.builder().id(1L).schoolId(1L).current(true).build()));
        when(ttRepo.findByAcademicYearIdAndSectionId(1L, 2L)).thenReturn(Optional.of(Timetable.builder().id(5L).schoolId(1L).build()));
        when(periodRepo.existsByTimetableIdAndDayOfWeekAndPeriodNumber(5L, "TUESDAY", 4)).thenReturn(false);
        when(periodRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        TimetablePeriodRequest brk = new TimetablePeriodRequest(
                2L, 2L, "TUESDAY", 4, "11:15", "11:45", null, null, null, "", true);
        TimetablePeriod saved = service.addTimetablePeriod(brk);
        assertTrue(saved.isBreakPeriod());
        assertEquals("TUESDAY", saved.getDayOfWeek());
        verify(periodRepo, never()).existsBySchoolIdAndTeacherIdAndDayOfWeekAndPeriodNumber(any(), any(), any(), anyInt());
    }
}
