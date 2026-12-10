package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "inventory_items")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class InventoryItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "item_code", nullable = false, length = 40)
    private String itemCode;

    @Column(nullable = false, length = 140)
    private String name;

    @Column(nullable = false, length = 60)
    private String category;

    @Builder.Default @Column(nullable = false)
    private int quantity = 0;

    @Builder.Default @Column(name = "min_threshold", nullable = false)
    private int minThreshold = 10;

    @Builder.Default @Column(nullable = false, length = 30)
    private String unit = "UNITS";

    @Builder.Default @Column(name = "unit_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitCost = BigDecimal.ZERO;

    private String location;
}
