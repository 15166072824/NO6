package com.cl.service;

import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.YishengyuyueEntity;
import java.util.List;

/**
 * 通知发送服务接口
 */
public interface NotificationSendService {

    /**
     * 预约成功后立即发送所有后续提醒通知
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
     * @return 成功发送的数量
     */
    int batchSendNotifications(List<TongzhijiluEntity> notifications);

    /**
     * 重试发送失败的通知
     * @param notificationId 通知记录ID
     * @return 是否重试成功
     */
    boolean retryNotification(Long notificationId);

    /**
     * 检查并发送待发送的通知（定时任务调用）
     */
    void checkAndSendPendingNotifications();

    /**
     * 发送预约成功通知
     * @param yuyue 预约信息
     * @return 通知记录
     */
    TongzhijiluEntity sendAppointmentSuccessNotification(YishengyuyueEntity yuyue);

    /**
     * 发送就诊前24小时提醒
     * @param yuyue 预约信息
     * @return 通知记录
     */
    TongzhijiluEntity send24HourReminder(YishengyuyueEntity yuyue);

    /**
     * 发送就诊前1小时提醒
     * @param yuyue 预约信息
     * @return 通知记录
     */
    TongzhijiluEntity send1HourReminder(YishengyuyueEntity yuyue);

    /**
     * 更新用户接收状态
     * @param notificationId 通知ID
     * @param received 是否已接收
     */
    void updateReceiveStatus(Long notificationId, boolean received);

    /**
     * 获取通知类型文本
     * @param type 通知类型
     * @return 类型文本
     */
    String getNotificationTypeText(Integer type);

}
