package com.cl.task;

import com.cl.service.NotifyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 通知重试定时任务
 * 定时检查并重新发送失败的通知
 */
@Component
public class NotificationRetryTask {

    @Autowired
    private NotifyService notifyService;

    /**
     * 每5分钟执行一次重试任务
     * 检查发送失败的通知并进行重试
     */
    @Scheduled(fixedRate = 5 * 60 * 1000) // 5分钟
    public void retryFailedNotifications() {
        System.out.println("【定时任务】开始执行通知重试任务，时间：" + new Date());
        try {
            notifyService.retryFailedNotifications();
            System.out.println("【定时任务】通知重试任务执行完成，时间：" + new Date());
        } catch (Exception e) {
            System.err.println("【定时任务】通知重试任务执行失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 每小时执行一次统计任务
     * 输出通知发送情况的统计信息
     */
    @Scheduled(cron = "0 0 * * * ?") // 每小时整点执行
    public void notificationStatistics() {
        System.out.println("【定时任务】开始执行通知统计任务，时间：" + new Date());
        try {
            NotifyService.NotificationStatistics stats = notifyService.getNotificationStatistics();
            System.out.println("========== 通知发送统计 ==========");
            System.out.println("待发送数量：" + stats.getPendingCount());
            System.out.println("发送成功数量：" + stats.getSuccessCount());
            System.out.println("发送失败数量：" + stats.getFailedCount());
            System.out.println("总数量：" + stats.getTotalCount());
            System.out.println("==================================");
        } catch (Exception e) {
            System.err.println("【定时任务】通知统计任务执行失败：" + e.getMessage());
            e.printStackTrace();
        }
    }
}
