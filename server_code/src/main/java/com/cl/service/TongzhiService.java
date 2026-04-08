package com.cl.service;

import com.cl.entity.YishengyuyueEntity;
import com.cl.entity.TongzhijiluEntity;
import java.util.List;

/**
 * 通知服务接口
 * 负责处理就诊通知的发送、重试等功能
 */
public interface TongzhiService {

    /**
     * 通知类型常量
     */
    int TONGZHI_TYPE_YUYUE_SUCCESS = 1;      // 预约成功通知
    int TONGZHI_TYPE_24H_REMIND = 2;         // 就诊前24小时提醒
    int TONGZHI_TYPE_1H_REMIND = 3;          // 就诊前1小时提醒
    int TONGZHI_TYPE_15MIN_REMIND = 4;       // 就诊前15分钟提醒

    /**
     * 发送状态常量
     */
    int FASONG_STATUS_PENDING = 0;           // 待发送
    int FASONG_STATUS_SUCCESS = 1;           // 发送成功
    int FASONG_STATUS_FAILED = 2;            // 发送失败

    /**
     * 接收状态常量
     */
    int JIESHOU_STATUS_UNRECEIVED = 0;       // 未接收
    int JIESHOU_STATUS_RECEIVED = 1;         // 已接收
    int JIESHOU_STATUS_READ = 2;             // 已读

    /**
     * 处理状态常量
     */
    int CHULI_STATUS_UNPROCESSED = 0;        // 未处理
    int CHULI_STATUS_PROCESSING = 1;         // 处理中
    int CHULI_STATUS_PROCESSED = 2;          // 已处理

    /**
     * 最大重试次数
     */
    int MAX_RETRY_COUNT = 3;

    /**
     * 预约成功后立即创建并发送所有后续通知
     * @param yuyue 预约信息
     */
    void createAndSendAllNotifications(YishengyuyueEntity yuyue);

    /**
     * 发送单条通知
     * @param tongzhi 通知记录
     * @return 是否发送成功
     */
    boolean sendNotification(TongzhijiluEntity tongzhi);

    /**
     * 重试发送失败的通知
     */
    void retryFailedNotifications();

    /**
     * 更新用户接收状态
     * @param id 通知记录ID
     * @param status 接收状态
     */
    void updateReceiveStatus(Long id, Integer status);

    /**
     * 标记通知为已读
     * @param id 通知记录ID
     */
    void markAsRead(Long id);

    /**
     * 获取用户的所有通知
     * @param zhanghao 用户账号
     * @return 通知列表
     */
    List<TongzhijiluEntity> getUserNotifications(String zhanghao);

    /**
     * 获取用户的未读通知数量
     * @param zhanghao 用户账号
     * @return 未读通知数量
     */
    int getUnreadCount(String zhanghao);

    /**
     * 生成通知内容
     * @param tongzhileixing 通知类型
     * @param yuyue 预约信息
     * @return 通知内容
     */
    String generateNotificationContent(Integer tongzhileixing, YishengyuyueEntity yuyue);

    /**
     * 计算计划发送时间
     * @param tongzhileixing 通知类型
     * @param jiuzhenshijian 就诊时间
     * @return 计划发送时间
     */
    java.util.Date calculateSendTime(Integer tongzhileixing, java.util.Date jiuzhenshijian);
}
