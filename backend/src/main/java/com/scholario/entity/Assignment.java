package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "assignments")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Assignment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "class_room_id", nullable = false)
    private Long classRoomId;

    @Column(name = "section_id", nullable = false)
    private Long sectionId;

    @Column(name = "subject_id", nullable = false)
    private Long subjectId;

    @Column(name = "teacher_id", nullable = false)
    private Long teacherId;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(name = "due_date", nullable = false)
    private Instant dueDate;

    @Builder.Default @Column(name = "max_marks", nullable = false)
    private int maxMarks = 20;

    @Column(name = "reference_file_url")
    private String referenceFileUrl;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @PrePersist void onCreate() { createdAt = Instant.now(); }
}
