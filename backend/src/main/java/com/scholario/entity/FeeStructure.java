package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "fee_structures")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class FeeStructure {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "academic_year_id", nullable = false)
    private Long academicYearId;

    @Column(name = "class_room_id", nullable = false)
    private Long classRoomId;

    @Column(name = "fee_category_id", nullable = false)
    private Long feeCategoryId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Builder.Default @Column(nullable = false, length = 30)
    private String frequency = "TERM";

    @Builder.Default @Column(name = "due_day", nullable = false)
    private int dueDay = 10;
}
