package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payments")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Payment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "invoice_id", nullable = false)
    private Long invoiceId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "receipt_number", nullable = false, unique = true, length = 50)
    private String receiptNumber;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "payment_method", nullable = false, length = 40)
    private String paymentMethod;

    @Builder.Default @Column(nullable = false, length = 30)
    private String status = "INITIATED";

    @Column(name = "paid_by_user_id")
    private Long paidByUserId;

    private String remarks;

    @Column(name = "paid_at", nullable = false)
    private Instant paidAt;

    @PrePersist void onCreate() { if (paidAt == null) paidAt = Instant.now(); }
}
