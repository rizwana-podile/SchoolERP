package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "student_transport")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class StudentTransport {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "student_id", nullable = false, unique = true)
    private Long studentId;

    @Column(name = "route_id", nullable = false)
    private Long routeId;

    @Column(name = "stop_id", nullable = false)
    private Long stopId;

    @Builder.Default @Column(nullable = false, length = 30)
    private String status = "ACTIVE";

    @Column(name = "allocated_at", nullable = false)
    private Instant allocatedAt;

    @PrePersist void onCreate() { allocatedAt = Instant.now(); }
}
