package com.scholario.controller;

import com.scholario.dto.ApiResponse;
import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;
import com.scholario.service.AttendanceExamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AttendanceExamController {

    private final AttendanceExamService service;

    @GetMapping("/attendance")
    public ApiResponse<List<Attendance>> listAttendance(
            @RequestParam(required = false) Long sectionId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Long studentId) {
        return ApiResponse.ok(service.getAttendance(sectionId, date, studentId));
    }

    @PostMapping("/attendance/bulk")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','TEACHER')")
    public ApiResponse<List<Attendance>> markBulk(@Valid @RequestBody BulkAttendanceRequest req) {
        return ApiResponse.ok("Attendance saved", service.markBulkAttendance(req));
    }

    @GetMapping("/attendance/summary/{studentId}")
    public ApiResponse<Map<String, Object>> summary(@PathVariable Long studentId) {
        return ApiResponse.ok(service.studentAttendanceSummary(studentId));
    }

    @GetMapping("/attendance/corrections")
    public ApiResponse<List<AttendanceCorrection>> corrections() {
        return ApiResponse.ok(service.listCorrections());
    }

    @PostMapping("/attendance/corrections")
    @PreAuthorize("hasAnyRole('TEACHER','PARENT','STUDENT','SCHOOL_ADMIN')")
    public ApiResponse<AttendanceCorrection> requestCorrection(@Valid @RequestBody AttendanceCorrectionRequest req) {
        return ApiResponse.ok(service.requestCorrection(req));
    }

    @PatchMapping("/attendance/corrections/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<AttendanceCorrection> reviewCorrection(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ApiResponse.ok(service.reviewCorrection(id, body.getOrDefault("decision", "APPROVED")));
    }

    @GetMapping("/exams/grades")
    public ApiResponse<List<Grade>> grades() { return ApiResponse.ok(service.listGrades()); }

    @PostMapping("/exams/grades")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<Grade> saveGrade(@RequestBody Grade g) { return ApiResponse.ok(service.saveGrade(g)); }

    @GetMapping("/exams")
    public ApiResponse<List<Examination>> exams() { return ApiResponse.ok(service.listExaminations()); }

    @PostMapping("/exams")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<Examination> createExam(@RequestBody Examination e) { return ApiResponse.ok(service.createExamination(e)); }

    @GetMapping("/exams/{id}/schedules")
    public ApiResponse<List<ExamSchedule>> schedules(@PathVariable Long id) { return ApiResponse.ok(service.listSchedules(id)); }

    @PostMapping("/exams/{id}/schedules")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<ExamSchedule> addSchedule(@PathVariable Long id, @RequestBody ExamSchedule s) {
        return ApiResponse.ok(service.addSchedule(id, s));
    }

    @GetMapping("/exams/{id}/subjects")
    public ApiResponse<List<ExamSubject>> examSubjects(@PathVariable Long id) { return ApiResponse.ok(service.listExamSubjects(id)); }

    @PostMapping("/exams/{id}/subjects")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<ExamSubject> addExamSubject(@PathVariable Long id, @RequestBody ExamSubject es) {
        return ApiResponse.ok(service.addExamSubject(id, es));
    }

    @GetMapping("/exams/marks")
    public ApiResponse<List<Marks>> listMarks(@RequestParam Long examId, @RequestParam(required = false) Long studentId) {
        return ApiResponse.ok(service.listMarks(examId, studentId));
    }

    @PostMapping("/exams/marks")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL','TEACHER')")
    public ApiResponse<List<Marks>> saveMarks(@Valid @RequestBody BulkMarksRequest req) {
        return ApiResponse.ok("Marks saved", service.saveBulkMarks(req));
    }

    @PatchMapping("/exams/{id}/verify")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<Examination> verify(@PathVariable Long id) {
        return ApiResponse.ok("Marks verified", service.verifyExamination(id));
    }

    @PatchMapping("/exams/{id}/publish")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public ApiResponse<Examination> publish(@PathVariable Long id) {
        return ApiResponse.ok("Results published", service.publishExamination(id));
    }

    @GetMapping("/exams/report-cards")
    public ApiResponse<List<ReportCard>> reportCards(@RequestParam(required = false) Long examId,
                                                     @RequestParam(required = false) Long studentId) {
        return ApiResponse.ok(service.listReportCards(examId, studentId));
    }

    @GetMapping("/exams/{examId}/report-card/{studentId}/pdf")
    public ResponseEntity<byte[]> reportCardPdf(@PathVariable Long examId, @PathVariable Long studentId) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=report-card-" + examId + "-" + studentId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(service.reportCardPdf(examId, studentId));
    }
}
