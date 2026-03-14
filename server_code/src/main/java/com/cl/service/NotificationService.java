package com.cl.service;

import java.util.Date;

public interface NotificationService {
    void sendAppointmentSuccessNotification(String yuyueId, String yishengZhanghao, String yishengDianhua, String yonghuZhanghao, String yonghuShouji, Date jiuzhenShijian);
    
    void sendReminderNotification(String notificationId, String type, String phone, String name, String content);
    
    void processScheduledNotifications();
    
    void retryFailedNotifications();
}
