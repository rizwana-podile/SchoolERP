package com.scholario.repository;

import com.scholario.entity.HostelAttendance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface HostelAttendanceRepository extends JpaRepository<HostelAttendance, Long> {
    List<HostelAttendance> findBySchoolIdAndAttendanceDate(Long schoolId, LocalDate date);
    Optional<HostelAttendance> findByStudentIdAndAttendanceDate(Long studentId, LocalDate date);
}
