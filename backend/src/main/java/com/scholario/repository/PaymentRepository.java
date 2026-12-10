package com.scholario.repository;

import com.scholario.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findBySchoolIdOrderByPaidAtDesc(Long schoolId);
    List<Payment> findByStudentIdOrderByPaidAtDesc(Long studentId);
    Optional<Payment> findByReceiptNumber(String receiptNumber);
}
