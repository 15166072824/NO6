package com.cl.task;

import com.cl.service.AppointmentNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 通知定时任务
 * 
 * 修改后的逻辑：
 * 1. 预约成功时已立即发送所有通知，无需定时发送
 * 2. 定时任务只处理发送失败的通知重试
 * 3. 每5分钟检查一次失败通知并重试
 */
@Component
public class TongzhiTask {

    @Autowired
    private AppointmentNotificationService appointmentNotificationService;

    /**
     * 每5分钟重试一次发送失败的通知
     * 对未达到最大重试次数的失败通知进行重试
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void retryFailedNotifications() {
        System.out.println("[定时任务] 开始检查失败通知...");
        try {
            appointmentNotificationService.retryFailedNotifications();
        } catch (Exception e) {
            System.err.println("[定时任务] 重试失败通知时发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
