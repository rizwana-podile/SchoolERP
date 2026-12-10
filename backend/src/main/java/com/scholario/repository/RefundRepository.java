package com.scholario.repository;

import com.scholario.entity.Refund;
import java.util.List;

public interface RefundRepository extends SchoolScopedRepository<Refund, Long> {
    List<Refund> findBySchoolIdOrderByCreatedAtDesc(Long schoolId);
    long countBySchoolIdAndStatus(Long schoolId, String status);
}
