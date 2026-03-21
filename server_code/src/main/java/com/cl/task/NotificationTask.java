package com.cl.task;

import com.cl.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 通知定时任务
 */
@Component
public class NotificationTask {

    @Autowired
    private NotificationService notificationService;

    /**
     * 每分钟检查一次待发送的通知
     * 发送计划时间已到的通知
     */
    @Scheduled(cron = "0 * * * * ?")
    public void processScheduledNotifications() {
        notificationService.processScheduledNotifications();
    }

    /**
     * 每5分钟检查一次需要重试的通知
     * 重试发送失败的通知（指数退避）
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void processRetryNotifications() {
        notificationService.processRetryNotifications();
    }
}
