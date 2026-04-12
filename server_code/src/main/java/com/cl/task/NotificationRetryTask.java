package com.cl.task;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cl.service.JiuzhentongzhiService;

@Configuration
@EnableScheduling
public class NotificationRetryTask {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationRetryTask.class);
    
    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;
    
    @Scheduled(cron = "0 0 */1 * * ?")
    public void retryFailedNotifications() {
        logger.info("开始执行通知重试定时任务...");
        try {
            jiuzhentongzhiService.retryFailedNotifications();
            logger.info("通知重试定时任务执行完成");
        } catch (Exception e) {
            logger.error("通知重试定时任务执行失败", e);
        }
    }
}
