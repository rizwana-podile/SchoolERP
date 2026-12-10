package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "admissions")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Admission {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "academic_year_id")
    private Long academicYearId;

    @Column(name = "application_number", nullable = false, unique = true, length = 50)
    private String applicationNumber;

    @Column(name = "applicant_name", nullable = false, length = 120)
    private String applicantName;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @Column(nullable = false, length = 20)
    private String gender;

    @Column(name = "target_class_id")
    private Long targetClassId;

    @Column(name = "parent_name", nullable = false, length = 120)
    private String parentName;

    @Column(name = "parent_phone", nullable = false, length = 40)
    private String parentPhone;

    @Column(name = "parent_email", nullable = false, length = 150)
    private String parentEmail;

    private String address;
    @Column(name = "previous_school")
    private String previousSchool;
    @Column(name = "previous_grade")
    private String previousGrade;
    @Column(name = "interview_date")
    private Instant interviewDate;
    @Column(name = "interview_notes")
    private String interviewNotes;

    @Builder.Default @Column(name = "admission_fee_paid", nullable = false)
    private boolean admissionFeePaid = false;

    @Builder.Default @Column(nullable = false, length = 40)
    private String status = "ENQUIRY";

    private String remarks;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist void onCreate() { createdAt = Instant.now(); updatedAt = Instant.now(); }
    @PreUpdate void onUpdate() { updatedAt = Instant.now(); }
}
