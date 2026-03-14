package com.cl.service;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.IService;
import com.cl.utils.PageUtils;
import com.cl.entity.NotificationLogEntity;
import java.util.List;
import java.util.Map;
import java.util.Date;
import org.apache.ibatis.annotations.Param;
import com.cl.entity.view.NotificationLogView;

public interface NotificationLogService extends IService<NotificationLogEntity> {
    PageUtils queryPage(Map<String, Object> params);
    
    List<NotificationLogView> selectListView(Wrapper<NotificationLogEntity> wrapper);

    NotificationLogEntity selectView(@Param("ew") Wrapper<NotificationLogEntity> wrapper);
    
    PageUtils queryPage(Map<String, Object> params, Wrapper<NotificationLogEntity> wrapper);
    
    void saveNotificationLog(String notificationId, String type, String account, String phone, String name, String content, Date scheduledTime);
    
    void updateNotificationStatus(String notificationId, boolean success, String failReason);
    
    List<NotificationLogEntity> getFailedNotificationsNeedRetry();
    
    void markAsPermanentFailure(String notificationId, String reason);
}
