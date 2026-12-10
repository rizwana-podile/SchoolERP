package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "report_cards")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class ReportCard {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "examination_id", nullable = false)
    private Long examinationId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "total_marks", nullable = false)
    private double totalMarks;

    @Column(name = "obtained_marks", nullable = false)
    private double obtainedMarks;

    @Column(nullable = false)
    private double percentage;

    @Column(name = "overall_grade", nullable = false, length = 10)
    private String overallGrade;

    @Column(name = "result_status", nullable = false, length = 20)
    private String resultStatus;

    @Column(name = "class_rank")
    private Integer classRank;

    @Column(name = "generated_at", nullable = false)
    private Instant generatedAt;

    @PrePersist void onCreate() { generatedAt = Instant.now(); }
}
