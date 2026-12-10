package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "marks")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Marks {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "examination_id", nullable = false)
    private Long examinationId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "subject_id", nullable = false)
    private Long subjectId;

    @Builder.Default @Column(name = "max_marks", nullable = false)
    private int maxMarks = 100;

    @Builder.Default @Column(name = "passing_marks", nullable = false)
    private int passingMarks = 35;

    @Column(name = "obtained_marks", nullable = false)
    private double obtainedMarks;

    @Column(name = "grade_letter", length = 10)
    private String gradeLetter;

    @Builder.Default @Column(nullable = false)
    private boolean passed = true;

    @Builder.Default @Column(nullable = false)
    private boolean verified = false;

    @Column(name = "verified_by")
    private Long verifiedBy;

    @Column(name = "entered_by")
    private Long enteredBy;

    private String remarks;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist void onCreate() { updatedAt = Instant.now(); }
    @PreUpdate void onUpdate() { updatedAt = Instant.now(); }
}
