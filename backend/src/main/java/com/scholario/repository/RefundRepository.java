package com.scholario.repository;

import com.scholario.entity.Refund;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RefundRepository extends JpaRepository<Refund, Long> {
    List<Refund> findBySchoolIdOrderByCreatedAtDesc(Long schoolId);
}
