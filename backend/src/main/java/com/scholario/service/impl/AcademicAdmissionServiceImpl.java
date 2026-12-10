package com.scholario.service.impl;

import com.scholario.dto.PagedResponse;
import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;
import com.scholario.exception.GlobalExceptionHandler.AppException;
import com.scholario.repository.*;
import com.scholario.security.TenantAccessHelper;
import com.scholario.security.UserPrincipal;
import com.scholario.service.AcademicAdmissionService;
import com.scholario.util.PdfReportUtil;
import com.scholario.validation.FileUploadValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AcademicAdmissionServiceImpl implements AcademicAdmissionService {

    private final AdmissionRepository admissionRepo;
    private final AdmissionDocumentRepository admDocRepo;
    private final StudentRepository studentRepo;
    private final ParentRepository parentRepo;
    private final StudentParentRepository spRepo;
    private final StudentEnrollmentRepository enrollRepo;
    private final StudentDocumentRepository stuDocRepo;
    private final VisitorRepository visitorRepo;
    private final AcademicYearRepository ayRepo;
    private final DepartmentRepository deptRepo;
    private final ClassRoomRepository classRepo;
    private final SectionRepository sectionRepo;
    private final SubjectRepository subjectRepo;
    private final ClassSubjectRepository classSubjRepo;
    private final TeacherRepository teacherRepo;
    private final TeacherAssignmentRepository taRepo;
    private final TimetableRepository ttRepo;
    private final TimetablePeriodRepository periodRepo;
    private final SchoolRepository schoolRepo;
    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final PasswordEncoder encoder;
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
                ? (req.schoolId() != null ? req.schoolId() : schoolRepo.findByDeletedFalseOrderByIdAsc().stream().findFirst().map(School::getId).orElse(1L))
                : tenant.resolveSchoolId(req.schoolId());
        if (admissionRepo.existsBySchoolIdAndApplicantNameIgnoreCaseAndParentEmailIgnoreCase(sid, req.applicantName().trim(), req.parentEmail().trim())) {
            throw AppException.conflict("An admission application already exists for this applicant and parent email");
        }
        Long ayId = req.academicYearId() != null ? req.academicYearId()
                : ayRepo.findBySchoolIdAndCurrentTrue(sid).map(AcademicYear::getId).orElse(null);
        String appNo = "ADM-" + Calendar.getInstance().get(Calendar.YEAR) + "-" + String.format("%05d", (int) (admissionRepo.count() + 1001));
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
                : ayRepo.findBySchoolIdAndCurrentTrue(adm.getSchoolId()).orElseThrow(() -> AppException.badRequest("No active academic year"));

        StudentRequest stuReq = new StudentRequest(
                adm.getSchoolId(), adm.getApplicantName(), adm.getDateOfBirth(), adm.getGender(),
                null, adm.getParentPhone(), null, adm.getAddress(), adm.getParentPhone(),
                adm.getPreviousSchool(), req.classRoomId(), req.sectionId(), req.rollNumber(),
                "GENERAL", null, adm.getParentName(), adm.getParentEmail(), adm.getParentPhone());
        Student student = createStudentInternal(stuReq, ay.getId(), adm.getId(), req.createAccounts());

        adm.setStatus("ENROLLED");
        adm.setAdmissionFeePaid(true);
        admissionRepo.save(adm);
        tenant.audit(adm.getSchoolId(), "APPROVE_ENROLL", "Admission", adm.getId(), "Enrolled student " + student.getAdmissionNumber());
        return Map.of("admission", adm, "student", student);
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
        Page<Student> res = studentRepo.searchStudents(sid, classId, sectionId, (q != null && !q.isBlank()) ? q.trim() : null,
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
        return createStudentInternal(req, ay.getId(), null, true);
    }

    private static final java.security.SecureRandom SECURE_RANDOM = new java.security.SecureRandom();
    private static String generateTempCredential() {
        byte[] bytes = new byte[9];
        SECURE_RANDOM.nextBytes(bytes);
        return java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private Student createStudentInternal(StudentRequest req, Long ayId, Long admissionId, boolean createAccounts) {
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
                    .phone(req.phone()).passwordHash(encoder.encode(generateTempCredential())).status("ACTIVE").roles(Set.of(stuRole)).build());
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
                            .email(pEmail).phone(req.parentPhone()).passwordHash(encoder.encode(generateTempCredential()))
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

    @Override
    public List<AcademicYear> listAcademicYears(Long schoolId) {
        return ayRepo.findBySchoolIdOrderByStartDateDesc(tenant.resolveSchoolId(schoolId));
    }

    @Override
    @Transactional
    public AcademicYear createAcademicYear(AcademicYear ay) {
        Long sid = tenant.resolveSchoolId(ay.getSchoolId());
        ay.setSchoolId(sid);
        if (ay.isCurrent()) {
            ayRepo.findBySchoolIdOrderByStartDateDesc(sid).forEach(existing -> {
                if (existing.isCurrent()) { existing.setCurrent(false); ayRepo.save(existing); }
            });
        }
        return ayRepo.save(ay);
    }

    @Override
    @Transactional
    public AcademicYear activateAcademicYear(Long id) {
        AcademicYear ay = ayRepo.findById(id).orElseThrow(() -> AppException.notFound("Academic year not found"));
        tenant.assertSchoolMatch(ay.getSchoolId());
        ayRepo.findBySchoolIdOrderByStartDateDesc(ay.getSchoolId()).forEach(other -> {
            other.setCurrent(other.getId().equals(id));
            ayRepo.save(other);
        });
        return ayRepo.findById(id).orElseThrow();
    }

    @Override public List<Department> listDepartments() { return deptRepo.findBySchoolIdOrderByNameAsc(tenant.current().getSchoolId()); }
    @Override @Transactional public Department createDepartment(Department d) { d.setSchoolId(tenant.current().getSchoolId()); return deptRepo.save(d); }

    @Override public List<ClassRoom> listClasses(Long schoolId) { return classRepo.findBySchoolIdOrderByNumericLevelAsc(tenant.resolveSchoolId(schoolId)); }
    @Override @Transactional public ClassRoom createClass(ClassRoom c) {
        Long sid = tenant.resolveSchoolId(c.getSchoolId());
        c.setSchoolId(sid);
        if (c.getAcademicYearId() == null) {
            c.setAcademicYearId(ayRepo.findBySchoolIdAndCurrentTrue(sid).orElseThrow().getId());
        }
        return classRepo.save(c);
    }

    @Override public List<Section> listSections(Long classRoomId) {
        return classRoomId != null ? sectionRepo.findByClassRoomIdOrderByNameAsc(classRoomId)
                : sectionRepo.findBySchoolIdOrderByClassRoomIdAscNameAsc(tenant.current().getSchoolId());
    }
    @Override @Transactional public Section createSection(Section s) {
        s.setSchoolId(tenant.current().getSchoolId());
        return sectionRepo.save(s);
    }

    @Override public List<Subject> listSubjects() { return subjectRepo.findBySchoolIdOrderByNameAsc(tenant.current().getSchoolId()); }
    @Override @Transactional public Subject createSubject(Subject s) {
        Long sid = tenant.current().getSchoolId();
        if (subjectRepo.existsBySchoolIdAndCode(sid, s.getCode().trim())) {
            throw AppException.conflict("Subject code already exists");
        }
        s.setSchoolId(sid);
        return subjectRepo.save(s);
    }

    @Override public List<ClassSubject> listClassSubjects(Long classRoomId) {
        return classRoomId != null ? classSubjRepo.findByClassRoomId(classRoomId)
                : classSubjRepo.findBySchoolId(tenant.current().getSchoolId());
    }
    @Override @Transactional public ClassSubject assignSubjectToClass(ClassSubject cs) {
        Long sid = tenant.current().getSchoolId();
        if (cs.getAcademicYearId() == null) {
            cs.setAcademicYearId(ayRepo.findBySchoolIdAndCurrentTrue(sid).orElseThrow().getId());
        }
        if (classSubjRepo.existsByAcademicYearIdAndClassRoomIdAndSubjectId(cs.getAcademicYearId(), cs.getClassRoomId(), cs.getSubjectId())) {
            throw AppException.conflict("Subject already assigned to this class in current academic year");
        }
        cs.setSchoolId(sid);
        return classSubjRepo.save(cs);
    }

    @Override public List<Teacher> listTeachers() { return teacherRepo.findBySchoolIdOrderByFullNameAsc(tenant.current().getSchoolId()); }
    @Override @Transactional public Teacher createTeacher(Teacher t) {
        Long sid = tenant.current().getSchoolId();
        t.setSchoolId(sid);
        if (t.getUserId() == null && !userRepo.existsByEmail(t.getEmail().trim().toLowerCase())) {
            Role role = roleRepo.findByCode("TEACHER").orElseThrow();
            User u = userRepo.save(User.builder()
                    .schoolId(sid).fullName(t.getFullName()).email(t.getEmail().trim().toLowerCase())
                    .phone(t.getPhone()).passwordHash(encoder.encode("School@123")).status("ACTIVE").roles(Set.of(role)).build());
            t.setUserId(u.getId());
        }
        return teacherRepo.save(t);
    }

    @Override public List<TeacherAssignment> listTeacherAssignments() { return taRepo.findBySchoolId(tenant.current().getSchoolId()); }
    @Override @Transactional public TeacherAssignment assignTeacher(TeacherAssignment ta) {
        Long sid = tenant.current().getSchoolId();
        if (ta.getAcademicYearId() == null) {
            ta.setAcademicYearId(ayRepo.findBySchoolIdAndCurrentTrue(sid).orElseThrow().getId());
        }
        if (taRepo.existsByAcademicYearIdAndSectionIdAndSubjectId(ta.getAcademicYearId(), ta.getSectionId(), ta.getSubjectId())) {
            throw AppException.conflict("A teacher is already assigned to this section and subject");
        }
        ta.setSchoolId(sid);
        return taRepo.save(ta);
    }

    @Override
    public List<TimetablePeriod> listTimetablePeriods(Long classRoomId, Long sectionId, Long teacherId) {
        Long sid = tenant.current().getSchoolId();
        if (teacherId != null) {
            return periodRepo.findBySchoolIdAndTeacherIdOrderByDayOfWeekAscPeriodNumberAsc(sid, teacherId);
        }
        if (sectionId != null) {
            AcademicYear ay = ayRepo.findBySchoolIdAndCurrentTrue(sid).orElse(null);
            if (ay == null) return List.of();
            return ttRepo.findByAcademicYearIdAndSectionId(ay.getId(), sectionId)
                    .map(tt -> periodRepo.findByTimetableIdOrderByDayOfWeekAscPeriodNumberAsc(tt.getId()))
                    .orElse(List.of());
        }
        return List.of();
    }

    @Override
    @Transactional
    public TimetablePeriod addTimetablePeriod(TimetablePeriodRequest req) {
        Long sid = tenant.current().getSchoolId();
        AcademicYear ay = ayRepo.findBySchoolIdAndCurrentTrue(sid)
                .orElseThrow(() -> AppException.badRequest("No active academic year"));
        Timetable tt = ttRepo.findByAcademicYearIdAndSectionId(ay.getId(), req.sectionId())
                .orElseGet(() -> ttRepo.save(Timetable.builder()
                        .schoolId(sid).academicYearId(ay.getId())
                        .classRoomId(req.classRoomId()).sectionId(req.sectionId())
                        .title("Section Timetable").status("ACTIVE").build()));
        String day = req.dayOfWeek().trim().toUpperCase();
        if (periodRepo.existsByTimetableIdAndDayOfWeekAndPeriodNumber(tt.getId(), day, req.periodNumber())) {
            throw AppException.conflict("Period " + req.periodNumber() + " on " + day + " already exists for this section");
        }
        if (!req.breakPeriod() && req.teacherId() != null &&
                periodRepo.existsBySchoolIdAndTeacherIdAndDayOfWeekAndPeriodNumber(sid, req.teacherId(), day, req.periodNumber())) {
            throw AppException.conflict("Teacher conflict: selected teacher already has a class in period " + req.periodNumber() + " on " + day);
        }
        if (!req.breakPeriod() && req.roomNumber() != null && !req.roomNumber().isBlank() &&
                periodRepo.existsBySchoolIdAndRoomNumberAndDayOfWeekAndPeriodNumber(sid, req.roomNumber().trim(), day, req.periodNumber())) {
            throw AppException.conflict("Classroom conflict: room " + req.roomNumber() + " is occupied during period " + req.periodNumber() + " on " + day);
        }
        return periodRepo.save(TimetablePeriod.builder()
                .schoolId(sid).timetableId(tt.getId()).dayOfWeek(day).periodNumber(req.periodNumber())
                .startTime(req.startTime()).endTime(req.endTime())
                .subjectId(req.subjectId()).teacherId(req.teacherId()).substituteTeacherId(req.substituteTeacherId())
                .roomNumber(req.roomNumber()).breakPeriod(req.breakPeriod()).build());
    }

    @Override
    @Transactional
    public void deleteTimetablePeriod(Long id) {
        TimetablePeriod tp = periodRepo.findById(id).orElseThrow(() -> AppException.notFound("Period not found"));
        tenant.assertSchoolMatch(tp.getSchoolId());
        periodRepo.delete(tp);
    }

    @Override
    public byte[] timetablePdf(Long classRoomId, Long sectionId) {
        Long sid = tenant.current().getSchoolId();
        School school = schoolRepo.findById(sid).orElse(null);
        List<TimetablePeriod> periods = listTimetablePeriods(classRoomId, sectionId, null);
        Map<Long, Subject> subjMap = new HashMap<>();
        subjectRepo.findBySchoolIdOrderByNameAsc(sid).forEach(s -> subjMap.put(s.getId(), s));
        Map<Long, Teacher> tMap = new HashMap<>();
        teacherRepo.findBySchoolIdOrderByFullNameAsc(sid).forEach(t -> tMap.put(t.getId(), t));

        List<String> headers = List.of("Day", "Period", "Time", "Subject", "Teacher", "Room");
        List<List<String>> rows = periods.stream().map(p -> List.of(
                p.getDayOfWeek(),
                String.valueOf(p.getPeriodNumber()),
                p.getStartTime() + " - " + p.getEndTime(),
                p.isBreakPeriod() ? "BREAK" : Optional.ofNullable(subjMap.get(p.getSubjectId())).map(Subject::getName).orElse("-"),
                p.isBreakPeriod() ? "-" : Optional.ofNullable(tMap.get(p.getTeacherId())).map(Teacher::getFullName).orElse("-"),
                p.getRoomNumber() != null ? p.getRoomNumber() : "-"
        )).toList();
        return PdfReportUtil.generateGenericTablePdf(school, "CLASS TIMETABLE", headers, rows);
    }
}
