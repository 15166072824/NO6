package com.cl.config;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.NotificationRecordEntity;
import com.cl.service.NotificationRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
public class NotificationRetryScheduler {

    @Autowired
    private NotificationRecordService notificationRecordService;

    @Scheduled(fixedRate = 60000)
    public void retryFailedNotifications() {
        EntityWrapper<NotificationRecordEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("status", "failed")
               .lt("retry_count", 3);

        List<NotificationRecordEntity> failedRecords = notificationRecordService.selectList(wrapper);

        for (NotificationRecordEntity record : failedRecords) {
            try {
                sendNotification(record);
                record.setStatus("success");
                record.setLastRetryTime(new Date());
                record.setRetryCount(record.getRetryCount() + 1);
                notificationRecordService.updateById(record);
            } catch (Exception e) {
                record.setLastRetryTime(new Date());
                record.setRetryCount(record.getRetryCount() + 1);
                record.setErrorMessage(e.getMessage());
                if (record.getRetryCount() >= record.getMaxRetryCount()) {
                    record.setStatus("failed_final");
                }
                notificationRecordService.updateById(record);
            }
        }
    }

    private void sendNotification(NotificationRecordEntity record) throws Exception {
        System.out.println("重试发送通知到: " + record.getPhone() + ", 内容: " + record.getContent());
    }
}
