package com.cl.task;

import com.cl.service.TongzhiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 通知重试定时任务
 * 定期执行失败通知的重试
 */
@Component
public class TongzhiRetryTask {
    
    private static final Logger logger = LoggerFactory.getLogger(TongzhiRetryTask.class);
    
    @Autowired
    private TongzhiService tongzhiService;
    
    /**
     * 每5分钟执行一次重试任务
     * 检查并重新发送失败的通知
     */
    @Scheduled(fixedRate = 5 * 60 * 1000) // 5分钟
    public void retryFailedNotifications() {
        logger.info("定时任务：开始执行通知重试");
        try {
            tongzhiService.retryFailedNotifications();
        } catch (Exception e) {
            logger.error("定时任务：通知重试执行失败", e);
        }
    }
    
    /**
     * 每小时执行一次清理任务
     * 可以在这里添加过期通知的清理逻辑
     */
    @Scheduled(cron = "0 0 * * * ?") // 每小时执行一次
    public void hourlyCleanup() {
        logger.info("定时任务：开始执行每小时清理任务");
        // 可以在这里添加清理过期通知的逻辑
    }
}
