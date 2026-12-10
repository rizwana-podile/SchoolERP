package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "study_materials")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class StudyMaterial {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "class_room_id", nullable = false)
    private Long classRoomId;

    @Column(name = "subject_id", nullable = false)
    private Long subjectId;

    @Column(name = "teacher_id", nullable = false)
    private Long teacherId;

    @Column(name = "chapter_name", nullable = false, length = 120)
    private String chapterName;

    @Column(nullable = false, length = 160)
    private String title;

    @Builder.Default @Column(name = "material_type", nullable = false, length = 30)
    private String materialType = "NOTES";

    @Column(name = "file_path")
    private String filePath;

    @Column(name = "external_url")
    private String externalUrl;

    @Column(length = 500)
    private String description;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @PrePersist void onCreate() { createdAt = Instant.now(); }
}
