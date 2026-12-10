package com.scholario.service.impl;

import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;
import com.scholario.exception.GlobalExceptionHandler.AppException;
import com.scholario.repository.*;
import com.scholario.security.TenantAccessHelper;
import com.scholario.security.UserPrincipal;
import com.scholario.service.AttendanceExamService;
import com.scholario.util.PdfReportUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AttendanceExamServiceImpl implements AttendanceExamService {

    private final AttendanceRepository attRepo;
    private final AttendanceCorrectionRepository corrRepo;
    private final StudentRepository studentRepo;
    private final AcademicYearRepository ayRepo;
    private final TeacherRepository teacherRepo;
    private final TeacherAssignmentRepository taRepo;
    private final SectionRepository sectionRepo;
    private final GradeRepository gradeRepo;
    private final ExaminationRepository examRepo;
    private final ExamScheduleRepository schedRepo;
    private final ExamSubjectRepository examSubjRepo;
    private final MarksRepository marksRepo;
    private final ReportCardRepository rcRepo;
    private final SubjectRepository subjectRepo;
    private final ClassRoomRepository classRepo;
    private final SchoolRepository schoolRepo;
    private final StudentParentRepository spRepo;
    private final ParentRepository parentRepo;
    private final NotificationRepository notifRepo;
    private final TenantAccessHelper tenant;

    @Override
    public List<Attendance> getAttendance(Long sectionId, LocalDate date, Long studentId) {
        UserPrincipal p = tenant.current();
        if ("STUDENT".equals(p.getRoleCode())) {
            Student own = tenant.getOwnStudentOrThrow(p.getId());
            return attRepo.findByStudentIdOrderByAttendanceDateDesc(own.getId());
        }
        if ("PARENT".equals(p.getRoleCode())) {
            List<Long> childIds = tenant.getLinkedChildIds(p.getId());
            if (studentId != null) {
                if (!childIds.contains(studentId)) throw AppException.forbidden("Not linked to this student");
                return attRepo.findByStudentIdOrderByAttendanceDateDesc(studentId);
            }
            return childIds.stream().flatMap(id -> attRepo.findByStudentIdOrderByAttendanceDateDesc(id).stream()).toList();
        }
        if (studentId != null) {
            Student stu = studentRepo.findById(studentId).orElseThrow(() -> AppException.notFound("Student not found"));
            tenant.assertStudentAccess(stu);
            return attRepo.findByStudentIdOrderByAttendanceDateDesc(studentId);
        }
        if (sectionId != null && date != null) {
            return attRepo.findBySchoolIdAndSectionIdAndAttendanceDate(p.getSchoolId(), sectionId, date);
        }
        return attRepo.findBySchoolIdAndAttendanceDate(p.getSchoolId(), date != null ? date : LocalDate.now());
    }

    @Override
    @Transactional
    public List<Attendance> markBulkAttendance(BulkAttendanceRequest req) {
        UserPrincipal p = tenant.current();
        Long sid = p.getSchoolId();
        if ("TEACHER".equals(p.getRoleCode())) {
            Teacher teacher = teacherRepo.findByUserId(p.getId())
                    .orElseThrow(() -> AppException.forbidden("Teacher profile not found"));
            boolean assigned = taRepo.existsByTeacherIdAndSectionId(teacher.getId(), req.sectionId())
                    || sectionRepo.findByClassTeacherId(teacher.getId()).stream().anyMatch(s -> s.getId().equals(req.sectionId()));
            if (!assigned) {
                throw AppException.forbidden("Teachers may only mark attendance for assigned sections");
            }
        }
        AcademicYear ay = ayRepo.findBySchoolIdAndCurrentTrue(sid)
                .orElseThrow(() -> AppException.badRequest("No active academic year"));
        List<Attendance> saved = new ArrayList<>();
        for (AttendanceMarkItem item : req.records()) {
            Student stu = studentRepo.findById(item.studentId())
                    .orElseThrow(() -> AppException.notFound("Student not found: " + item.studentId()));
            tenant.assertSchoolMatch(stu.getSchoolId());
            Attendance att = attRepo.findByStudentIdAndAttendanceDate(stu.getId(), req.attendanceDate())
                    .orElseGet(() -> Attendance.builder()
                            .schoolId(sid).academicYearId(ay.getId())
                            .studentId(stu.getId()).classRoomId(req.classRoomId())
                            .sectionId(req.sectionId()).attendanceDate(req.attendanceDate()).build());
            att.setStatus(item.status().toUpperCase());
            att.setRemarks(item.remarks());
            att.setMarkedBy(p.getId());
            saved.add(attRepo.save(att));

            if ("ABSENT".equalsIgnoreCase(att.getStatus())) {
                spRepo.findByStudentId(stu.getId()).forEach(sp -> parentRepo.findById(sp.getParentId()).ifPresent(par -> {
                    if (par.getUserId() != null) {
                        notifRepo.save(Notification.builder()
                                .schoolId(sid).userId(par.getUserId()).targetRole("PARENT")
                                .title("Student Absence Alert")
                                .message(stu.getFullName() + " was marked ABSENT on " + req.attendanceDate())
                                .channel("IN_APP").deliveryStatus("IN_APP_DELIVERED").build());
                    }
                }));
            }
        }
        tenant.audit(sid, "MARK_ATTENDANCE", "Attendance", req.sectionId(),
                "Marked " + saved.size() + " attendance records for " + req.attendanceDate());
        return saved;
    }

    @Override
    public Map<String, Object> studentAttendanceSummary(Long studentId) {
        Student stu = studentRepo.findById(studentId).orElseThrow(() -> AppException.notFound("Student not found"));
        tenant.assertStudentAccess(stu);
        long total = attRepo.countByStudentId(studentId);
        long present = attRepo.countByStudentIdAndStatusIn(studentId, List.of("PRESENT", "LATE", "APPROVED_LEAVE"));
        double pct = total == 0 ? 100.0 : Math.round((present * 10000.0 / total)) / 100.0;
        return Map.of(
                "studentId", studentId,
                "totalDays", total,
                "presentDays", present,
                "percentage", pct,
                "lowAttendanceAlert", total > 0 && pct < 75.0);
    }

    @Override
    public List<AttendanceCorrection> listCorrections() {
        return corrRepo.findBySchoolIdOrderByCreatedAtDesc(tenant.current().getSchoolId());
    }

    @Override
    @Transactional
    public AttendanceCorrection requestCorrection(AttendanceCorrectionRequest req) {
        Attendance att = attRepo.findById(req.attendanceId()).orElseThrow(() -> AppException.notFound("Attendance record not found"));
        tenant.assertSchoolMatch(att.getSchoolId());
        return corrRepo.save(AttendanceCorrection.builder()
                .schoolId(att.getSchoolId())
                .attendanceId(att.getId())
                .requestedBy(tenant.current().getId())
                .requestedStatus(req.requestedStatus().toUpperCase())
                .reason(req.reason())
                .approvalStatus("PENDING")
                .build());
    }

    @Override
    @Transactional
    public AttendanceCorrection reviewCorrection(Long id, String decision) {
        AttendanceCorrection c = corrRepo.findById(id).orElseThrow(() -> AppException.notFound("Correction request not found"));
        tenant.assertSchoolMatch(c.getSchoolId());
        c.setApprovalStatus(decision.toUpperCase());
        c.setReviewedBy(tenant.current().getId());
        if ("APPROVED".equalsIgnoreCase(decision)) {
            Attendance att = attRepo.findById(c.getAttendanceId()).orElseThrow();
            att.setStatus(c.getRequestedStatus());
            attRepo.save(att);
        }
        return corrRepo.save(c);
    }

    @Override
    public List<Grade> listGrades() {
        return gradeRepo.findBySchoolIdOrderByMinPercentageDesc(tenant.current().getSchoolId());
    }

    @Override
    @Transactional
    public Grade saveGrade(Grade g) {
        g.setSchoolId(tenant.current().getSchoolId());
        return gradeRepo.save(g);
    }

    @Override
    public List<Examination> listExaminations() {
        return examRepo.findBySchoolIdOrderByStartDateDesc(tenant.current().getSchoolId());
    }

    @Override
    @Transactional
    public Examination createExamination(Examination e) {
        Long sid = tenant.current().getSchoolId();
        e.setSchoolId(sid);
        if (e.getAcademicYearId() == null) {
            e.setAcademicYearId(ayRepo.findBySchoolIdAndCurrentTrue(sid).orElseThrow().getId());
        }
        Examination saved = examRepo.save(e);
        tenant.audit(sid, "CREATE", "Examination", saved.getId(), "Created exam " + saved.getName());
        return saved;
    }

    @Override
    public List<ExamSchedule> listSchedules(Long examId) {
        Examination e = examRepo.findById(examId).orElseThrow(() -> AppException.notFound("Examination not found"));
        tenant.assertSchoolMatch(e.getSchoolId());
        return schedRepo.findByExaminationIdOrderByExamDateAsc(examId);
    }

    @Override
    @Transactional
    public ExamSchedule addSchedule(Long examId, ExamSchedule s) {
        Examination e = examRepo.findById(examId).orElseThrow(() -> AppException.notFound("Examination not found"));
        tenant.assertSchoolMatch(e.getSchoolId());
        s.setExaminationId(examId);
        return schedRepo.save(s);
    }

    @Override
    public List<ExamSubject> listExamSubjects(Long examId) {
        Examination e = examRepo.findById(examId).orElseThrow(() -> AppException.notFound("Examination not found"));
        tenant.assertSchoolMatch(e.getSchoolId());
        return examSubjRepo.findByExaminationId(examId);
    }

    @Override
    @Transactional
    public ExamSubject addExamSubject(Long examId, ExamSubject es) {
        Examination e = examRepo.findById(examId).orElseThrow(() -> AppException.notFound("Examination not found"));
        tenant.assertSchoolMatch(e.getSchoolId());
        es.setExaminationId(examId);
        return examSubjRepo.save(es);
    }

    @Override
    public List<Marks> listMarks(Long examId, Long studentId) {
        UserPrincipal p = tenant.current();
        Examination e = examRepo.findById(examId).orElseThrow(() -> AppException.notFound("Examination not found"));
        tenant.assertSchoolMatch(e.getSchoolId());
        if ("STUDENT".equals(p.getRoleCode())) {
            if (!e.isPublished()) return List.of();
            Student own = tenant.getOwnStudentOrThrow(p.getId());
            return marksRepo.findByExaminationIdAndStudentId(examId, own.getId());
        }
        if ("PARENT".equals(p.getRoleCode())) {
            if (!e.isPublished()) return List.of();
            List<Long> childIds = tenant.getLinkedChildIds(p.getId());
            if (studentId != null) {
                if (!childIds.contains(studentId)) throw AppException.forbidden("Not linked to student");
                return marksRepo.findByExaminationIdAndStudentId(examId, studentId);
            }
            return childIds.stream().flatMap(id -> marksRepo.findByExaminationIdAndStudentId(examId, id).stream()).toList();
        }
        return studentId != null ? marksRepo.findByExaminationIdAndStudentId(examId, studentId)
                : marksRepo.findByExaminationId(examId);
    }

    @Override
    @Transactional
    public List<Marks> saveBulkMarks(BulkMarksRequest req) {
        UserPrincipal p = tenant.current();
        Examination e = examRepo.findById(req.examinationId()).orElseThrow(() -> AppException.notFound("Examination not found"));
        tenant.assertSchoolMatch(e.getSchoolId());
        if (e.isPublished() && !Set.of("SUPER_ADMIN", "SCHOOL_ADMIN", "PRINCIPAL").contains(p.getRoleCode())) {
            throw AppException.forbidden("Published examination results cannot be modified");
        }
        List<Grade> grades = gradeRepo.findBySchoolIdOrderByMinPercentageDesc(e.getSchoolId());
        List<Marks> saved = new ArrayList<>();
        for (MarksEntryItem item : req.entries()) {
            Student stu = studentRepo.findById(item.studentId()).orElseThrow(() -> AppException.notFound("Student not found"));
            tenant.assertSchoolMatch(stu.getSchoolId());
            Subject subj = subjectRepo.findById(item.subjectId()).orElseThrow(() -> AppException.notFound("Subject not found"));
            ExamSubject es = examSubjRepo.findByExaminationIdAndClassRoomIdAndSubjectId(e.getId(), stu.getCurrentClassId(), subj.getId()).orElse(null);
            int maxMarks = es != null ? es.getMaxMarks() : subj.getMaxMarks();
            int passMarks = es != null ? es.getPassingMarks() : subj.getPassingMarks();
            if (item.obtainedMarks() > maxMarks) {
                throw AppException.badRequest("Obtained marks (" + item.obtainedMarks() + ") exceed max marks (" + maxMarks + ")");
            }
            double pct = maxMarks > 0 ? (item.obtainedMarks() * 100.0 / maxMarks) : 0;
            String letter = resolveGrade(grades, pct);
            Marks m = marksRepo.findByExaminationIdAndStudentIdAndSubjectId(e.getId(), stu.getId(), subj.getId())
                    .orElseGet(() -> Marks.builder()
                            .schoolId(e.getSchoolId()).examinationId(e.getId())
                            .studentId(stu.getId()).subjectId(subj.getId()).build());
            m.setMaxMarks(maxMarks);
            m.setPassingMarks(passMarks);
            m.setObtainedMarks(item.obtainedMarks());
            m.setGradeLetter(letter);
            m.setPassed(item.obtainedMarks() >= passMarks);
            m.setEnteredBy(p.getId());
            m.setRemarks(item.remarks());
            saved.add(marksRepo.save(m));
        }
        return saved;
    }

    @Override
    @Transactional
    public Examination verifyExamination(Long examId) {
        Examination e = examRepo.findById(examId).orElseThrow(() -> AppException.notFound("Examination not found"));
        tenant.assertSchoolMatch(e.getSchoolId());
        UserPrincipal p = tenant.current();
        e.setVerified(true);
        e.setVerifiedBy(p.getId());
        e.setStatus("VERIFIED");
        marksRepo.findByExaminationId(examId).forEach(m -> {
            m.setVerified(true);
            m.setVerifiedBy(p.getId());
            marksRepo.save(m);
        });
        tenant.audit(e.getSchoolId(), "VERIFY", "Examination", examId, "Verified marks for " + e.getName());
        return examRepo.save(e);
    }

    @Override
    @Transactional
    public Examination publishExamination(Long examId) {
        Examination e = examRepo.findById(examId).orElseThrow(() -> AppException.notFound("Examination not found"));
        tenant.assertSchoolMatch(e.getSchoolId());
        if (!e.isVerified()) {
            verifyExamination(examId);
        }
        List<Marks> allMarks = marksRepo.findByExaminationId(examId);
        List<Grade> grades = gradeRepo.findBySchoolIdOrderByMinPercentageDesc(e.getSchoolId());

        Map<Long, List<Marks>> byStudent = new HashMap<>();
        for (Marks m : allMarks) {
            byStudent.computeIfAbsent(m.getStudentId(), k -> new ArrayList<>()).add(m);
        }
        List<ReportCard> cards = new ArrayList<>();
        for (var entry : byStudent.entrySet()) {
            double totalMax = entry.getValue().stream().mapToDouble(Marks::getMaxMarks).sum();
            double totalObt = entry.getValue().stream().mapToDouble(Marks::getObtainedMarks).sum();
            double pct = totalMax > 0 ? Math.round((totalObt * 10000.0 / totalMax)) / 100.0 : 0.0;
            boolean allPassed = entry.getValue().stream().allMatch(Marks::isPassed);
            ReportCard rc = rcRepo.findByExaminationIdAndStudentId(examId, entry.getKey())
                    .orElseGet(() -> ReportCard.builder().schoolId(e.getSchoolId()).examinationId(examId).studentId(entry.getKey()).build());
            rc.setTotalMarks(totalMax);
            rc.setObtainedMarks(totalObt);
            rc.setPercentage(pct);
            rc.setOverallGrade(resolveGrade(grades, pct));
            rc.setResultStatus(allPassed ? "PASS" : "FAIL");
            cards.add(rcRepo.save(rc));
        }
        if (e.isRankEnabled()) {
            cards.sort(Comparator.comparingDouble(ReportCard::getPercentage).reversed());
            for (int i = 0; i < cards.size(); i++) {
                ReportCard rc = cards.get(i);
                rc.setClassRank(i + 1);
                rcRepo.save(rc);
            }
        }
        e.setPublished(true);
        e.setPublishedAt(Instant.now());
        e.setStatus("PUBLISHED");
        notifRepo.save(Notification.builder()
                .schoolId(e.getSchoolId()).targetRole("STUDENT")
                .title("Results Published: " + e.getName())
                .message("Examination results and downloadable PDF report cards are now available.")
                .channel("IN_APP").deliveryStatus("IN_APP_DELIVERED").build());
        tenant.audit(e.getSchoolId(), "PUBLISH", "Examination", examId, "Published " + cards.size() + " report cards");
        return examRepo.save(e);
    }

    @Override
    public List<ReportCard> listReportCards(Long examId, Long studentId) {
        UserPrincipal p = tenant.current();
        if ("STUDENT".equals(p.getRoleCode())) {
            Student own = tenant.getOwnStudentOrThrow(p.getId());
            return rcRepo.findByStudentIdOrderByGeneratedAtDesc(own.getId()).stream()
                    .filter(rc -> examRepo.findById(rc.getExaminationId()).map(Examination::isPublished).orElse(false))
                    .toList();
        }
        if ("PARENT".equals(p.getRoleCode())) {
            List<Long> childIds = tenant.getLinkedChildIds(p.getId());
            return childIds.stream()
                    .flatMap(cid -> rcRepo.findByStudentIdOrderByGeneratedAtDesc(cid).stream())
                    .filter(rc -> examRepo.findById(rc.getExaminationId()).map(Examination::isPublished).orElse(false))
                    .toList();
        }
        if (examId != null) {
            Examination e = examRepo.findById(examId).orElseThrow();
            tenant.assertSchoolMatch(e.getSchoolId());
            return rcRepo.findByExaminationIdOrderByPercentageDesc(examId);
        }
        if (studentId != null) {
            Student s = studentRepo.findById(studentId).orElseThrow();
            tenant.assertStudentAccess(s);
            return rcRepo.findByStudentIdOrderByGeneratedAtDesc(studentId);
        }
        return List.of();
    }

    @Override
    public byte[] reportCardPdf(Long examId, Long studentId) {
        Examination e = examRepo.findById(examId).orElseThrow(() -> AppException.notFound("Examination not found"));
        Student s = studentRepo.findById(studentId).orElseThrow(() -> AppException.notFound("Student not found"));
        tenant.assertStudentAccess(s);
        UserPrincipal p = tenant.current();
        if (("STUDENT".equals(p.getRoleCode()) || "PARENT".equals(p.getRoleCode())) && !e.isPublished()) {
            throw AppException.forbidden("Report card is not published yet");
        }
        ReportCard rc = rcRepo.findByExaminationIdAndStudentId(examId, studentId)
                .orElseThrow(() -> AppException.notFound("Report card has not been generated yet"));
        List<Marks> marks = marksRepo.findByExaminationIdAndStudentId(examId, studentId);
        Map<Long, Subject> subMap = new HashMap<>();
        subjectRepo.findBySchoolIdOrderByNameAsc(s.getSchoolId()).forEach(sub -> subMap.put(sub.getId(), sub));
        School school = schoolRepo.findById(s.getSchoolId()).orElse(null);
        ClassRoom cls = classRepo.findById(s.getCurrentClassId()).orElse(null);
        Section sec = sectionRepo.findById(s.getCurrentSectionId()).orElse(null);
        return PdfReportUtil.generateReportCard(school, e, s, cls, sec, rc, marks, subMap);
    }

    private String resolveGrade(List<Grade> grades, double pct) {
        for (Grade g : grades) {
            if (pct >= g.getMinPercentage() && pct <= g.getMaxPercentage()) {
                return g.getGradeLetter();
            }
        }
        if (pct >= 90) return "A+";
        if (pct >= 80) return "A";
        if (pct >= 70) return "B+";
        if (pct >= 60) return "B";
        if (pct >= 50) return "C";
        if (pct >= 35) return "D";
        return "F";
    }
}
