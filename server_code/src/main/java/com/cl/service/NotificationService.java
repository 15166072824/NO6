package com.cl.service;

import com.cl.entity.JiuzhentongzhiEntity;

public interface NotificationService {
    
    void sendNotification(JiuzhentongzhiEntity notification);
    
    void retryNotification(JiuzhentongzhiEntity notification);
    
    void createNotificationsForAppointment(Long appointmentId);
}
