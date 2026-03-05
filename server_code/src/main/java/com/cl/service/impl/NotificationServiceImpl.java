package com.cl.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import com.cl.dao.JiuzhentongzhiDao;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.YonghuEntity;
import com.cl.service.YonghuService;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import java.util.List;
import java.util.Date;

@Service("notificationService")
public class NotificationServiceImpl {
    
    @Autowired
    private JiuzhentongzhiDao jiuzhentongzhiDao;
    @Autowired
    private YonghuService yonghuService;
    
    /**
     * 发送通知
     */
    public boolean sendNotification(JiuzhentongzhiEntity notification) {
        try {
            // 模拟发送通知的逻辑
            // 这里可以根据实际情况实现短信、邮件等通知方式
            System.out.println("发送通知：" + notification.getTongzhibeizhu() + " 到 " + notification.getShouji());
            
            // 模拟发送成功
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 处理通知发送
     */
    public void processNotification(JiuzhentongzhiEntity notification) {
        // 检查用户接收状态
        if (!checkUserStatus(notification)) {
            notification.setStatus(2); // 发送失败
            notification.setRetryCount(notification.getRetryCount() + 1);
            jiuzhentongzhiDao.updateById(notification);
            return;
        }
        
        // 发送通知
        boolean success = sendNotification(notification);
        
        // 更新通知状态
        if (success) {
            notification.setStatus(1); // 发送成功
        } else {
            notification.setStatus(2); // 发送失败
            notification.setRetryCount(notification.getRetryCount() + 1);
        }
        
        jiuzhentongzhiDao.updateById(notification);
    }
    
    /**
     * 检查用户接收状态
     */
    private boolean checkUserStatus(JiuzhentongzhiEntity notification) {
        try {
            // 检查用户是否存在
            EntityWrapper<YonghuEntity> wrapper = new EntityWrapper<>();
            wrapper.eq("zhanghao", notification.getZhanghao());
            YonghuEntity user = yonghuService.selectOne(wrapper);
            
            if (user == null) {
                System.out.println("用户不存在：" + notification.getZhanghao());
                return false;
            }
            
            // 检查手机号是否有效
            String phone = notification.getShouji();
            if (phone == null || phone.isEmpty() || phone.length() != 11) {
                System.out.println("手机号无效：" + phone);
                return false;
            }
            
            // 这里可以添加更多的用户状态检查逻辑
            // 例如，检查用户是否被禁用、是否设置了免打扰等
            
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 定时处理待发送的通知
     */
    @Scheduled(fixedRate = 60000) // 每分钟执行一次
    public void processPendingNotifications() {
        // 查询待发送的通知
        EntityWrapper<JiuzhentongzhiEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("status", 0);
        List<JiuzhentongzhiEntity> notifications = jiuzhentongzhiDao.selectList(wrapper);
        
        // 处理每个通知
        for (JiuzhentongzhiEntity notification : notifications) {
            processNotification(notification);
        }
        
        // 查询发送失败且重试次数小于3的通知
        EntityWrapper<JiuzhentongzhiEntity> retryWrapper = new EntityWrapper<>();
        retryWrapper.eq("status", 2).lt("retry_count", 3);
        List<JiuzhentongzhiEntity> retryNotifications = jiuzhentongzhiDao.selectList(retryWrapper);
        
        // 重试发送
        for (JiuzhentongzhiEntity notification : retryNotifications) {
            processNotification(notification);
        }
    }
}