package com.cl.task;

import com.cl.service.TongzhijiluService;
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
    private TongzhijiluService tongzhijiluService;

    /**
     * 每5分钟执行一次重试
     * 重试发送失败的通知
     */
    @Scheduled(fixedRate = 5 * 60 * 1000) // 5分钟
    public void retryFailedNotifications() {
        logger.info("开始执行通知重试任务...");
        try {
            tongzhijiluService.retryFailedNotifications();
            logger.info("通知重试任务执行完成");
        } catch (Exception e) {
            logger.error("通知重试任务执行失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 每小时执行一次清理
     * 清理超过7天的已处理记录（可选）
     */
    @Scheduled(cron = "0 0 * * * ?") // 每小时执行一次
    public void cleanupOldRecords() {
        logger.info("开始执行通知记录清理任务...");
        try {
            // 这里可以添加清理逻辑，例如删除超过7天的已处理记录
            // 暂时不实现删除，保留所有记录供查询
            logger.info("通知记录清理任务执行完成");
        } catch (Exception e) {
            logger.error("通知记录清理任务执行失败: {}", e.getMessage(), e);
        }
    }
}
