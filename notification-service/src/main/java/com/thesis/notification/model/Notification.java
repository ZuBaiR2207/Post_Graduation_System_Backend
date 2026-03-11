package com.thesis.notification.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Notification {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) private Long recipientId;
    @Column(nullable = false) private String recipientEmail;
    @Column(nullable = false) private String subject;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationStatus status;

    private LocalDateTime scheduledAt;   // for scheduled reminders
    private LocalDateTime sentAt;
    private LocalDateTime createdAt;

    @PrePersist protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) status = NotificationStatus.PENDING;
    }

    public enum NotificationType {
        THESIS_STATUS_CHANGE, MEETING_REMINDER, EVALUATION_DUE,
        DEADLINE_REMINDER, GENERAL, SUBMISSION_CONFIRMATION
    }

    public enum NotificationStatus { PENDING, SENT, FAILED, CANCELLED }
}
