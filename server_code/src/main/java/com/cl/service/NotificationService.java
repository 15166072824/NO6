package com.cl.service;

import com.cl.entity.YishengyuyueEntity;
import com.cl.entity.TongzhijiluEntity;

import java.util.Date;
import java.util.List;

/**
 * 通知服务接口
 * 负责处理预约相关的所有通知逻辑
 */
public interface NotificationService {

    /**
     * 预约审核通过后，立即创建所有后续提醒通知
     * @param yuyue 预约信息
     */
    void createAppointmentNotifications(YishengyuyueEntity yuyue);

    /**
     * 发送通知
     * @param notification 通知记录
     * @return 是否发送成功
     */
    boolean sendNotification(TongzhijiluEntity notification);

    /**
     * 批量发送通知
     * @param notifications 通知列表
     */
    void batchSendNotifications(List<TongzhijiluEntity> notifications);

    /**
     * 重试发送失败的通知
     */
    void retryFailedNotifications();

    /**
     * 检查并发送待发送的通知（定时任务调用）
     */
    void checkAndSendPendingNotifications();

    /**
     * 生成预约成功通知内容
     */
    String generateAppointmentSuccessContent(YishengyuyueEntity yuyue);

    /**
     * 生成就诊提醒内容
     */
    String generateReminderContent(YishengyuyueEntity yuyue, int reminderType, Date reminderTime);

    /**
     * 标记通知为已接收
     * @param notificationId 通知ID
     * @return 是否成功
     */
    boolean markNotificationAsReceived(Long notificationId);

    /**
     * 标记通知为已读
     * @param notificationId 通知ID
     * @return 是否成功
     */
    boolean markNotificationAsRead(Long notificationId);

    /**
     * 获取用户的通知列表
     * @param zhanghao 用户账号
     * @return 通知列表
     */
    List<TongzhijiluEntity> getUserNotifications(String zhanghao);

    /**
     * 获取用户的未读通知数量
     * @param zhanghao 用户账号
     * @return 未读数量
     */
    int getUnreadNotificationCount(String zhanghao);
}
