package com.thesis.notification.scheduler;

import com.thesis.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationScheduler {

    private final NotificationService notificationService;

    // Runs every 5 minutes — processes all pending scheduled notifications
    @Scheduled(fixedDelay = 300000)
    public void processPendingNotifications() {
        log.info("Scheduler: checking for pending notifications...");
        notificationService.processPendingScheduled();
    }

    // Runs every day at 8:00 AM — placeholder for daily digest
    @Scheduled(cron = "0 0 8 * * *")
    public void dailyDigest() {
        log.info("Scheduler: running daily digest at 8:00 AM");
        // Extend here: fetch students with upcoming deadlines from academic-service
        // and send reminder emails
    }
}
