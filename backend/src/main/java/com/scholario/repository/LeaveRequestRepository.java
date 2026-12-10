package com.scholario.repository;

import com.scholario.entity.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    List<LeaveRequest> findBySchoolIdOrderByCreatedAtDesc(Long schoolId);
    List<LeaveRequest> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);
}
