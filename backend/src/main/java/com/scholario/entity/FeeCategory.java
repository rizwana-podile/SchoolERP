package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "fee_categories")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class FeeCategory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(nullable = false, length = 40)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    private String description;
}
