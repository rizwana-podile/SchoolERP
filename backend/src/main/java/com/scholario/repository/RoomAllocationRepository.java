package com.scholario.repository;

import com.scholario.entity.RoomAllocation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RoomAllocationRepository extends JpaRepository<RoomAllocation, Long> {
    List<RoomAllocation> findBySchoolIdOrderByAllocatedAtDesc(Long schoolId);
    Optional<RoomAllocation> findByStudentIdAndStatus(Long studentId, String status);
    boolean existsByStudentIdAndStatus(Long studentId, String status);
}
