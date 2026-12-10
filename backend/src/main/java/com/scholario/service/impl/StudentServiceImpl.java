package com.scholario.service.impl;

import com.scholario.dto.PagedResponse;
import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;
import com.scholario.exception.GlobalExceptionHandler.AppException;
import com.scholario.repository.*;
import com.scholario.security.TenantAccessHelper;
import com.scholario.security.UserPrincipal;
import com.scholario.service.StudentService;
import com.scholario.util.PdfReportUtil;
import com.scholario.validation.FileUploadValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final StudentRepository studentRepo;
    private final ParentRepository parentRepo;
    private final StudentParentRepository spRepo;
    private final StudentEnrollmentRepository enrollRepo;
    private final StudentDocumentRepository stuDocRepo;
    private final AcademicYearRepository ayRepo;
    private final ClassRoomRepository classRepo;
    private final SectionRepository sectionRepo;
    private final SchoolRepository schoolRepo;
    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final PasswordEncoder encoder;
    private final FileUploadValidator fileValidator;
    private final TenantAccessHelper tenant;

    private static String randomTempCred() {
        byte[] raw = new byte[9];
        SECURE_RANDOM.nextBytes(raw);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
    }

    @Override
    public PagedResponse<Student> searchStudents(Long schoolId, Long classId, Long sectionId, String q, int page, int size) {
        UserPrincipal p = tenant.current();
        Long sid = tenant.resolveSchoolId(schoolId);
        if ("STUDENT".equals(p.getRoleCode())) {
            Student own = tenant.getOwnStudentOrThrow(p.getId());
            return PagedResponse.<Student>builder().content(List.of(own)).page(0).size(1).totalElements(1).totalPages(1).build();
        }
        if ("PARENT".equals(p.getRoleCode())) {
            List<Long> ids = tenant.getLinkedChildIds(p.getId());
            List<Student> kids = studentRepo.findAllById(ids);
            return PagedResponse.<Student>builder().content(kids).page(0).size(kids.size()).totalElements(kids.size()).totalPages(1).build();
        }
        Page<Student> res = studentRepo.searchStudents(
                sid, classId, sectionId, (q != null && !q.isBlank()) ? q.trim() : null,
                PageRequest.of(page, Math.min(size, 100)));
        if (!tenant.canViewMedicalNotes(p)) {
            res.getContent().forEach(s -> s.setMedicalNotes(null));
        }
        return PagedResponse.from(res);
    }

    @Override
    public Student getStudent(Long id) {
        Student s = studentRepo.findById(id).orElseThrow(() -> AppException.notFound("Student not found"));
        tenant.assertStudentAccess(s);
        if (!tenant.canViewMedicalNotes(tenant.current())) {
            s.setMedicalNotes(null);
        }
        return s;
    }

    @Override
    @Transactional
    public Student createStudent(StudentRequest req) {
        Long sid = tenant.resolveSchoolId(req.schoolId());
        AcademicYear ay = ayRepo.findBySchoolIdAndCurrentTrue(sid)
                .orElseThrow(() -> AppException.badRequest("No active academic year found for school"));
        return createStudentFromEnrollment(req, ay.getId(), null, true, randomTempCred());
    }

    @Override
    @Transactional
    public Student createStudentFromEnrollment(StudentRequest req, Long ayId, Long admissionId, boolean createAccounts, String tempCred) {
        Long sid = req.schoolId() != null ? req.schoolId() : tenant.current().getSchoolId();
        long seq = studentRepo.count() + 1001;
        String admNo = "SCH-" + sid + "-" + seq;
        String stuCode = "STU-" + sid + "-" + seq;
        while (studentRepo.existsByAdmissionNumber(admNo)) {
            seq++;
            admNo = "SCH-" + sid + "-" + seq;
            stuCode = "STU-" + sid + "-" + seq;
        }
        Long stuUserId = null;
        if (createAccounts && req.email() != null && !req.email().isBlank() && !userRepo.existsByEmail(req.email().trim().toLowerCase())) {
            Role stuRole = roleRepo.findByCode("STUDENT").orElseThrow();
            User su = userRepo.save(User.builder()
                    .schoolId(sid).fullName(req.fullName().trim()).email(req.email().trim().toLowerCase())
                    .phone(req.phone()).passwordHash(encoder.encode(tempCred)).status("ACTIVE").roles(Set.of(stuRole)).build());
            stuUserId = su.getId();
        }
        Student s = studentRepo.save(Student.builder()
                .schoolId(sid).userId(stuUserId).admissionId(admissionId)
                .admissionNumber(admNo).studentCode(stuCode)
                .fullName(req.fullName().trim()).dateOfBirth(req.dateOfBirth()).gender(req.gender().toUpperCase())
                .bloodGroup(req.bloodGroup()).phone(req.phone()).email(req.email()).address(req.address())
                .emergencyContact(req.emergencyContact()).previousSchool(req.previousSchool())
                .admissionDate(LocalDate.now()).academicYearId(ayId)
                .currentClassId(req.classRoomId()).currentSectionId(req.sectionId())
                .rollNumber(req.rollNumber()).category(req.category()).medicalNotes(req.medicalNotes())
                .status("ACTIVE").build());

        enrollRepo.save(StudentEnrollment.builder()
                .schoolId(sid).studentId(s.getId()).academicYearId(ayId)
                .classRoomId(req.classRoomId()).sectionId(req.sectionId())
                .rollNumber(req.rollNumber()).enrollmentStatus("ENROLLED").build());

        if (req.parentEmail() != null && !req.parentEmail().isBlank()) {
            String pEmail = req.parentEmail().trim().toLowerCase();
            Parent parent = parentRepo.findBySchoolIdAndEmailIgnoreCase(sid, pEmail).orElseGet(() -> {
                Long pUserId = null;
                if (createAccounts && !userRepo.existsByEmail(pEmail)) {
                    Role pRole = roleRepo.findByCode("PARENT").orElseThrow();
                    User pu = userRepo.save(User.builder()
                            .schoolId(sid).fullName(req.parentName() != null ? req.parentName() : "Parent")
                            .email(pEmail).phone(req.parentPhone()).passwordHash(encoder.encode(tempCred))
                            .status("ACTIVE").roles(Set.of(pRole)).build());
                    pUserId = pu.getId();
                }
                return parentRepo.save(Parent.builder()
                        .schoolId(sid).userId(pUserId)
                        .fullName(req.parentName() != null ? req.parentName() : "Guardian")
                        .email(pEmail).phone(req.parentPhone() != null ? req.parentPhone() : "0000000000")
                        .address(req.address()).build());
            });
            if (!spRepo.existsByStudentIdAndParentId(s.getId(), parent.getId())) {
                spRepo.save(StudentParent.builder().studentId(s.getId()).parentId(parent.getId()).relationship("GUARDIAN").primaryContact(true).build());
            }
        }
        tenant.audit(sid, "CREATE", "Student", s.getId(), "Registered student " + s.getAdmissionNumber());
        return s;
    }

    @Override
    @Transactional
    public Student updateStudent(Long id, StudentRequest req) {
        Student s = studentRepo.findById(id).orElseThrow(() -> AppException.notFound("Student not found"));
        tenant.assertSchoolMatch(s.getSchoolId());
        s.setFullName(req.fullName().trim());
        s.setDateOfBirth(req.dateOfBirth());
        s.setGender(req.gender().toUpperCase());
        s.setBloodGroup(req.bloodGroup());
        s.setPhone(req.phone());
        s.setEmail(req.email());
        s.setAddress(req.address());
        s.setEmergencyContact(req.emergencyContact());
        s.setCurrentClassId(req.classRoomId());
        s.setCurrentSectionId(req.sectionId());
        s.setRollNumber(req.rollNumber());
        if (tenant.canViewMedicalNotes(tenant.current())) {
            s.setMedicalNotes(req.medicalNotes());
        }
        return studentRepo.save(s);
    }

    @Override
    @Transactional
    public void withdrawStudent(Long id, String status) {
        Student s = studentRepo.findById(id).orElseThrow(() -> AppException.notFound("Student not found"));
        tenant.assertSchoolMatch(s.getSchoolId());
        s.setStatus(status != null ? status.toUpperCase() : "WITHDRAWN");
        studentRepo.save(s);
        tenant.audit(s.getSchoolId(), "STATUS_CHANGE", "Student", s.getId(), "Student status -> " + s.getStatus());
    }

    @Override
    public List<StudentEnrollment> listEnrollments(Long studentId) {
        Student s = getStudent(studentId);
        return enrollRepo.findByStudentIdOrderByEnrolledAtDesc(s.getId());
    }

    @Override
    @Transactional
    public List<StudentEnrollment> promoteStudents(PromoteStudentsRequest req) {
        Long sid = tenant.current().getSchoolId();
        List<StudentEnrollment> created = new ArrayList<>();
        for (Long stuId : req.studentIds()) {
            Student s = studentRepo.findById(stuId).orElseThrow(() -> AppException.notFound("Student not found: " + stuId));
            tenant.assertSchoolMatch(s.getSchoolId());
            if (enrollRepo.findByStudentIdAndAcademicYearId(stuId, req.targetAcademicYearId()).isPresent()) {
                continue;
            }
            Long prevEnrollId = enrollRepo.findByStudentIdAndAcademicYearId(stuId, s.getAcademicYearId())
                    .map(StudentEnrollment::getId).orElse(null);
            StudentEnrollment en = enrollRepo.save(StudentEnrollment.builder()
                    .schoolId(sid).studentId(stuId).academicYearId(req.targetAcademicYearId())
                    .classRoomId(req.targetClassRoomId()).sectionId(req.targetSectionId())
                    .rollNumber(s.getRollNumber()).enrollmentStatus("PROMOTED")
                    .promotedFromId(prevEnrollId).build());
            s.setAcademicYearId(req.targetAcademicYearId());
            s.setCurrentClassId(req.targetClassRoomId());
            s.setCurrentSectionId(req.targetSectionId());
            studentRepo.save(s);
            created.add(en);
        }
        tenant.audit(sid, "PROMOTE", "StudentEnrollment", null, "Promoted " + created.size() + " students");
        return created;
    }

    @Override
    public byte[] studentIdCardPdf(Long studentId) {
        Student s = getStudent(studentId);
        School school = schoolRepo.findById(s.getSchoolId()).orElse(null);
        ClassRoom cls = classRepo.findById(s.getCurrentClassId()).orElse(null);
        Section sec = sectionRepo.findById(s.getCurrentSectionId()).orElse(null);
        return PdfReportUtil.generateStudentIdCard(school, s, cls, sec);
    }

    @Override
    @Transactional
    public StudentDocument uploadStudentDocument(Long studentId, String docType, MultipartFile file) {
        Student s = studentRepo.findById(studentId).orElseThrow(() -> AppException.notFound("Student not found"));
        tenant.assertSchoolMatch(s.getSchoolId());
        String path = fileValidator.storeValidatedFile(file, "students/" + studentId);
        return stuDocRepo.save(StudentDocument.builder()
                .studentId(studentId).documentType(docType).fileName(file.getOriginalFilename()).filePath(path).build());
    }

    @Override
    public List<StudentDocument> listStudentDocuments(Long studentId) {
        Student s = getStudent(studentId);
        return stuDocRepo.findByStudentId(s.getId());
    }

    @Override
    public List<Parent> listParents() {
        return parentRepo.findBySchoolIdOrderByFullNameAsc(tenant.current().getSchoolId());
    }

    @Override
    public List<Student> myChildren() {
        List<Long> ids = tenant.getLinkedChildIds(tenant.current().getId());
        return studentRepo.findAllById(ids);
    }

    @Override
    @Transactional
    public StudentParent linkParent(Long studentId, Long parentId, String relationship) {
        Student s = studentRepo.findById(studentId).orElseThrow(() -> AppException.notFound("Student not found"));
        tenant.assertSchoolMatch(s.getSchoolId());
        if (spRepo.existsByStudentIdAndParentId(studentId, parentId)) {
            throw AppException.conflict("Parent is already linked to this student");
        }
        return spRepo.save(StudentParent.builder()
                .studentId(studentId).parentId(parentId)
                .relationship(relationship != null ? relationship : "GUARDIAN").primaryContact(true).build());
    }
}
