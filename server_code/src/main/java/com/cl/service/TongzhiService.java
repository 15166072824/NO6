package com.cl.service;

import com.cl.entity.YishengyuyueEntity;

/**
 * 通知服务接口
 * 用于处理就诊通知的发送
 */
public interface TongzhiService {
    
    /**
     * 预约审核通过后，立即发送所有后续提醒
     * @param yishengyuyue 预约信息
     */
    void sendAllNotifications(YishengyuyueEntity yishengyuyue);
    
    /**
     * 发送单条通知
     * @param tongzhijiluId 通知记录ID
     * @return 是否发送成功
     */
    boolean sendNotification(Long tongzhijiluId);
    
    /**
     * 重试发送失败的通知
     */
    void retryFailedNotifications();
}
