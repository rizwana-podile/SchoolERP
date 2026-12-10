package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "grades")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Grade {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "grade_letter", nullable = false, length = 10)
    private String gradeLetter;

    @Column(name = "min_percentage", nullable = false)
    private double minPercentage;

    @Column(name = "max_percentage", nullable = false)
    private double maxPercentage;

    @Column(name = "grade_point", nullable = false)
    private double gradePoint;

    private String description;
}
