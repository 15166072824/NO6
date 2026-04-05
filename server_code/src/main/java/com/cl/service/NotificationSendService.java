package com.cl.service;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.TongzhijiluEntity;

public interface NotificationSendService {
    
    boolean sendNotification(JiuzhentongzhiEntity notification);
    
    boolean retryNotification(Long recordId);
    
    TongzhijiluEntity createSendRecord(JiuzhentongzhiEntity notification, String status, String errorInfo);
}
