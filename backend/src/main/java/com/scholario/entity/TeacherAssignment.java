package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "teacher_assignments")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class TeacherAssignment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "academic_year_id", nullable = false)
    private Long academicYearId;

    @Column(name = "teacher_id", nullable = false)
    private Long teacherId;

    @Column(name = "class_room_id", nullable = false)
    private Long classRoomId;

    @Column(name = "section_id", nullable = false)
    private Long sectionId;

    @Column(name = "subject_id", nullable = false)
    private Long subjectId;
}
