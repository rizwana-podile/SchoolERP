package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "drivers")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Driver {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false, length = 40)
    private String phone;

    @Column(name = "license_number", nullable = false, length = 60)
    private String licenseNumber;

    @Builder.Default @Column(name = "attendance_status", length = 30)
    private String attendanceStatus = "PRESENT";

    @Builder.Default @Column(nullable = false, length = 30)
    private String status = "ACTIVE";
}
