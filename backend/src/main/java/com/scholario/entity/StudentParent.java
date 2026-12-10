package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "student_parents")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class StudentParent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "parent_id", nullable = false)
    private Long parentId;

    @Builder.Default @Column(nullable = false, length = 30)
    private String relationship = "GUARDIAN";

    @Builder.Default @Column(name = "primary_contact", nullable = false)
    private boolean primaryContact = true;
}
