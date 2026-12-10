package com.scholario.repository;

import com.scholario.entity.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    List<PurchaseOrder> findBySchoolIdOrderByOrderedAtDesc(Long schoolId);
}
