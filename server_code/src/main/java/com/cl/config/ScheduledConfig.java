package com.cl.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.beans.factory.annotation.Autowired;
import com.cl.service.TongzhijiluService;
import com.cl.entity.TongzhijiluEntity;
import java.util.List;
import java.util.Date;

/**
 * 定时任务配置
 * 用于自动重试发送失败的通知
 */
@Configuration
@EnableScheduling
public class ScheduledConfig {

    @Autowired
    private TongzhijiluService tongzhijiluService;

    /**
     * 每5分钟执行一次，重试发送失败的通知
     */
    @Scheduled(fixedRate = 5 * 60 * 1000)
    public void retryFailedNotifications() {
        // 查询发送失败且重试次数小于3次的通知
        List<TongzhijiluEntity> failedList = tongzhijiluService.selectRetryList(3);
        
        for (TongzhijiluEntity record : failedList) {
            try {
                tongzhijiluService.retrySendNotification(record.getId());
            } catch (Exception e) {
                // 记录异常但不影响其他通知的重试
                System.err.println("重试发送通知失败，ID: " + record.getId() + ", 错误: " + e.getMessage());
            }
        }
    }

    /**
     * 每天凌晨1点执行，清理过期通知记录（可选）
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void cleanupOldNotifications() {
        // 可以在这里添加清理过期通知记录的逻辑
        // 例如删除3个月前的已读通知
    }
}
