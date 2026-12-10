package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "sections")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Section {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "class_room_id", nullable = false)
    private Long classRoomId;

    @Column(nullable = false, length = 30)
    private String name;

    @Builder.Default @Column(nullable = false)
    private int capacity = 40;

    @Column(name = "room_number")
    private String roomNumber;

    @Column(name = "class_teacher_id")
    private Long classTeacherId;

    @Builder.Default @Column(nullable = false)
    private String status = "ACTIVE";

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist void onCreate() { createdAt = Instant.now(); updatedAt = Instant.now(); }
    @PreUpdate void onUpdate() { updatedAt = Instant.now(); }
}
