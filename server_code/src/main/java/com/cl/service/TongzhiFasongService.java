package com.cl.service;

import com.cl.entity.JiuzhentongzhiEntity;

/**
 * 通知发送服务接口
 * 负责处理所有通知的发送、重试和状态管理
 */
public interface TongzhiFasongService {

    /**
     * 预约成功后创建并发送所有后续通知
     * 在预约审核通过后立即调用
     * @param yuyueId 预约ID
     */
    void createAndSendAllNotifications(Long yuyueId);

    /**
     * 发送单个通知
     * @param tongzhi 通知实体
     */
    void sendNotification(JiuzhentongzhiEntity tongzhi);

    /**
     * 定时重试失败的通知
     */
    void retryFailedNotifications();

    /**
     * 手动重试单个通知
     * @param notificationId 通知ID
     * @return 是否成功触发重试
     */
    boolean retrySingleNotification(Long notificationId);

    /**
     * 标记通知已接收
     * @param notificationId 通知ID
     * @return 是否成功标记
     */
    boolean markAsReceived(Long notificationId);
}
