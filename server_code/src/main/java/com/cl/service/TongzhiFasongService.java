package com.cl.service;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.entity.YishengEntity;
import com.cl.entity.YonghuEntity;

import java.util.Date;
import java.util.List;

/**
 * 通知发送服务接口
 */
public interface TongzhiFasongService {

    /**
     * 预约成功后创建所有通知记录
     * @param yuyue 预约信息
     */
    void createAllNotifications(YishengyuyueEntity yuyue);

    /**
     * 发送通知
     * @param tongzhijilu 通知记录
     * @return 是否发送成功
     */
    boolean sendNotification(TongzhijiluEntity tongzhijilu);

    /**
     * 处理待发送的通知
     */
    void processPendingNotifications();

    /**
     * 重试发送失败的通知
     */
    void retryFailedNotifications();

    /**
     * 生成通知内容
     * @param tongzhileixing 通知类型（1：预约成功 2：前一天提醒 3：当天提醒）
     * @param yuyue 预约信息
     * @param yisheng 医生信息
     * @param yonghu 用户信息
     * @return 通知内容
     */
    String generateNotificationContent(Integer tongzhileixing, YishengyuyueEntity yuyue, YishengEntity yisheng, YonghuEntity yonghu);

    /**
     * 创建就诊通知记录
     * @param tongzhijilu 通知记录
     */
    void createJiuzhenTongzhi(TongzhijiluEntity tongzhijilu);
}
