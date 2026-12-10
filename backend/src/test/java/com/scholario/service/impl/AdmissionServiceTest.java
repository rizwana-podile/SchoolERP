package com.scholario.service.impl;

import com.scholario.dto.ScholarioDtos.AdmissionApproveRequest;
import com.scholario.dto.ScholarioDtos.AdmissionRequest;
import com.scholario.entity.AcademicYear;
import com.scholario.entity.Admission;
import com.scholario.exception.GlobalExceptionHandler.AppException;
import com.scholario.repository.*;
import com.scholario.security.TenantAccessHelper;
import com.scholario.service.StudentService;
import com.scholario.validation.FileUploadValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdmissionServiceTest {

    @Mock private AdmissionRepository admissionRepo;
    @Mock private AdmissionDocumentRepository admDocRepo;
    @Mock private AcademicYearRepository ayRepo;
    @Mock private SchoolRepository schoolRepo;
    @Mock private VisitorRepository visitorRepo;
    @Mock private StudentService studentService;
    @Mock private FileUploadValidator fileValidator;
    @Mock private TenantAccessHelper tenant;

    @InjectMocks
    private AdmissionServiceImpl service;

    @Test
    void rejectsDuplicateAdmissionApplicationByApplicantAndParentEmail() {
        when(tenant.resolveSchoolId(null)).thenReturn(1L);
        when(admissionRepo.existsBySchoolIdAndApplicantNameIgnoreCaseAndParentEmailIgnoreCase(
                1L, "Riya Verma", "alok@demo.test")).thenReturn(true);

        AdmissionRequest req = new AdmissionRequest(
                null, null, "Riya Verma", LocalDate.of(2012, 3, 15), "FEMALE",
                1L, "Alok Verma", "9811100099", "alok@demo.test", "BLR", "MPS", "Grade 8", null);
        assertThrows(AppException.class, () -> service.createAdmission(req, false));
    }

    @Test
    void createsSubmittedApplicationForPublicEnquiryAndBlocksDoubleEnrollment() {
        when(ayRepo.findBySchoolIdAndCurrentTrue(1L)).thenReturn(Optional.of(AcademicYear.builder().id(1L).build()));
        when(admissionRepo.existsBySchoolIdAndApplicantNameIgnoreCaseAndParentEmailIgnoreCase(any(), any(), any())).thenReturn(false);
        when(admissionRepo.count()).thenReturn(5L);
        when(admissionRepo.save(any())).thenAnswer(i -> i.getArgument(0));

        AdmissionRequest req = new AdmissionRequest(
                1L, null, "Kabir Nair", LocalDate.of(2013, 1, 10), "MALE",
                1L, "Meera Nair", "9811100088", "meera@demo.test", "BLR", "NPS", "Grade 7", null);
        Admission created = service.createAdmission(req, true);
        assertEquals("SUBMITTED", created.getStatus());

        Admission enrolled = Admission.builder().id(9L).schoolId(1L).status("ENROLLED").build();
        when(admissionRepo.findById(9L)).thenReturn(Optional.of(enrolled));
        assertThrows(AppException.class,
                () -> service.approveAndEnroll(9L, new AdmissionApproveRequest(1L, 1L, 12, true)));
    }
}
