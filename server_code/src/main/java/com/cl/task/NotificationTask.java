
package com.cl.task;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.service.JiuzhentongzhiService;
import com.cl.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
public class NotificationTask {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Autowired
    private NotificationService notificationService;

    /**
     * 每分钟检查一次需要发送的通知
     */
    @Scheduled(cron = "0 * * * * ?")
    public void sendScheduledNotifications() {
        EntityWrapper&lt;JiuzhentongzhiEntity&gt; wrapper = new EntityWrapper&lt;&gt;();
        wrapper.eq("tongzhizhuangtai", 0); // 待发送状态
        wrapper.le("tongzhishijian", new Date()); // 通知时间已到
        
        List&lt;JiuzhentongzhiEntity&gt; notifications = jiuzhentongzhiService.selectList(wrapper);
        
        for (JiuzhentongzhiEntity notification : notifications) {
            notificationService.sendNotification(notification);
        }
    }

    /**
     * 每5分钟重试一次失败的通知
     */
    @Scheduled(cron = "0 0/5 * * * ?")
    public void retryFailedNotifications() {
        notificationService.retryFailedNotifications();
    }
}
