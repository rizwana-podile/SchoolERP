package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "library_books")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class LibraryBook {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "category_id")
    private Long categoryId;

    @Column(nullable = false, length = 40)
    private String isbn;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(nullable = false, length = 120)
    private String author;

    private String publisher;
    private String edition;

    @Builder.Default @Column(name = "total_copies", nullable = false)
    private int totalCopies = 1;

    @Builder.Default @Column(name = "available_copies", nullable = false)
    private int availableCopies = 1;

    @Column(name = "shelf_location", length = 40)
    private String shelfLocation;

    @Builder.Default @Column(nullable = false, length = 30)
    private String status = "AVAILABLE";

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @PrePersist void onCreate() { createdAt = Instant.now(); }
}
