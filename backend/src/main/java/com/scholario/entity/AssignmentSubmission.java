package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "assignment_submissions")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class AssignmentSubmission {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "assignment_id", nullable = false)
    private Long assignmentId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "submission_text", length = 1000)
    private String submissionText;

    @Column(name = "file_name", length = 180)
    private String fileName;

    @Column(name = "file_path")
    private String filePath;

    @Builder.Default @Column(name = "late_submission", nullable = false)
    private boolean lateSubmission = false;

    @Column(name = "marks_awarded")
    private Double marksAwarded;

    @Column(length = 500)
    private String feedback;

    @Builder.Default @Column(nullable = false, length = 30)
    private String status = "SUBMITTED";

    @Column(name = "submitted_at", nullable = false)
    private Instant submittedAt;

    @PrePersist void onCreate() { submittedAt = Instant.now(); }
}
