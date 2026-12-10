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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExaminationServiceTest {

    @Mock private GradeRepository gradeRepo;
    @Mock private ExaminationRepository examRepo;
    @Mock private ExamScheduleRepository schedRepo;
    @Mock private ExamSubjectRepository examSubjRepo;
    @Mock private MarksRepository marksRepo;
    @Mock private ReportCardRepository rcRepo;
    @Mock private StudentRepository studentRepo;
    @Mock private AcademicYearRepository ayRepo;
    @Mock private SubjectRepository subjectRepo;
    @Mock private ClassRoomRepository classRepo;
    @Mock private SectionRepository sectionRepo;
    @Mock private SchoolRepository schoolRepo;
    @Mock private NotificationRepository notifRepo;
    @Mock private TenantAccessHelper tenant;

    @InjectMocks
    private ExaminationServiceImpl examService;

    @Test
    void blocksMarksModificationAfterExamPublication() {
        when(examRepo.findById(1L)).thenReturn(Optional.of(Examination.builder().id(1L).schoolId(1L).published(true).status("PUBLISHED").build()));
        UserPrincipal up = mock(UserPrincipal.class);
        when(up.getRoleCode()).thenReturn("TEACHER");
        when(tenant.current()).thenReturn(up);

        BulkMarksRequest req = new BulkMarksRequest(1L, List.of(new MarksEntryItem(1L, 1L, 88.0, "Good")));
        assertThrows(AppException.class, () -> examService.saveBulkMarks(req));
    }
}
