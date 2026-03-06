package com.cl.task;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.TongzhijiluEntity;
import com.cl.service.TongzhijiluService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * 通知定时任务
 * 定时检查并发送待发送的通知
 */
@Component
public class NotificationTask {

    @Autowired
    private TongzhijiluService tongzhijiluService;

    /**
     * 每分钟检查一次待发送的通知
     * 检查计划通知时间已到但未发送的通知
     */
    @Scheduled(cron = "0 * * * * ?")
    public void checkAndSendPendingNotifications() {
        // 查询计划通知时间已到且未发送的通知
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<>();
        ew.eq("fasongzhuangtai", 0); // 待发送
        ew.le("jihuatongzhishijian", new Date()); // 计划时间已到
        
        List<TongzhijiluEntity> pendingList = tongzhijiluService.selectList(ew);
        
        for (TongzhijiluEntity notification : pendingList) {
            // 重试发送
            tongzhijiluService.retrySendNotification(notification.getId());
        }
    }

    /**
     * 每5分钟检查一次发送失败的通知，自动重试
     * 重试次数小于3次的失败通知
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void retryFailedNotifications() {
        // 查询发送失败且重试次数小于3次的通知
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<>();
        ew.eq("fasongzhuangtai", 2); // 发送失败
        ew.lt("chongshicishu", 3); // 重试次数小于3次
        
        List<TongzhijiluEntity> failedList = tongzhijiluService.selectList(ew);
        
        for (TongzhijiluEntity notification : failedList) {
            // 重试发送
            tongzhijiluService.retrySendNotification(notification.getId());
        }
    }
}
