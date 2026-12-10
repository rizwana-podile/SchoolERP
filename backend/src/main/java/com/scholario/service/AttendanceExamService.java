package com.scholario.service;

import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface AttendanceExamService {
    List<Attendance> getAttendance(Long sectionId, LocalDate date, Long studentId);
    List<Attendance> markBulkAttendance(BulkAttendanceRequest req);
    Map<String, Object> studentAttendanceSummary(Long studentId);
    List<AttendanceCorrection> listCorrections();
    AttendanceCorrection requestCorrection(AttendanceCorrectionRequest req);
    AttendanceCorrection reviewCorrection(Long id, String decision);

    List<Grade> listGrades();
    Grade saveGrade(Grade g);

    List<Examination> listExaminations();
    Examination createExamination(Examination e);
    List<ExamSchedule> listSchedules(Long examId);
    ExamSchedule addSchedule(Long examId, ExamSchedule s);
    List<ExamSubject> listExamSubjects(Long examId);
    ExamSubject addExamSubject(Long examId, ExamSubject es);

    List<Marks> listMarks(Long examId, Long studentId);
    List<Marks> saveBulkMarks(BulkMarksRequest req);
    Examination verifyExamination(Long examId);
    Examination publishExamination(Long examId);
    List<ReportCard> listReportCards(Long examId, Long studentId);
    byte[] reportCardPdf(Long examId, Long studentId);
}
