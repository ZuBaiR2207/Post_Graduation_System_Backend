package com.thesis.notification.controller;

import com.thesis.notification.model.Notification;
import com.thesis.notification.service.NotificationService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService service;

    @Data
    static class SendRequest {
        private Long recipientId;
        private String recipientEmail;
        private String subject;
        private String message;
        private Notification.NotificationType type;
        private LocalDateTime scheduledAt;  // null = send immediately
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String,String>> health() {
        return ResponseEntity.ok(Map.of("status","UP","service","notification-service"));
    }

    @PostMapping("/send")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
    public ResponseEntity<Notification> send(@RequestBody SendRequest req) {
        Notification n;
        if (req.getScheduledAt() != null) {
            n = service.schedule(req.getRecipientId(), req.getRecipientEmail(),
                    req.getSubject(), req.getMessage(), req.getType(), req.getScheduledAt());
        } else {
            n = service.sendNow(req.getRecipientId(), req.getRecipientEmail(),
                    req.getSubject(), req.getMessage(), req.getType());
        }
        return ResponseEntity.ok(n);
    }

    @GetMapping("/my/{recipientId}")
    public ResponseEntity<List<Notification>> myNotifications(@PathVariable Long recipientId) {
        return ResponseEntity.ok(service.getByRecipient(recipientId));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Notification>> all() {
        return ResponseEntity.ok(service.getAll());
    }

    @DeleteMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String,String>> cancel(@PathVariable Long id) {
        service.cancel(id);
        return ResponseEntity.ok(Map.of("message","Notification cancelled"));
    }
}
