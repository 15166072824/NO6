package com.cl.config;

import com.cl.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
public class NotificationScheduleConfig {

    @Autowired
    private NotificationService notificationService;

    @Scheduled(cron = "0 0/5 * * * ?")
    public void retryFailedNotifications() {
        System.out.println("开始执行通知重试任务...");
        notificationService.retryFailedNotifications();
        System.out.println("通知重试任务执行完成。");
    }
}
