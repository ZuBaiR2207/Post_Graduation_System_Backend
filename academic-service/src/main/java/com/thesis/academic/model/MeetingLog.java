package com.thesis.academic.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "meeting_logs")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class MeetingLog {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) private Long thesisId;
    @Column(nullable = false) private Long studentId;
    @Column(nullable = false) private Long supervisorId;

    @Column(nullable = false) private LocalDateTime meetingDate;

    @Column(nullable = false) private String venue;   // e.g. "Room A101" or "Google Meet"

    @Column(nullable = false, columnDefinition = "TEXT")
    private String agenda;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(columnDefinition = "TEXT")
    private String actionItems;

    @Enumerated(EnumType.STRING)
    private MeetingType type;

    private LocalDateTime createdAt;
    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }

    public enum MeetingType { IN_PERSON, ONLINE, HYBRID }
}
