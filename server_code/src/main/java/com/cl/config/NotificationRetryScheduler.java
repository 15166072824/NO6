package com.cl.config;

import com.cl.entity.TongzhisongjiluEntity;
import com.cl.service.TongzhisongjiluService;
import com.cl.utils.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.Date;
import java.util.List;

@Configuration
@EnableScheduling
public class NotificationRetryScheduler {

    @Autowired
    private TongzhisongjiluService tongzhisongjiluService;

    @Autowired
    private NotificationService notificationService;

    @Scheduled(fixedRate = 60000)
    public void retryFailedNotifications() {
        System.out.println("检查并重试失败的通知...");
        
        List<TongzhisongjiluEntity> failedLogs = tongzhisongjiluService.selectList(
            new com.baomidou.mybatisplus.mapper.EntityWrapper<TongzhisongjiluEntity>()
                .eq("songzhizhuangtai", "发送失败")
                .lt("chongshicishu", 5)
                .le("xiayicisongshishijian", new Date())
        );

        for (TongzhisongjiluEntity log : failedLogs) {
            System.out.println("正在重试通知: " + log.getTongzhibianhao());
            notificationService.retryNotification(log);
        }
    }
}
