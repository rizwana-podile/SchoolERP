package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "hostel_rooms")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class HostelRoom {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "hostel_id", nullable = false)
    private Long hostelId;

    @Column(name = "room_number", nullable = false, length = 30)
    private String roomNumber;

    @Builder.Default @Column(name = "floor_number", nullable = false)
    private int floorNumber = 1;

    @Builder.Default @Column(nullable = false)
    private int capacity = 4;

    @Builder.Default @Column(name = "occupied_count", nullable = false)
    private int occupiedCount = 0;

    @Builder.Default @Column(name = "monthly_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal monthlyFee = BigDecimal.valueOf(3500);

    @Builder.Default @Column(nullable = false, length = 30)
    private String status = "AVAILABLE";
}
