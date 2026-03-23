package com.cl.service;

import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.entity.YishengEntity;
import com.cl.entity.YonghuEntity;

import java.util.List;

/**
 * 通知服务接口
 * 负责处理所有与通知相关的业务逻辑
 */
public interface NotificationService {
    
    /**
     * 预约审核通过后立即发送所有后续提醒
     * 包括：预约成功通知、就诊前一天提醒、就诊当天提醒
     * @param yuyue 预约信息
     */
    void sendAllNotificationsAfterApproval(YishengyuyueEntity yuyue);
    
    /**
     * 发送单条通知
     * @param tongzhijilu 通知记录
     * @return 是否发送成功
     */
    boolean sendNotification(TongzhijiluEntity tongzhijilu);
    
    /**
     * 重试发送失败的通知
     */
    void retryFailedNotifications();
    
    /**
     * 标记用户接收通知
     * @param tongzhiId 通知ID
     * @param zhanghao 用户账号
     */
    void markAsReceived(Long tongzhiId, String zhanghao);
    
    /**
     * 标记用户已读通知
     * @param tongzhiId 通知ID
     * @param zhanghao 用户账号
     */
    void markAsRead(Long tongzhiId, String zhanghao);
    
    /**
     * 获取用户的未读通知列表
     * @param zhanghao 用户账号
     * @return 通知列表
     */
    List<TongzhijiluEntity> getUnreadNotifications(String zhanghao);
    
    /**
     * 获取通知发送状态统计
     */
    java.util.Map<String, Object> getNotificationStats();
}
