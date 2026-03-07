package com.cl.config;

import com.cl.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * 通知定时任务配置
 * 定时执行通知发送和失败重试任务
 * @author 
 * @email 
 * @date 2025-03-08
 */
@Configuration
@EnableScheduling
public class NotificationScheduleConfig {

    private static final Logger logger = LoggerFactory.getLogger(NotificationScheduleConfig.class);

    @Autowired
    private NotificationService notificationService;

    /**
     * 定时发送待发送的通知
     * 每60秒执行一次
     */
    @Scheduled(fixedRate = 60000)
    public void processNotifications() {
        logger.info("开始执行通知发送定时任务...");
        try {
            notificationService.sendPendingNotifications();
            logger.info("通知发送定时任务执行完成");
        } catch (Exception e) {
            logger.error("通知发送定时任务执行失败", e);
        }
    }

    /**
     * 定时重试发送失败的通知
     * 每5分钟执行一次
     */
    @Scheduled(fixedRate = 300000)
    public void retryFailedNotifications() {
        logger.info("开始执行失败通知重试定时任务...");
        try {
            notificationService.retryFailedNotifications();
            logger.info("失败通知重试定时任务执行完成");
        } catch (Exception e) {
            logger.error("失败通知重试定时任务执行失败", e);
        }
    }
}
