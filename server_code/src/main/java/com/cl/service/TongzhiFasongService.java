package com.cl.service;

import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.YishengyuyueEntity;

import java.util.List;

/**
 * 通知发送服务接口
 * 负责处理所有通知相关的业务逻辑
 */
public interface TongzhiFasongService {

    /**
     * 预约审核通过后，立即创建并发送所有后续通知
     * 包括：预约成功通知、就诊前24小时提醒、就诊前1小时提醒、就诊当天提醒
     *
     * @param yuyue 预约实体
     */
    void createAndSendAllNotifications(YishengyuyueEntity yuyue);

    /**
     * 发送单个通知
     *
     * @param tongzhijilu 通知记录
     * @return 是否发送成功
     */
    boolean sendNotification(TongzhijiluEntity tongzhijilu);

    /**
     * 重试发送失败的通知
     *
     * @param id 通知记录ID
     * @return 是否重试成功
     */
    boolean retryFailedNotification(Long id);

    /**
     * 批量重试发送失败的通知
     *
     * @param ids 通知记录ID列表
     * @return 重试结果
     */
    int retryFailedNotifications(List<Long> ids);

    /**
     * 获取发送失败的通知列表
     *
     * @return 失败的通知列表
     */
    List<TongzhijiluEntity> getFailedNotifications();

    /**
     * 自动重试所有失败的通知（定时任务调用）
     */
    void autoRetryFailedNotifications();

    /**
     * 生成通知内容
     *
     * @param tongzhileixing 通知类型
     * @param yuyue 预约信息
     * @return 通知内容
     */
    String generateNotificationContent(int tongzhileixing, YishengyuyueEntity yuyue);

    /**
     * 通知类型名称
     *
     * @param tongzhileixing 通知类型
     * @return 类型名称
     */
    String getNotificationTypeName(int tongzhileixing);
}
