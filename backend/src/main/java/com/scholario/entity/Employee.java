package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "employees")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Employee {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "user_id", unique = true)
    private Long userId;

    @Column(name = "department_id")
    private Long departmentId;

    @Column(name = "employee_code", nullable = false, length = 40)
    private String employeeCode;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false, length = 150)
    private String email;

    private String phone;

    @Column(nullable = false, length = 80)
    private String designation;

    @Builder.Default @Column(name = "staff_type", nullable = false, length = 30)
    private String staffType = "TEACHING";

    @Column(name = "joining_date", nullable = false)
    private LocalDate joiningDate;

    @Builder.Default @Column(name = "performance_rating", length = 40)
    private String performanceRating = "MEETS_EXPECTATIONS";

    @Builder.Default @Column(nullable = false, length = 30)
    private String status = "ACTIVE";

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @PrePersist void onCreate() { createdAt = Instant.now(); }
}
