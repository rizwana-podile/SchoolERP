package com.scholario.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "admission_documents")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class AdmissionDocument {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "admission_id", nullable = false)
    private Long admissionId;

    @Column(name = "document_type", nullable = false, length = 60)
    private String documentType;

    @Column(name = "file_name", nullable = false, length = 180)
    private String fileName;

    @Column(name = "file_path", nullable = false)
    private String filePath;

    @Builder.Default @Column(nullable = false)
    private boolean verified = false;

    @Column(name = "verified_by")
    private Long verifiedBy;

    @Column(name = "uploaded_at", nullable = false)
    private Instant uploadedAt;

    @PrePersist void onCreate() { uploadedAt = Instant.now(); }
}
