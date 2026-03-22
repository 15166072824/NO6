package com.cl.config;

import com.cl.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class NotificationRetryTask {

    @Autowired
    private NotificationService notificationService;

    @Scheduled(fixedRate = 60000)
    public void retryFailedNotifications() {
        System.out.println("Starting automatic retry for failed notifications...");
        notificationService.autoRetryFailedNotifications();
        System.out.println("Automatic retry completed.");
    }
}
