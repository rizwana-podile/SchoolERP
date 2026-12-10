package com.scholario.repository;

import com.scholario.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findBySchoolIdAndSectionIdAndAttendanceDate(Long schoolId, Long sectionId, LocalDate date);
    List<Attendance> findByStudentIdOrderByAttendanceDateDesc(Long studentId);
    Optional<Attendance> findByStudentIdAndAttendanceDate(Long studentId, LocalDate date);
    List<Attendance> findBySchoolIdAndAttendanceDate(Long schoolId, LocalDate date);
    long countByStudentIdAndStatusIn(Long studentId, List<String> statuses);
    long countByStudentId(Long studentId);
}
