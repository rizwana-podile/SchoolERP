package com.scholario.service.impl;

import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;
import com.scholario.exception.GlobalExceptionHandler.AppException;
import com.scholario.repository.*;
import com.scholario.security.TenantAccessHelper;
import com.scholario.service.AdmissionService;
import com.scholario.service.StudentService;
import com.scholario.validation.FileUploadValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AdmissionServiceImpl implements AdmissionService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final AdmissionRepository admissionRepo;
    private final AdmissionDocumentRepository admDocRepo;
    private final AcademicYearRepository ayRepo;
    private final SchoolRepository schoolRepo;
    private final VisitorRepository visitorRepo;
    private final StudentService studentService;
    private final FileUploadValidator fileValidator;
    private final TenantAccessHelper tenant;

    @Override
    public List<Admission> listAdmissions(Long schoolId) {
        return admissionRepo.findBySchoolIdOrderByCreatedAtDesc(tenant.resolveSchoolId(schoolId));
    }

    @Override
    @Transactional
    public Admission createAdmission(AdmissionRequest req, boolean publicSubmit) {
        Long sid = publicSubmit
                ? (req.schoolId() != null ? req.schoolId()
                    : schoolRepo.findByDeletedFalseOrderByIdAsc().stream().findFirst().map(School::getId).orElse(1L))
                : tenant.resolveSchoolId(req.schoolId());
        if (admissionRepo.existsBySchoolIdAndApplicantNameIgnoreCaseAndParentEmailIgnoreCase(
                sid, req.applicantName().trim(), req.parentEmail().trim())) {
            throw AppException.conflict("An admission application already exists for this applicant and parent email");
        }
        Long ayId = req.academicYearId() != null ? req.academicYearId()
                : ayRepo.findBySchoolIdAndCurrentTrue(sid).map(AcademicYear::getId).orElse(null);
        String appNo = "ADM-" + Calendar.getInstance().get(Calendar.YEAR) + "-"
                + String.format("%05d", (int) (admissionRepo.count() + 1001));
        Admission adm = admissionRepo.save(Admission.builder()
                .schoolId(sid)
                .academicYearId(ayId)
                .applicationNumber(appNo)
                .applicantName(req.applicantName().trim())
                .dateOfBirth(req.dateOfBirth())
                .gender(req.gender().trim().toUpperCase())
                .targetClassId(req.targetClassId())
                .parentName(req.parentName().trim())
                .parentPhone(req.parentPhone().trim())
                .parentEmail(req.parentEmail().trim().toLowerCase())
                .address(req.address())
                .previousSchool(req.previousSchool())
                .previousGrade(req.previousGrade())
                .remarks(req.remarks())
                .status(publicSubmit ? "SUBMITTED" : "ENQUIRY")
                .build());
        if (!publicSubmit) {
            tenant.audit(sid, "CREATE", "Admission", adm.getId(), "Created admission " + appNo);
        }
        return adm;
    }

    @Override
    @Transactional
    public AdmissionDocument uploadAdmissionDocument(Long admissionId, String docType, MultipartFile file) {
        Admission adm = admissionRepo.findById(admissionId).orElseThrow(() -> AppException.notFound("Admission not found"));
        tenant.assertSchoolMatch(adm.getSchoolId());
        String path = fileValidator.storeValidatedFile(file, "admissions/" + admissionId);
        return admDocRepo.save(AdmissionDocument.builder()
                .admissionId(admissionId)
                .documentType(docType)
                .fileName(file.getOriginalFilename())
                .filePath(path)
                .verified(false)
                .build());
    }

    @Override
    public List<AdmissionDocument> listAdmissionDocuments(Long admissionId) {
        Admission adm = admissionRepo.findById(admissionId).orElseThrow(() -> AppException.notFound("Admission not found"));
        tenant.assertSchoolMatch(adm.getSchoolId());
        return admDocRepo.findByAdmissionId(admissionId);
    }

    @Override
    @Transactional
    public Admission verifyOrScheduleInterview(Long admissionId, String status, String interviewDate, String interviewNotes, Boolean feePaid) {
        Admission adm = admissionRepo.findById(admissionId).orElseThrow(() -> AppException.notFound("Admission not found"));
        tenant.assertSchoolMatch(adm.getSchoolId());
        if (status != null && !status.isBlank()) adm.setStatus(status.toUpperCase());
        if (interviewDate != null && !interviewDate.isBlank()) {
            adm.setInterviewDate(Instant.parse(interviewDate));
            if (status == null) adm.setStatus("INTERVIEW_SCHEDULED");
        }
        if (interviewNotes != null) adm.setInterviewNotes(interviewNotes);
        if (feePaid != null) adm.setAdmissionFeePaid(feePaid);
        admDocRepo.findByAdmissionId(admissionId).forEach(d -> {
            if (!d.isVerified()) {
                d.setVerified(true);
                d.setVerifiedBy(tenant.current().getId());
                admDocRepo.save(d);
            }
        });
        Admission saved = admissionRepo.save(adm);
        tenant.audit(adm.getSchoolId(), "UPDATE", "Admission", adm.getId(), "Admission status -> " + saved.getStatus());
        return saved;
    }

    @Override
    @Transactional
    public Map<String, Object> approveAndEnroll(Long admissionId, AdmissionApproveRequest req) {
        Admission adm = admissionRepo.findById(admissionId).orElseThrow(() -> AppException.notFound("Admission not found"));
        tenant.assertSchoolMatch(adm.getSchoolId());
        if ("ENROLLED".equalsIgnoreCase(adm.getStatus())) {
            throw AppException.conflict("Admission is already enrolled");
        }
        AcademicYear ay = adm.getAcademicYearId() != null
                ? ayRepo.findById(adm.getAcademicYearId()).orElseThrow()
                : ayRepo.findBySchoolIdAndCurrentTrue(adm.getSchoolId())
                    .orElseThrow(() -> AppException.badRequest("No active academic year"));

        byte[] raw = new byte[9];
        SECURE_RANDOM.nextBytes(raw);
        String tempCred = Base64.getUrlEncoder().withoutPadding().encodeToString(raw);

        StudentRequest stuReq = new StudentRequest(
                adm.getSchoolId(), adm.getApplicantName(), adm.getDateOfBirth(), adm.getGender(),
                null, adm.getParentPhone(), null, adm.getAddress(), adm.getParentPhone(),
                adm.getPreviousSchool(), req.classRoomId(), req.sectionId(), req.rollNumber(),
                "GENERAL", null, adm.getParentName(), adm.getParentEmail(), adm.getParentPhone());
        Student student = studentService.createStudentFromEnrollment(stuReq, ay.getId(), adm.getId(), req.createAccounts(), tempCred);

        adm.setStatus("ENROLLED");
        adm.setAdmissionFeePaid(true);
        admissionRepo.save(adm);
        tenant.audit(adm.getSchoolId(), "APPROVE_ENROLL", "Admission", adm.getId(), "Enrolled student " + student.getAdmissionNumber());
        return Map.of("admission", adm, "student", student, "temporaryPasscodeIssued", req.createAccounts());
    }

    @Override
    @Transactional
    public Admission rejectAdmission(Long admissionId, String remarks) {
        Admission adm = admissionRepo.findById(admissionId).orElseThrow(() -> AppException.notFound("Admission not found"));
        tenant.assertSchoolMatch(adm.getSchoolId());
        adm.setStatus("REJECTED");
        adm.setRemarks(remarks);
        return admissionRepo.save(adm);
    }

    @Override
    public List<Visitor> listVisitors() {
        return visitorRepo.findBySchoolIdOrderByCheckInAtDesc(tenant.current().getSchoolId());
    }

    @Override
    @Transactional
    public Visitor checkInVisitor(Visitor v) {
        v.setSchoolId(tenant.current().getSchoolId());
        v.setStatus("CHECKED_IN");
        return visitorRepo.save(v);
    }

    @Override
    @Transactional
    public Visitor checkOutVisitor(Long id) {
        Visitor v = visitorRepo.findById(id).orElseThrow(() -> AppException.notFound("Visitor not found"));
        tenant.assertSchoolMatch(v.getSchoolId());
        v.setCheckOutAt(Instant.now());
        v.setStatus("CHECKED_OUT");
        return visitorRepo.save(v);
    }
}
