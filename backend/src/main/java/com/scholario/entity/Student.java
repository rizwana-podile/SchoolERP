package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "students")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "user_id", unique = true)
    private Long userId;

    @Column(name = "admission_id")
    private Long admissionId;

    @Column(name = "admission_number", nullable = false, unique = true, length = 50)
    private String admissionNumber;

    @Column(name = "student_code", nullable = false, unique = true, length = 50)
    private String studentCode;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @Column(nullable = false, length = 20)
    private String gender;

    @Column(name = "blood_group", length = 15)
    private String bloodGroup;

    @Column(name = "photo_url")
    private String photoUrl;

    private String phone;
    private String email;
    private String address;
    @Column(name = "emergency_contact")
    private String emergencyContact;
    @Column(name = "previous_school")
    private String previousSchool;

    @Column(name = "admission_date", nullable = false)
    private LocalDate admissionDate;

    @Column(name = "academic_year_id", nullable = false)
    private Long academicYearId;

    @Column(name = "current_class_id", nullable = false)
    private Long currentClassId;

    @Column(name = "current_section_id", nullable = false)
    private Long currentSectionId;

    @Column(name = "roll_number")
    private Integer rollNumber;

    private String category;
    @Column(name = "medical_notes", length = 500)
    private String medicalNotes;

    @Builder.Default @Column(nullable = false)
    private String status = "ACTIVE";

    @Builder.Default @Column(nullable = false)
    private boolean deleted = false;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist void onCreate() { createdAt = Instant.now(); updatedAt = Instant.now(); }
    @PreUpdate void onUpdate() { updatedAt = Instant.now(); }
}
