package com.cl.task;

import com.cl.service.TongzhiFasongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 通知定时任务
 */
@Component
@EnableScheduling
public class TongzhiScheduledTask {

    @Autowired
    private TongzhiFasongService tongzhiFasongService;

    /**
     * 每分钟检查一次待发送的通知
     */
    @Scheduled(cron = "0 * * * * ?")
    public void checkPendingNotifications() {
        tongzhiFasongService.processPendingNotifications();
    }

    /**
     * 每5分钟重试一次发送失败的通知
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void retryFailedNotifications() {
        tongzhiFasongService.retryFailedNotifications();
    }
}
