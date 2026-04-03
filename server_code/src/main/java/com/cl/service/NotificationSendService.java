package com.cl.service;

import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.YishengyuyueEntity;
import java.util.List;

/**
 * 通知发送服务接口
 */
public interface NotificationSendService {

    /**
     * 预约成功后发送所有后续提醒
     * @param yuyue 预约信息
     */
    void sendAllNotificationsAfterAppointment(YishengyuyueEntity yuyue);

    /**
     * 发送单条通知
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
     * 创建预约成功通知
     * @param yuyue 预约信息
     * @return 通知记录
     */
    TongzhijiluEntity createAppointmentSuccessNotification(YishengyuyueEntity yuyue);

    /**
     * 创建24小时前提醒
     * @param yuyue 预约信息
     * @return 通知记录
     */
    TongzhijiluEntity create24HourReminder(YishengyuyueEntity yuyue);

    /**
     * 创建1小时前提醒
     * @param yuyue 预约信息
     * @return 通知记录
     */
    TongzhijiluEntity create1HourReminder(YishengyuyueEntity yuyue);

    /**
     * 检查并发送待发送的通知
     */
    void checkAndSendPendingNotifications();
}
