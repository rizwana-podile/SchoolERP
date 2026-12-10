package com.scholario.repository;

import com.scholario.entity.FeeInvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FeeInvoiceRepository extends JpaRepository<FeeInvoice, Long> {
    List<FeeInvoice> findBySchoolIdOrderByCreatedAtDesc(Long schoolId);
    List<FeeInvoice> findByStudentIdOrderByDueDateDesc(Long studentId);
    Optional<FeeInvoice> findByInvoiceNumber(String invoiceNumber);
}
