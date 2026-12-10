package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "room_allocations")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class RoomAllocation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "room_id", nullable = false)
    private Long roomId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "bed_number", length = 20)
    private String bedNumber;

    @Builder.Default @Column(nullable = false, length = 30)
    private String status = "ACTIVE";

    @Column(name = "allocated_at", nullable = false)
    private Instant allocatedAt;

    @Column(name = "vacated_at")
    private Instant vacatedAt;

    @PrePersist void onCreate() { allocatedAt = Instant.now(); }
}
