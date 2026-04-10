package com.cl.config;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.enums.SendStatusEnum;
import com.cl.service.JiuzhentongzhiService;
import com.cl.service.NotificationSendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Date;
import java.util.List;

@Component
public class NotificationScheduleTask {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Autowired
    private NotificationSendService notificationSendService;

    @PostConstruct
    public void init() {
        System.out.println("========== NotificationScheduleTask 初始化成功 ==========");
    }

    @Scheduled(fixedRate = 60000)
    public void sendPendingNotifications() {
        System.out.println("========== 定时任务执行：sendPendingNotifications - " + new Date() + " ==========");
        try {
            EntityWrapper<JiuzhentongzhiEntity> wrapper = new EntityWrapper<>();
            wrapper.eq("send_status", SendStatusEnum.PENDING.getCode());
            wrapper.le("tongzhishijian", new Date());
            
            List<JiuzhentongzhiEntity> notices = jiuzhentongzhiService.selectList(wrapper);
            System.out.println("待发送通知数量: " + (notices != null ? notices.size() : 0));
            
            if (notices != null && !notices.isEmpty()) {
                for (JiuzhentongzhiEntity notice : notices) {
                    System.out.println("正在发送通知: " + notice.getTongzhibianhao());
                    notificationSendService.sendNotification(notice.getId());
                }
            }
        } catch (Exception e) {
            System.out.println("定时任务执行异常: sendPendingNotifications");
            e.printStackTrace();
        }
    }

    @Scheduled(fixedRate = 300000)
    public void retryFailedNotifications() {
        System.out.println("========== 定时任务执行：retryFailedNotifications - " + new Date() + " ==========");
        try {
            EntityWrapper<JiuzhentongzhiEntity> wrapper = new EntityWrapper<>();
            wrapper.eq("send_status", SendStatusEnum.FAILED.getCode());
            
            List<JiuzhentongzhiEntity> failedNotices = jiuzhentongzhiService.selectList(wrapper);
            System.out.println("失败通知数量: " + (failedNotices != null ? failedNotices.size() : 0));
            
            if (failedNotices != null && !failedNotices.isEmpty()) {
                for (JiuzhentongzhiEntity notice : failedNotices) {
                    Integer retryCount = notice.getRetryCount();
                    Integer maxRetryCount = notice.getMaxRetryCount();
                    
                    if (retryCount == null) retryCount = 0;
                    if (maxRetryCount == null) maxRetryCount = 3;
                    
                    if (retryCount < maxRetryCount) {
                        System.out.println("正在重试通知: " + notice.getTongzhibianhao() + ", 重试次数: " + retryCount);
                        notice.setSendStatus(SendStatusEnum.PENDING.getCode());
                        jiuzhentongzhiService.updateById(notice);
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("定时任务执行异常: retryFailedNotifications");
            e.printStackTrace();
        }
    }
}
