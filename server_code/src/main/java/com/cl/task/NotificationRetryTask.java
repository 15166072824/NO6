package com.cl.task;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import com.cl.service.JiuzhentongzhiService;

@Component
public class NotificationRetryTask {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    /**
     * 定时任务：每5分钟重试一次发送失败的通知
     * cron表达式：0 0/5 * * * ? 表示每5分钟执行一次
     */
    @Scheduled(cron = "0 0/5 * * * ?")
    public void retryFailedNotifications() {
        System.out.println("开始执行通知重试任务，时间：" + new java.util.Date());
        try {
            jiuzhentongzhiService.retrySendFailedNotifications();
            System.out.println("通知重试任务执行完成");
        } catch (Exception e) {
            System.err.println("通知重试任务执行异常：");
            e.printStackTrace();
        }
    }
}

