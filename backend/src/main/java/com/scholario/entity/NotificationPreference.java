package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "notification_preferences")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class NotificationPreference {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Builder.Default @Column(name = "email_enabled", nullable = false)
    private boolean emailEnabled = true;

    @Builder.Default @Column(name = "sms_enabled", nullable = false)
    private boolean smsEnabled = false;

    @Builder.Default @Column(name = "in_app_enabled", nullable = false)
    private boolean inAppEnabled = true;
}
