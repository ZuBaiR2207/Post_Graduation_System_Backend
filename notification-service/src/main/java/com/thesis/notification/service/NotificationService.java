package com.thesis.notification.service;

import com.thesis.notification.model.Notification;
import com.thesis.notification.model.Notification.*;
import com.thesis.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository repo;
    private final JavaMailSender mailSender;

    // Send immediately
    public Notification sendNow(Long recipientId, String email,
                                 String subject, String message,
                                 NotificationType type) {
        Notification n = Notification.builder()
                .recipientId(recipientId)
                .recipientEmail(email)
                .subject(subject)
                .message(message)
                .type(type)
                .status(NotificationStatus.PENDING)
                .build();
        n = repo.save(n);
        return sendEmail(n);
    }

    // Schedule for later
    public Notification schedule(Long recipientId, String email,
                                  String subject, String message,
                                  NotificationType type, LocalDateTime scheduledAt) {
        Notification n = Notification.builder()
                .recipientId(recipientId)
                .recipientEmail(email)
                .subject(subject)
                .message(message)
                .type(type)
                .status(NotificationStatus.PENDING)
                .scheduledAt(scheduledAt)
                .build();
        return repo.save(n);
    }

    // Called by the scheduler
    public void processPendingScheduled() {
        List<Notification> due = repo.findByStatusAndScheduledAtBefore(
                NotificationStatus.PENDING, LocalDateTime.now());
        due.forEach(this::sendEmail);
        log.info("Processed {} scheduled notifications", due.size());
    }

    public Notification sendEmail(Notification n) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(n.getRecipientEmail());
            msg.setSubject("[Thesis System] " + n.getSubject());
            msg.setText(n.getMessage());
            mailSender.send(msg);
            n.setStatus(NotificationStatus.SENT);
            n.setSentAt(LocalDateTime.now());
            log.info("Email sent to {}", n.getRecipientEmail());
        } catch (Exception e) {
            n.setStatus(NotificationStatus.FAILED);
            log.error("Failed to send email to {}: {}", n.getRecipientEmail(), e.getMessage());
        }
        return repo.save(n);
    }

    // Convenience helpers for common events
    public void notifyThesisStatusChange(Long studentId, String email, String thesisTitle, String newStatus) {
        sendNow(studentId, email,
                "Thesis Status Updated: " + newStatus,
                "Dear Student,\n\nYour thesis \"" + thesisTitle + "\" status has been updated to: " + newStatus +
                "\n\nPlease log in to the system for more details.\n\nRegards,\nThesis Management System",
                NotificationType.THESIS_STATUS_CHANGE);
    }

    public void notifyMeetingReminder(Long studentId, String email, String meetingDate, String venue) {
        sendNow(studentId, email,
                "Meeting Reminder",
                "Dear Student,\n\nYou have a scheduled meeting on " + meetingDate + " at " + venue +
                ".\n\nPlease be prepared.\n\nRegards,\nThesis Management System",
                NotificationType.MEETING_REMINDER);
    }

    public void notifyDeadlineReminder(Long studentId, String email, String deadlineType, String date) {
        sendNow(studentId, email,
                "Deadline Reminder: " + deadlineType,
                "Dear Student,\n\nThis is a reminder that your " + deadlineType +
                " deadline is on " + date + ".\n\nPlease ensure timely submission.\n\nRegards,\nThesis Management System",
                NotificationType.DEADLINE_REMINDER);
    }

    public List<Notification> getByRecipient(Long recipientId) {
        return repo.findByRecipientId(recipientId);
    }

    public List<Notification> getAll() { return repo.findAll(); }

    public void cancel(Long id) {
        Notification n = repo.findById(id).orElseThrow();
        n.setStatus(NotificationStatus.CANCELLED);
        repo.save(n);
    }
}
