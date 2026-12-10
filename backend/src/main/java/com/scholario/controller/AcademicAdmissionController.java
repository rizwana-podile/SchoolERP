package com.scholario.controller;

import com.scholario.dto.ApiResponse;
import com.scholario.dto.PagedResponse;
import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;
import com.scholario.service.AcademicAdmissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AcademicAdmissionController {

    private final AcademicAdmissionService service;

    @PostMapping("/public/admissions")
    public ApiResponse<Admission> publicAdmission(@Valid @RequestBody AdmissionRequest req) {
        return ApiResponse.ok("Admission application submitted", service.createAdmission(req, true));
    }

    @GetMapping("/admissions")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','RECEPTIONIST')")
    public ApiResponse<List<Admission>> listAdmissions(@RequestParam(required = false) Long schoolId) {
        return ApiResponse.ok(service.listAdmissions(schoolId));
    }

    @PostMapping("/admissions")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','RECEPTIONIST')")
    public ApiResponse<Admission> createAdmission(@Valid @RequestBody AdmissionRequest req) {
        return ApiResponse.ok("Admission created", service.createAdmission(req, false));
    }

    @PostMapping("/admissions/{id}/documents")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','RECEPTIONIST')")
    public ApiResponse<AdmissionDocument> uploadAdmDoc(@PathVariable Long id,
                                                       @RequestParam("documentType") String docType,
                                                       @RequestParam("file") MultipartFile file) {
        return ApiResponse.ok("Document uploaded", service.uploadAdmissionDocument(id, docType, file));
    }

    @GetMapping("/admissions/{id}/documents")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','RECEPTIONIST')")
    public ApiResponse<List<AdmissionDocument>> listAdmDocs(@PathVariable Long id) {
        return ApiResponse.ok(service.listAdmissionDocuments(id));
    }

    @PatchMapping("/admissions/{id}/verify")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','RECEPTIONIST')")
    public ApiResponse<Admission> verifyAdm(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.verifyOrScheduleInterview(id,
                body.get("status") != null ? body.get("status").toString() : null,
                body.get("interviewDate") != null ? body.get("interviewDate").toString() : null,
                body.get("interviewNotes") != null ? body.get("interviewNotes").toString() : null,
                body.get("admissionFeePaid") != null ? Boolean.valueOf(body.get("admissionFeePaid").toString()) : null));
    }

    @PostMapping("/admissions/{id}/approve-enroll")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','RECEPTIONIST')")
    public ApiResponse<Map<String, Object>> approveEnroll(@PathVariable Long id, @Valid @RequestBody AdmissionApproveRequest req) {
        return ApiResponse.ok("Student enrolled successfully", service.approveAndEnroll(id, req));
    }

    @PatchMapping("/admissions/{id}/reject")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','RECEPTIONIST')")
    public ApiResponse<Admission> rejectAdm(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ApiResponse.ok(service.rejectAdmission(id, body.getOrDefault("remarks", "Rejected")));
    }

    @GetMapping("/visitors")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','RECEPTIONIST')")
    public ApiResponse<List<Visitor>> visitors() { return ApiResponse.ok(service.listVisitors()); }

    @PostMapping("/visitors")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','RECEPTIONIST')")
    public ApiResponse<Visitor> checkInVisitor(@RequestBody Visitor v) { return ApiResponse.ok(service.checkInVisitor(v)); }

    @PatchMapping("/visitors/{id}/checkout")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','RECEPTIONIST')")
    public ApiResponse<Visitor> checkOutVisitor(@PathVariable Long id) { return ApiResponse.ok(service.checkOutVisitor(id)); }

    @GetMapping("/students")
    public ApiResponse<PagedResponse<Student>> students(
            @RequestParam(required = false) Long schoolId,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Long sectionId,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(service.searchStudents(schoolId, classId, sectionId, q, page, size));
    }

    @GetMapping("/students/{id}")
    public ApiResponse<Student> getStudent(@PathVariable Long id) { return ApiResponse.ok(service.getStudent(id)); }

    @PostMapping("/students")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','RECEPTIONIST')")
    public ApiResponse<Student> createStudent(@Valid @RequestBody StudentRequest req) {
        return ApiResponse.ok("Student registered", service.createStudent(req));
    }

    @PutMapping("/students/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','RECEPTIONIST')")
    public ApiResponse<Student> updateStudent(@PathVariable Long id, @Valid @RequestBody StudentRequest req) {
        return ApiResponse.ok("Student updated", service.updateStudent(id, req));
    }

    @PatchMapping("/students/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<Void> withdrawStudent(@PathVariable Long id, @RequestBody Map<String, String> body) {
        service.withdrawStudent(id, body.get("status"));
        return ApiResponse.ok("Student status updated", null);
    }

    @GetMapping("/students/{id}/enrollments")
    public ApiResponse<List<StudentEnrollment>> enrollments(@PathVariable Long id) {
        return ApiResponse.ok(service.listEnrollments(id));
    }

    @PostMapping("/students/promote")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<List<StudentEnrollment>> promote(@Valid @RequestBody PromoteStudentsRequest req) {
        return ApiResponse.ok("Students promoted", service.promoteStudents(req));
    }

    @GetMapping("/students/{id}/id-card/pdf")
    public ResponseEntity<byte[]> idCardPdf(@PathVariable Long id) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=student-id-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(service.studentIdCardPdf(id));
    }

    @PostMapping("/students/{id}/documents")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','RECEPTIONIST')")
    public ApiResponse<StudentDocument> uploadStudentDoc(@PathVariable Long id,
                                                         @RequestParam("documentType") String docType,
                                                         @RequestParam("file") MultipartFile file) {
        return ApiResponse.ok(service.uploadStudentDocument(id, docType, file));
    }

    @GetMapping("/students/{id}/documents")
    public ApiResponse<List<StudentDocument>> studentDocs(@PathVariable Long id) {
        return ApiResponse.ok(service.listStudentDocuments(id));
    }

    @GetMapping("/parents")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','RECEPTIONIST','TEACHER')")
    public ApiResponse<List<Parent>> parents() { return ApiResponse.ok(service.listParents()); }

    @GetMapping("/parents/my-children")
    @PreAuthorize("hasRole('PARENT')")
    public ApiResponse<List<Student>> myChildren() { return ApiResponse.ok(service.myChildren()); }

    @PostMapping("/parents/link")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','RECEPTIONIST')")
    public ApiResponse<StudentParent> linkParent(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.linkParent(
                Long.valueOf(body.get("studentId").toString()),
                Long.valueOf(body.get("parentId").toString()),
                body.get("relationship") != null ? body.get("relationship").toString() : "GUARDIAN"));
    }

    @GetMapping("/academics/years")
    public ApiResponse<List<AcademicYear>> years(@RequestParam(required = false) Long schoolId) {
        return ApiResponse.ok(service.listAcademicYears(schoolId));
    }

    @PostMapping("/academics/years")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<AcademicYear> createYear(@RequestBody AcademicYear ay) { return ApiResponse.ok(service.createAcademicYear(ay)); }

    @PatchMapping("/academics/years/{id}/activate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<AcademicYear> activateYear(@PathVariable Long id) { return ApiResponse.ok(service.activateAcademicYear(id)); }

    @GetMapping("/academics/departments")
    public ApiResponse<List<Department>> departments() { return ApiResponse.ok(service.listDepartments()); }

    @PostMapping("/academics/departments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','HR_MANAGER')")
    public ApiResponse<Department> createDept(@RequestBody Department d) { return ApiResponse.ok(service.createDepartment(d)); }

    @GetMapping("/academics/classes")
    public ApiResponse<List<ClassRoom>> classes(@RequestParam(required = false) Long schoolId) {
        return ApiResponse.ok(service.listClasses(schoolId));
    }

    @PostMapping("/academics/classes")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<ClassRoom> createClass(@RequestBody ClassRoom c) { return ApiResponse.ok(service.createClass(c)); }

    @GetMapping("/academics/sections")
    public ApiResponse<List<Section>> sections(@RequestParam(required = false) Long classRoomId) {
        return ApiResponse.ok(service.listSections(classRoomId));
    }

    @PostMapping("/academics/sections")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<Section> createSection(@RequestBody Section s) { return ApiResponse.ok(service.createSection(s)); }

    @GetMapping("/academics/subjects")
    public ApiResponse<List<Subject>> subjects() { return ApiResponse.ok(service.listSubjects()); }

    @PostMapping("/academics/subjects")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<Subject> createSubject(@RequestBody Subject s) { return ApiResponse.ok(service.createSubject(s)); }

    @GetMapping("/academics/class-subjects")
    public ApiResponse<List<ClassSubject>> classSubjects(@RequestParam(required = false) Long classRoomId) {
        return ApiResponse.ok(service.listClassSubjects(classRoomId));
    }

    @PostMapping("/academics/class-subjects")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<ClassSubject> assignSubj(@RequestBody ClassSubject cs) { return ApiResponse.ok(service.assignSubjectToClass(cs)); }

    @GetMapping("/teachers")
    public ApiResponse<List<Teacher>> teachers() { return ApiResponse.ok(service.listTeachers()); }

    @PostMapping("/teachers")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','HR_MANAGER')")
    public ApiResponse<Teacher> createTeacher(@RequestBody Teacher t) { return ApiResponse.ok(service.createTeacher(t)); }

    @GetMapping("/teachers/assignments")
    public ApiResponse<List<TeacherAssignment>> teacherAssignments() { return ApiResponse.ok(service.listTeacherAssignments()); }

    @PostMapping("/teachers/assignments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<TeacherAssignment> assignTeacher(@RequestBody TeacherAssignment ta) { return ApiResponse.ok(service.assignTeacher(ta)); }

    @GetMapping("/timetables/periods")
    public ApiResponse<List<TimetablePeriod>> timetablePeriods(
            @RequestParam(required = false) Long classRoomId,
            @RequestParam(required = false) Long sectionId,
            @RequestParam(required = false) Long teacherId) {
        return ApiResponse.ok(service.listTimetablePeriods(classRoomId, sectionId, teacherId));
    }

    @PostMapping("/timetables/periods")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<TimetablePeriod> addPeriod(@Valid @RequestBody TimetablePeriodRequest req) {
        return ApiResponse.ok("Timetable period scheduled", service.addTimetablePeriod(req));
    }

    @DeleteMapping("/timetables/periods/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<Void> deletePeriod(@PathVariable Long id) {
        service.deleteTimetablePeriod(id);
        return ApiResponse.ok("Deleted", null);
    }

    @GetMapping("/timetables/pdf")
    public ResponseEntity<byte[]> timetablePdf(@RequestParam Long classRoomId, @RequestParam Long sectionId) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=timetable-" + sectionId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(service.timetablePdf(classRoomId, sectionId));
    }
}
