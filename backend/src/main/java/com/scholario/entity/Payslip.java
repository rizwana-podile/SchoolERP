package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "payslips")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Payslip {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "payroll_id", nullable = false, unique = true)
    private Long payrollId;

    @Column(name = "payslip_number", nullable = false, unique = true, length = 50)
    private String payslipNumber;

    @Column(name = "generated_at", nullable = false)
    private Instant generatedAt;

    @PrePersist void onCreate() { generatedAt = Instant.now(); }
}
