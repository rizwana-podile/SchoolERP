package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "student_enrollments")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class StudentEnrollment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "academic_year_id", nullable = false)
    private Long academicYearId;

    @Column(name = "class_room_id", nullable = false)
    private Long classRoomId;

    @Column(name = "section_id", nullable = false)
    private Long sectionId;

    @Column(name = "roll_number")
    private Integer rollNumber;

    @Builder.Default @Column(name = "enrollment_status", nullable = false)
    private String enrollmentStatus = "ENROLLED";

    @Column(name = "promoted_from_id")
    private Long promotedFromId;

    @Column(name = "enrolled_at", nullable = false)
    private Instant enrolledAt;

    @PrePersist void onCreate() { enrolledAt = Instant.now(); }
}
