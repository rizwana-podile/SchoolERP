package com.scholario.service;

import com.scholario.dto.ScholarioDtos.*;
import com.scholario.entity.Attendance;
import com.scholario.entity.AttendanceCorrection;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface AttendanceService {
    List<Attendance> getAttendance(Long sectionId, LocalDate date, Long studentId);
    List<Attendance> markBulkAttendance(BulkAttendanceRequest req);
    Map<String, Object> studentAttendanceSummary(Long studentId);
    List<AttendanceCorrection> listCorrections();
    AttendanceCorrection requestCorrection(AttendanceCorrectionRequest req);
    AttendanceCorrection reviewCorrection(Long id, String decision);
}
