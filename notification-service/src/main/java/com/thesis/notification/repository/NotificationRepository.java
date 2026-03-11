package com.thesis.notification.repository;

import com.thesis.notification.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipientId(Long recipientId);
    List<Notification> findByStatus(Notification.NotificationStatus status);
    List<Notification> findByStatusAndScheduledAtBefore(
            Notification.NotificationStatus status, LocalDateTime now);
}
