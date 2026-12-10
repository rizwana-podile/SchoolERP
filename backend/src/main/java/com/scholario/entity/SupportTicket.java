package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "support_tickets")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class SupportTicket {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "created_by_user_id", nullable = false)
    private Long createdByUserId;

    @Column(name = "assigned_to_user_id")
    private Long assignedToUserId;

    @Column(name = "student_id")
    private Long studentId;

    @Builder.Default @Column(nullable = false, length = 40)
    private String category = "PARENT_TEACHER";

    @Column(nullable = false, length = 160)
    private String subject;

    @Column(nullable = false, length = 1000)
    private String message;

    @Column(name = "requested_meeting_date")
    private Instant requestedMeetingDate;

    @Builder.Default @Column(nullable = false, length = 30)
    private String status = "OPEN";

    @Column(name = "reply_text", length = 1000)
    private String replyText;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @PrePersist void onCreate() { createdAt = Instant.now(); }
}
