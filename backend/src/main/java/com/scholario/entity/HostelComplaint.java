package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "hostel_complaints")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class HostelComplaint {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "hostel_id", nullable = false)
    private Long hostelId;

    @Column(name = "student_id")
    private Long studentId;

    @Column(nullable = false, length = 140)
    private String title;

    @Column(nullable = false, length = 500)
    private String description;

    @Builder.Default @Column(nullable = false, length = 30)
    private String status = "OPEN";

    @Column(name = "resolution_notes")
    private String resolutionNotes;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @PrePersist void onCreate() { createdAt = Instant.now(); }
}
