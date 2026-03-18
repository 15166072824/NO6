package com.cl.service;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.YishengyuyueEntity;

import java.util.List;

/**
 * 通知服务接口
 * 负责处理就诊通知的发送、重试等逻辑
 */
public interface NotificationService {

    /**
     * 预约审核通过后，立即创建并发送所有后续通知
     * @param yuyue 医生预约实体
     */
    void createAndSendNotifications(YishengyuyueEntity yuyue);

    /**
     * 发送单个通知
     * @param tongzhi 就诊通知实体
     * @return 发送是否成功
     */
    boolean sendNotification(JiuzhentongzhiEntity tongzhi);

    /**
     * 重试发送失败的通知
     * @param tongzhiId 通知ID
     * @return 发送是否成功
     */
    boolean retryNotification(Long tongzhiId);

    /**
     * 批量重试发送失败的通知
     * @param ids 通知ID列表
     * @return 成功重试的数量
     */
    int retryBatchNotifications(List<Long> ids);

    /**
     * 标记通知为已接收
     * @param tongzhiId 通知ID
     * @param status 接收状态（1：已接收，2：已读）
     */
    void markAsReceived(Long tongzhiId, String status);

    /**
     * 获取发送失败的通知列表
     * @return 发送失败的通知列表
     */
    List<JiuzhentongzhiEntity> getFailedNotifications();

    /**
     * 自动重试所有失败的通知（定时任务调用）
     */
    void autoRetryFailedNotifications();
}
