package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "examinations")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Examination {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "academic_year_id", nullable = false)
    private Long academicYearId;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 40)
    private String category;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Builder.Default @Column(nullable = false)
    private String status = "SCHEDULED";

    @Builder.Default @Column(nullable = false)
    private boolean verified = false;

    @Column(name = "verified_by")
    private Long verifiedBy;

    @Builder.Default @Column(nullable = false)
    private boolean published = false;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Builder.Default @Column(name = "rank_enabled", nullable = false)
    private boolean rankEnabled = true;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @PrePersist void onCreate() { createdAt = Instant.now(); }
}
