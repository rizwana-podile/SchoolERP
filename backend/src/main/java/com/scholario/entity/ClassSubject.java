package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "class_subjects")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class ClassSubject {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "academic_year_id", nullable = false)
    private Long academicYearId;

    @Column(name = "class_room_id", nullable = false)
    private Long classRoomId;

    @Column(name = "subject_id", nullable = false)
    private Long subjectId;

    @Builder.Default @Column(name = "max_marks", nullable = false)
    private int maxMarks = 100;

    @Builder.Default @Column(name = "passing_marks", nullable = false)
    private int passingMarks = 35;
}
