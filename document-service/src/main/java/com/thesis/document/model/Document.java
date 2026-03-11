package com.thesis.document.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "documents", indexes = {
        @Index(name = "idx_owner",    columnList = "ownerId"),
        @Index(name = "idx_thesis",   columnList = "thesisId"),
        @Index(name = "idx_category", columnList = "category"),
})
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Document {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) private Long ownerId;
    private Long thesisId;

    @Column(nullable = false) private String originalFileName;
    @Column(nullable = false) private String storedFileName;  // UUID-prefixed unique name
    @Column(nullable = false) private String fileType;        // MIME type
    @Column(nullable = false) private Long   fileSize;        // bytes
    @Column(nullable = false) private String storagePath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    // Metadata indexing fields
    private String description;
    private String tags;          // comma-separated keywords
    private String version;       // e.g. "v1.0", "v2.1"
    private boolean isTemplate   = false;
    private boolean isPublic     = false;

    @Column(nullable = false)
    private LocalDateTime uploadedAt;

    @PrePersist protected void onCreate() { uploadedAt = LocalDateTime.now(); }

    public enum Category {
        THESIS_DRAFT, THESIS_FINAL,
        ACADEMIC_FORM, VISA_DOCUMENT,
        EVALUATION_FORM, MEETING_MINUTES,
        RESEARCH_DATA, TEMPLATE, OTHER
    }
}
