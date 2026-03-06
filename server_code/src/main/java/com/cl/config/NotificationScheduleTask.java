package com.cl.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.cl.service.TongzhijiluService;

@Component
public class NotificationScheduleTask {

    private static final Logger logger = LoggerFactory.getLogger(NotificationScheduleTask.class);

    @Autowired
    private TongzhijiluService tongzhijiluService;

    @Scheduled(cron = "0 0/10 * * * ?")
    public void retryFailedNotifications() {
        logger.info("开始执行通知重试定时任务");
        try {
            tongzhijiluService.retryFailedNotifications();
            logger.info("通知重试定时任务执行完成");
        } catch (Exception e) {
            logger.error("通知重试定时任务执行异常", e);
        }
    }
}
