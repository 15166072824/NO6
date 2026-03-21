package com.cl.service;

import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.YishengyuyueEntity;

import java.util.Date;
import java.util.List;

/**
 * 通知服务接口
 */
public interface NotificationService {

    /**
     * 预约审核通过后发送所有后续通知
     * @param yuyue 预约信息
     */
    void sendAllNotificationsAfterApproval(YishengyuyueEntity yuyue);

    /**
     * 创建通知记录
     * @param yuyuebianhao 预约编号
     * @param yishengzhanghao 医生账号
     * @param zhanghao 用户账号
     * @param tongzhileixing 通知类型
     * @param tongzhineirong 通知内容
     * @param jihuafasongshijian 计划发送时间
     * @return 创建的通知记录
     */
    TongzhijiluEntity createNotificationRecord(String yuyuebianhao, String yishengzhanghao, String zhanghao,
                                                Integer tongzhileixing, String tongzhineirong, Date jihuafasongshijian);

    /**
     * 立即发送通知
     * @param record 通知记录
     * @return 是否发送成功
     */
    boolean sendNotificationImmediately(TongzhijiluEntity record);

    /**
     * 生成通知内容
     * @param tongzhileixing 通知类型
     * @param yuyue 预约信息
     * @return 通知内容
     */
    String generateNotificationContent(Integer tongzhileixing, YishengyuyueEntity yuyue);

    /**
     * 获取通知类型名称
     * @param tongzhileixing 通知类型
     * @return 类型名称
     */
    String getNotificationTypeName(Integer tongzhileixing);

    /**
     * 处理定时任务：发送待发送的通知
     */
    void processScheduledNotifications();

    /**
     * 处理定时任务：重试发送失败的通知
     */
    void processRetryNotifications();

    /**
     * 更新用户接收状态
     * @param id 通知记录ID
     * @param status 接收状态
     */
    void updateUserReceiveStatus(Long id, Integer status);

    /**
     * 获取用户的通知列表
     * @param zhanghao 用户账号
     * @return 通知列表
     */
    List<TongzhijiluEntity> getUserNotifications(String zhanghao);

}
