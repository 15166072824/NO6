package com.cl.config;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.service.JiuzhentongzhiService;
import com.cl.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NotificationRetryScheduler {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Autowired
    private NotificationService notificationService;

    @Scheduled(fixedRate = 60000)
    public void retryFailedNotifications() {
        EntityWrapper<JiuzhentongzhiEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("songfazhuangtai", "发送失败");
        wrapper.lt("chongshicishu", 5);

        List<JiuzhentongzhiEntity> failedNotifications = jiuzhentongzhiService.selectList(wrapper);

        for (JiuzhentongzhiEntity notification : failedNotifications) {
            try {
                notificationService.retryNotification(notification.getId());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
