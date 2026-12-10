package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "hostels")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Hostel {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(nullable = false, length = 120)
    private String name;

    @Builder.Default @Column(name = "hostel_type", nullable = false, length = 30)
    private String hostelType = "BOYS";

    @Column(name = "warden_name", length = 120)
    private String wardenName;

    @Builder.Default @Column(name = "total_rooms", nullable = false)
    private int totalRooms = 20;

    @Builder.Default @Column(nullable = false, length = 30)
    private String status = "ACTIVE";
}
