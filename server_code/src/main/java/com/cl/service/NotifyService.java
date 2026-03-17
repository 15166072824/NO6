package com.cl.service;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.service.JiuzhentongzhiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Random;

@Service
public class NotifyService {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    // 发送通知
    public boolean sendNotification(JiuzhentongzhiEntity notification) {
        try {
            // 模拟发送通知的逻辑
            // 实际项目中这里应该调用短信、邮件等发送接口
            System.out.println("发送通知: " + notification.getTongzhibeizhu());
            
            // 模拟发送成功
            boolean sendSuccess = true;
            
            if (sendSuccess) {
                // 更新发送状态为成功
                notification.setFasongzhuangtai(1);
                notification.setShibaiyuanyin(null);
            } else {
                // 更新发送状态为失败
                notification.setFasongzhuangtai(2);
                notification.setShibaiyuanyin("发送失败");
                notification.setChongshicishu(notification.getChongshicishu() != null ? notification.getChongshicishu() + 1 : 1);
            }
            
            // 保存通知状态
            jiuzhentongzhiService.updateById(notification);
            return sendSuccess;
        } catch (Exception e) {
            // 记录发送失败
            notification.setFasongzhuangtai(2);
            notification.setShibaiyuanyin(e.getMessage());
            notification.setChongshicishu(notification.getChongshicishu() != null ? notification.getChongshicishu() + 1 : 1);
            jiuzhentongzhiService.updateById(notification);
            return false;
        }
    }

    // 重试发送失败的通知
    public void retryFailedNotifications() {
        // 查询所有发送失败且重试次数小于3的通知
        List<JiuzhentongzhiEntity> failedNotifications = jiuzhentongzhiService.selectList(
                new com.baomidou.mybatisplus.mapper.EntityWrapper<JiuzhentongzhiEntity>()
                        .eq("fasongzhuangtai", 2)
                        .lt("chongshicishu", 3)
        );
        
        for (JiuzhentongzhiEntity notification : failedNotifications) {
            sendNotification(notification);
        }
    }

    // 生成通知编号
    public String generateNotificationCode() {
        return "NT" + System.currentTimeMillis() + new Random().nextInt(1000);
    }
}
