package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "visitors")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Visitor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "visitor_name", nullable = false, length = 120)
    private String visitorName;

    @Column(nullable = false, length = 40)
    private String phone;

    @Column(nullable = false, length = 200)
    private String purpose;

    @Column(name = "whom_to_meet", length = 120)
    private String whomToMeet;

    @Column(name = "check_in_at", nullable = false)
    private Instant checkInAt;

    @Column(name = "check_out_at")
    private Instant checkOutAt;

    @Builder.Default @Column(nullable = false)
    private String status = "CHECKED_IN";

    @PrePersist void onCreate() { checkInAt = Instant.now(); }
}
