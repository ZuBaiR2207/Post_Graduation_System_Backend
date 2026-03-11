package com.thesis.academic.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

// ── Thesis ─────────────────────────────────────────────────────────────────
@Entity
@Table(name = "theses")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Thesis {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) private Long studentId;
    @Column(nullable = false) private Long supervisorId;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    private int completionPercentage = 0;

    private LocalDate proposedStartDate;
    private LocalDate proposedEndDate;
    private LocalDate actualEndDate;

    @Column(updatable = false) private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist  protected void onCreate() { createdAt = updatedAt = LocalDateTime.now(); }
    @PreUpdate   protected void onUpdate() { updatedAt = LocalDateTime.now(); }

    public enum Status {
        DRAFT, SUBMITTED, UNDER_REVIEW, REVISION,
        APPROVED, IN_PROGRESS, COMPLETED, FAILED
    }
}
