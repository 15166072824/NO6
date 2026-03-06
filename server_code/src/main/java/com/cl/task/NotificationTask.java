package com.cl.task;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.service.JiuzhentongzhiService;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;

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
    private JiuzhentongzhiService jiuzhentongzhiService;
    
    // 发送状态常量
    public static final int SEND_STATUS_PENDING = 0;      // 待发送
    public static final int SEND_STATUS_SENDING = 1;      // 发送中
    public static final int SEND_STATUS_SUCCESS = 2;      // 发送成功
    public static final int SEND_STATUS_FAILED = 3;       // 发送失败
    
    /**
     * 每10秒检查一次待发送的通知
     * 检查通知时间已到且状态为待发送的通知，进行发送
     */
    @Scheduled(fixedRate = 10000)
    public void checkAndSendPendingNotifications() {
        System.out.println("【定时任务】开始检查待发送的通知...");
        
        Date now = new Date();
        
        // 查询通知时间已到且状态为待发送的通知
        Wrapper<JiuzhentongzhiEntity> wrapper = new EntityWrapper<JiuzhentongzhiEntity>();
        wrapper.eq("fasongzhuangtai", SEND_STATUS_PENDING);
        wrapper.le("tongzhishijian", now);  // 通知时间小于等于当前时间
        wrapper.orderBy("tongzhishijian", true);
        
        List<JiuzhentongzhiEntity> pendingList = jiuzhentongzhiService.selectList(wrapper);
        
        if (pendingList != null && !pendingList.isEmpty()) {
            System.out.println("【定时任务】发现 " + pendingList.size() + " 条待发送的通知");
            
            for (JiuzhentongzhiEntity notification : pendingList) {
                try {
                    System.out.println("【定时任务】正在发送通知 ID: " + notification.getId() + ", 类型: " + notification.getTongzhileixing());
                    boolean success = jiuzhentongzhiService.sendNotification(notification.getId());
                    if (success) {
                        System.out.println("【定时任务】通知发送成功 ID: " + notification.getId());
                    } else {
                        System.out.println("【定时任务】通知发送失败 ID: " + notification.getId());
                    }
                } catch (Exception e) {
                    System.err.println("【定时任务】发送通知异常 ID: " + notification.getId() + ", 错误: " + e.getMessage());
                }
            }
        } else {
            System.out.println("【定时任务】没有待发送的通知");
        }
        
        System.out.println("【定时任务】检查完成");
    }
    
    /**
     * 每10分钟检查一次发送失败的通知，自动重试
     * 重试次数小于3次的失败通知会自动重试
     */
    @Scheduled(cron = "0 */10 * * * ?")
    public void autoRetryFailedNotifications() {
        System.out.println("【定时任务】开始自动重试发送失败的通知...");
        
        // 查询发送失败且重试次数小于3次的通知
        Wrapper<JiuzhentongzhiEntity> wrapper = new EntityWrapper<JiuzhentongzhiEntity>();
        wrapper.eq("fasongzhuangtai", SEND_STATUS_FAILED);
        wrapper.lt("chongshicishu", 3);  // 重试次数小于3次
        wrapper.orderBy("chongshicishu", true);
        wrapper.last("LIMIT 10");  // 每次最多处理10条
        
        List<JiuzhentongzhiEntity> failedList = jiuzhentongzhiService.selectList(wrapper);
        
        if (failedList != null && !failedList.isEmpty()) {
            System.out.println("【定时任务】发现 " + failedList.size() + " 条可重试的失败通知");
            
            for (JiuzhentongzhiEntity notification : failedList) {
                try {
                    System.out.println("【定时任务】正在重试通知 ID: " + notification.getId() + ", 当前重试次数: " + notification.getChongshicishu());
                    boolean success = jiuzhentongzhiService.retryNotification(notification.getId());
                    if (success) {
                        System.out.println("【定时任务】通知重试成功 ID: " + notification.getId());
                    } else {
                        System.out.println("【定时任务】通知重试失败 ID: " + notification.getId());
                    }
                } catch (Exception e) {
                    System.err.println("【定时任务】重试通知异常 ID: " + notification.getId() + ", 错误: " + e.getMessage());
                }
            }
        } else {
            System.out.println("【定时任务】没有需要重试的失败通知");
        }
        
        System.out.println("【定时任务】自动重试完成");
    }
    
    /**
     * 每天凌晨2点清理超过30天的已发送成功通知记录
     * 保留最近30天的记录用于查询
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanOldNotifications() {
        System.out.println("【定时任务】开始清理旧的通知记录...");
        
        // 计算30天前的日期
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.add(java.util.Calendar.DAY_OF_YEAR, -30);
        Date thirtyDaysAgo = cal.getTime();
        
        // 删除30天前且已发送成功的通知
        Wrapper<JiuzhentongzhiEntity> wrapper = new EntityWrapper<JiuzhentongzhiEntity>();
        wrapper.eq("fasongzhuangtai", SEND_STATUS_SUCCESS);
        wrapper.lt("addtime", thirtyDaysAgo);
        
        boolean result = jiuzhentongzhiService.delete(wrapper);
        
        System.out.println("【定时任务】清理完成，删除30天前的已发送通知记录");
    }
}
