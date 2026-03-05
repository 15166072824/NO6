package com.cl.service;

import com.cl.entity.YishengyuyueEntity;

/**
 * 预约通知服务接口
 * 用于处理预约成功后的通知发送逻辑
 */
public interface AppointmentNotificationService {

    /**
     * 预约成功后创建所有后续提醒通知
     * 预约成功后立即发送所有后续提醒，而非分时段发送
     * 
     * @param yuyue 预约信息
     */
    void createAllNotifications(YishengyuyueEntity yuyue);

    /**
     * 发送通知
     * 
     * @param tongzhiId 通知记录ID
     * @return 是否发送成功
     */
    boolean sendNotification(Long tongzhiId);

    /**
     * 重试发送失败的通知
     * 
     * @param tongzhiId 通知记录ID
     * @return 是否重试成功
     */
    boolean retryNotification(Long tongzhiId);

    /**
     * 标记通知为已接收
     * 
     * @param tongzhiId 通知记录ID
     */
    void markAsReceived(Long tongzhiId);

    /**
     * 标记通知为已读
     * 
     * @param tongzhiId 通知记录ID
     */
    void markAsRead(Long tongzhiId);

    /**
     * 检查并发送待发送的通知
     * 用于定时任务调用
     */
    void checkAndSendPendingNotifications();

    /**
     * 重试所有发送失败的通知
     * 用于定时任务调用
     */
    void retryFailedNotifications();
}
