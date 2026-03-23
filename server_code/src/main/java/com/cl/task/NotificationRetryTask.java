package com.cl.task;

import com.cl.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 通知重试定时任务
 * 定时重试发送失败的通知
 */
@Component
public class NotificationRetryTask {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationRetryTask.class);
    
    @Autowired
    private NotificationService notificationService;
    
    /**
     * 每5分钟执行一次重试
     * 重试发送失败的通知
     */
    @Scheduled(fixedRate = 5 * 60 * 1000) // 5分钟
    public void retryFailedNotifications() {
        logger.info("定时任务：开始重试发送失败的通知");
        try {
            notificationService.retryFailedNotifications();
        } catch (Exception e) {
            logger.error("重试发送通知时发生异常: {}", e.getMessage());
        }
    }
}
