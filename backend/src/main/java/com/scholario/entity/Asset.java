package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "assets")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Asset {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "asset_tag", nullable = false, unique = true, length = 50)
    private String assetTag;

    @Column(nullable = false, length = 140)
    private String name;

    @Column(nullable = false, length = 60)
    private String category;

    @Column(name = "assigned_to", length = 120)
    private String assignedTo;

    @Builder.Default @Column(name = "condition_status", nullable = false, length = 40)
    private String conditionStatus = "GOOD";

    @Column(name = "purchase_date")
    private LocalDate purchaseDate;
}
