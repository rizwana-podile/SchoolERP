package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "schools")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class School {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String code;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(name = "registration_number", unique = true, length = 80)
    private String registrationNumber;

    @Column(name = "logo_url")
    private String logoUrl;

    private String address;
    private String city;
    private String district;
    @Column(name = "state_name")
    private String stateName;
    @Column(name = "pin_code")
    private String pinCode;
    @Builder.Default private String country = "India";
    @Column(name = "contact_number")
    private String contactNumber;
    private String email;
    private String website;
    @Column(name = "principal_name")
    private String principalName;
    @Builder.Default @Column(name = "affiliation_board", nullable = false)
    private String affiliationBoard = "CBSE";
    @Builder.Default @Column(name = "school_type", nullable = false)
    private String schoolType = "K12_PUBLIC";
    @Builder.Default @Column(name = "working_days", nullable = false)
    private String workingDays = "MON,TUE,WED,THU,FRI,SAT";
    @Builder.Default @Column(name = "school_timings", nullable = false)
    private String schoolTimings = "08:00 AM - 02:30 PM";
    @Builder.Default @Column(name = "subscription_plan", nullable = false)
    private String subscriptionPlan = "ENTERPRISE";
    @Builder.Default @Column(nullable = false)
    private String status = "ACTIVE";
    @Builder.Default @Column(nullable = false)
    private boolean deleted = false;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() { createdAt = Instant.now(); updatedAt = Instant.now(); }
    @PreUpdate
    void onUpdate() { updatedAt = Instant.now(); }
}
