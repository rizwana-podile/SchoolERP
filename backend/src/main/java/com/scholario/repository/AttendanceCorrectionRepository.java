package com.scholario.repository;

import com.scholario.entity.AttendanceCorrection;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AttendanceCorrectionRepository extends JpaRepository<AttendanceCorrection, Long> {
    List<AttendanceCorrection> findBySchoolIdOrderByCreatedAtDesc(Long schoolId);
}
