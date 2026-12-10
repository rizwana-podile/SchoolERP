package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "book_reservations")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class BookReservation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "book_id", nullable = false)
    private Long bookId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "reserved_at", nullable = false)
    private Instant reservedAt;

    @Builder.Default @Column(nullable = false, length = 30)
    private String status = "ACTIVE";

    @PrePersist void onCreate() { reservedAt = Instant.now(); }
}
