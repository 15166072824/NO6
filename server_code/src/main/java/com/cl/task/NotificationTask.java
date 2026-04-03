package com.cl.task;

import com.cl.entity.TongzhijiluEntity;
import com.cl.service.TongzhijiluService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 通知定时任务
 */
@Component
public class NotificationTask {

    @Autowired
    private TongzhijiluService tongzhijiluService;

    /**
     * 每分钟检查一次需要发送的提醒
     * 检查就诊前一天、就诊当天、就诊前一小时的提醒
     */
    @Scheduled(cron = "0 * * * * ?")
    public void checkAndSendReminders() {
        System.out.println("执行定时任务：检查并发送就诊提醒...");
        
        try {
            Calendar now = Calendar.getInstance();
            Date currentTime = now.getTime();
            
            // 获取所有待发送的通知
            List<TongzhijiluEntity> pendingNotifications = tongzhijiluService.selectList(
                new com.baomidou.mybatisplus.mapper.EntityWrapper<TongzhijiluEntity>()
                    .eq("fasongzhuangtai", 0)
            );
            
            for (TongzhijiluEntity notification : pendingNotifications) {
                if (shouldSendNotification(notification, currentTime)) {
                    tongzhijiluService.sendNotification(notification);
                }
            }
            
        } catch (Exception e) {
            System.err.println("定时发送提醒失败：" + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 判断是否应该发送通知
     */
    private boolean shouldSendNotification(TongzhijiluEntity notification, Date currentTime) {
        Date yuyueTime = notification.getYuyueshijian();
        if (yuyueTime == null) {
            return false;
        }
        
        Calendar yuyueCal = Calendar.getInstance();
        yuyueCal.setTime(yuyueTime);
        
        Calendar nowCal = Calendar.getInstance();
        nowCal.setTime(currentTime);
        
        int tongzhileixing = notification.getTongzhileixing();
        
        switch (tongzhileixing) {
            case 1: // 预约成功通知 - 立即发送
                return true;
                
            case 2: // 就诊前一天提醒
                // 计算就诊前一天
                yuyueCal.add(Calendar.DAY_OF_YEAR, -1);
                // 如果当前时间大于等于就诊前一天，则发送
                return nowCal.getTimeInMillis() >= yuyueCal.getTimeInMillis();
                
            case 3: // 就诊当天提醒
                // 就诊当天早上8点发送
                yuyueCal.set(Calendar.HOUR_OF_DAY, 8);
                yuyueCal.set(Calendar.MINUTE, 0);
                yuyueCal.set(Calendar.SECOND, 0);
                // 如果当前时间大于等于就诊当天8点，则发送
                return nowCal.getTimeInMillis() >= yuyueCal.getTimeInMillis();
                
            case 4: // 就诊前一小时提醒
                // 就诊前一小时
                yuyueCal.add(Calendar.HOUR_OF_DAY, -1);
                // 如果当前时间大于等于就诊前一小时，则发送
                return nowCal.getTimeInMillis() >= yuyueCal.getTimeInMillis();
                
            default:
                return false;
        }
    }

    /**
     * 每5分钟重试发送失败的通知
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void retryFailedNotifications() {
        System.out.println("执行定时任务：重试发送失败的通知...");
        
        try {
            tongzhijiluService.retryFailedNotifications();
        } catch (Exception e) {
            System.err.println("重试发送失败通知失败：" + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 每天凌晨清理过期通知记录（可选）
     */
    @Scheduled(cron = "0 0 0 * * ?")
    public void cleanupExpiredNotifications() {
        System.out.println("执行定时任务：清理过期通知记录...");
        // 这里可以添加清理逻辑，比如删除30天前的已发送成功通知
    }
}
