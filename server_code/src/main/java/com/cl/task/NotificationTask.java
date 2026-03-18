package com.cl.task;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.cl.entity.TongzhijiluEntity;
import com.cl.service.TongzhijiluService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * 通知发送定时任务
 * 定时检查并发送待发送的通知
 */
@Component
public class NotificationTask {

    @Autowired
    private TongzhijiluService tongzhijiluService;

    /**
     * 每分钟检查一次待发送的通知
     * 检查计划发送时间已到的通知并发送
     */
    @Scheduled(cron = "0 * * * * ?")
    public void checkAndSendNotifications() {
        // 查询待发送且计划发送时间已到的通知
        Wrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("fasongzhuangtai", 0); // 待发送状态
        wrapper.le("jihuafasongshijian", new Date()); // 计划发送时间小于等于当前时间
        
        List<TongzhijiluEntity> pendingNotifications = tongzhijiluService.selectList(wrapper);
        
        for (TongzhijiluEntity notification : pendingNotifications) {
            sendNotification(notification);
        }
    }
    
    /**
     * 每5分钟检查一次发送失败的通知，自动重试（最多重试3次）
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void retryFailedNotifications() {
        // 查询发送失败且重试次数小于3次的通知
        Wrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("fasongzhuangtai", 2); // 发送失败状态
        wrapper.lt("chongshicishu", 3); // 重试次数小于3次
        
        List<TongzhijiluEntity> failedNotifications = tongzhijiluService.selectList(wrapper);
        
        for (TongzhijiluEntity notification : failedNotifications) {
            // 增加重试次数
            notification.setChongshicishu(notification.getChongshicishu() + 1);
            
            // 尝试重新发送
            boolean success = doSendNotification(notification);
            
            if (success) {
                notification.setFasongzhuangtai(1); // 发送成功
                notification.setShijifasongshijian(new Date());
                notification.setShibaiyuanyin(null);
            } else {
                notification.setFasongzhuangtai(2); // 发送失败
                notification.setShibaiyuanyin("自动重试失败");
            }
            
            tongzhijiluService.updateById(notification);
        }
    }
    
    /**
     * 发送单条通知
     */
    private void sendNotification(TongzhijiluEntity notification) {
        boolean success = doSendNotification(notification);
        
        if (success) {
            notification.setFasongzhuangtai(1); // 发送成功
            notification.setShijifasongshijian(new Date());
        } else {
            notification.setFasongzhuangtai(2); // 发送失败
            notification.setShibaiyuanyin("发送失败");
        }
        
        tongzhijiluService.updateById(notification);
    }
    
    /**
     * 实际发送通知的逻辑
     * 这里可以集成短信网关、邮件服务或推送服务
     */
    private boolean doSendNotification(TongzhijiluEntity notification) {
        try {
            // 实际项目中这里调用短信网关、邮件服务或推送服务
            // 例如：发送短信、推送APP通知、发送邮件等
            
            String content = notification.getTongzhineirong();
            String zhanghao = notification.getZhanghao();
            
            // 模拟发送逻辑
            // 实际项目中替换为真实的短信/邮件/推送发送代码
            System.out.println("发送通知给用户：" + zhanghao);
            System.out.println("通知内容：" + content);
            
            // 返回true表示发送成功
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
