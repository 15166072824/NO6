package com.cl.task;

import com.cl.service.NotificationSendService;
import com.cl.service.TongzhijiluService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 通知定时任务
 * 用于定时检查并发送待发送的通知，以及自动重试失败的通知
 */
@Component
public class NotificationTask {

    @Autowired
    private NotificationSendService notificationSendService;

    @Autowired
    private TongzhijiluService tongzhijiluService;

    /**
     * 每5分钟检查一次待发送的通知
     * 发送到达提醒时间的通知
     */
    @Scheduled(fixedRate = 5 * 60 * 1000) // 5分钟
    public void checkPendingNotifications() {
        try {
            notificationSendService.checkAndSendPendingNotifications();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 每30分钟自动重试发送失败的通知
     */
    @Scheduled(fixedRate = 30 * 60 * 1000) // 30分钟
    public void autoRetryFailedNotifications() {
        try {
            tongzhijiluService.autoRetryFailedNotifications();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 每天凌晨3点清理30天前的已发送成功通知记录
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void cleanExpiredNotifications() {
        try {
            tongzhijiluService.cleanExpiredRecords(30);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
