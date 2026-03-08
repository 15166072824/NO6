
package com.cl.service;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.YishengyuyueEntity;

import java.util.List;

public interface NotificationService {
    
    /**
     * 为预约创建所有通知
     * @param yuyue 预约信息
     */
    void createAllNotifications(YishengyuyueEntity yuyue);
    
    /**
     * 发送通知
     * @param tongzhi 通知信息
     * @return 是否发送成功
     */
    boolean sendNotification(JiuzhentongzhiEntity tongzhi);
    
    /**
     * 重试发送失败的通知
     */
    void retryFailedNotifications();
    
    /**
     * 获取所有失败的通知
     * @return 失败通知列表
     */
    List&lt;JiuzhentongzhiEntity&gt; getFailedNotifications();
    
    /**
     * 手动重试指定通知
     * @param id 通知ID
     * @return 是否成功
     */
    boolean retryNotification(Long id);
}
