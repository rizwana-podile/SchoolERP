package com.scholario.repository;

import com.scholario.entity.AttendanceCorrection;
import java.util.List;

public interface AttendanceCorrectionRepository extends SchoolScopedRepository<AttendanceCorrection, Long> {
    List<AttendanceCorrection> findBySchoolIdOrderByCreatedAtDesc(Long schoolId);
    long countBySchoolIdAndApprovalStatus(Long schoolId, String approvalStatus);
}
