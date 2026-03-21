package com.cl.task;

import com.cl.service.TongzhiFasongService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 通知重试定时任务
 * 定期自动重试发送失败的通知
 */
@Component
public class TongzhiRetryTask {

    private static final Logger logger = LoggerFactory.getLogger(TongzhiRetryTask.class);

    @Autowired
    private TongzhiFasongService tongzhiFasongService;

    /**
     * 每5分钟执行一次自动重试
     * 检查并重新发送失败的通知
     */
    @Scheduled(fixedRate = 5 * 60 * 1000) // 5分钟
    public void autoRetryFailedNotifications() {
        logger.info("定时任务：开始自动重试失败的通知...");
        try {
            tongzhiFasongService.autoRetryFailedNotifications();
        } catch (Exception e) {
            logger.error("自动重试通知时发生错误: {}", e.getMessage(), e);
        }
    }

    /**
     * 每小时执行一次检查
     * 检查即将到期的预约通知
     */
    @Scheduled(cron = "0 0 * * * ?") // 每小时执行一次
    public void checkUpcomingNotifications() {
        logger.info("定时任务：检查即将到期的预约通知...");
        // 这里可以添加检查即将到期通知的逻辑
        // 例如检查就诊前24小时、1小时的通知是否已发送
    }
}
