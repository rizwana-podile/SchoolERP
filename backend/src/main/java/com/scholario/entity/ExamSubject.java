package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "exam_subjects")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class ExamSubject {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "examination_id", nullable = false)
    private Long examinationId;

    @Column(name = "class_room_id", nullable = false)
    private Long classRoomId;

    @Column(name = "subject_id", nullable = false)
    private Long subjectId;

    @Builder.Default @Column(name = "max_marks", nullable = false)
    private int maxMarks = 100;

    @Builder.Default @Column(name = "passing_marks", nullable = false)
    private int passingMarks = 35;
}
