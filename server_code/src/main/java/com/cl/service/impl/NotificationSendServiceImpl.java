package com.cl.service.impl;

import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.service.NotificationSendService;
import com.cl.service.TongzhijiluService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 通知发送服务实现类
 */
@Service("notificationSendService")
public class NotificationSendServiceImpl implements NotificationSendService {

    @Autowired
    private TongzhijiluService tongzhijiluService;

    private static final int MAX_RETRY_COUNT = 3;
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @Override
    @Transactional
    public void sendAllNotificationsAfterAppointment(YishengyuyueEntity yuyue) {
        // 预约成功后立即创建所有通知记录
        // 1. 预约成功通知 - 立即发送
        TongzhijiluEntity successNotification = createAppointmentSuccessNotification(yuyue);
        tongzhijiluService.insert(successNotification);
        sendNotification(successNotification);

        // 2. 24小时前提醒
        TongzhijiluEntity reminder24h = create24HourReminder(yuyue);
        tongzhijiluService.insert(reminder24h);
        // 如果24小时内就诊，立即发送
        if (shouldSendImmediately(reminder24h.getJihuafasongshijian())) {
            sendNotification(reminder24h);
        }

        // 3. 1小时前提醒
        TongzhijiluEntity reminder1h = create1HourReminder(yuyue);
        tongzhijiluService.insert(reminder1h);
        // 如果1小时内就诊，立即发送
        if (shouldSendImmediately(reminder1h.getJihuafasongshijian())) {
            sendNotification(reminder1h);
        }
    }

    /**
     * 判断是否应该立即发送（计划发送时间已过或在未来30分钟内）
     */
    private boolean shouldSendImmediately(Date planTime) {
        if (planTime == null) return true;
        Date now = new Date();
        // 如果计划发送时间已过，立即发送
        if (planTime.before(now)) return true;
        // 如果计划发送时间在30分钟内，也立即发送
        Calendar cal = Calendar.getInstance();
        cal.setTime(now);
        cal.add(Calendar.MINUTE, 30);
        return planTime.before(cal.getTime());
    }

    @Override
    @Async
    public boolean sendNotification(TongzhijiluEntity notification) {
        try {
            // 模拟发送通知（实际项目中这里可以调用短信接口、推送服务等）
            boolean sendSuccess = doSend(notification);
            
            if (sendSuccess) {
                notification.setFasongzhuangtai(1); // 发送成功
                notification.setFasongshijian(new Date());
                notification.setShibaiyuanyin(null);
            } else {
                handleSendFailure(notification, "发送服务返回失败");
            }
            
            tongzhijiluService.updateById(notification);
            return sendSuccess;
        } catch (Exception e) {
            handleSendFailure(notification, e.getMessage());
            tongzhijiluService.updateById(notification);
            return false;
        }
    }

    /**
     * 实际发送通知的方法（模拟）
     */
    private boolean doSend(TongzhijiluEntity notification) {
        // 这里可以实现实际的发送逻辑，如：
        // 1. 调用短信API发送短信
        // 2. 调用推送服务发送APP推送
        // 3. 发送站内信
        // 4. 发送邮件
        
        // 模拟发送成功（实际项目中根据发送结果返回）
        System.out.println("发送通知: " + notification.getTongzhineirong());
        return true;
    }

    /**
     * 处理发送失败
     */
    private void handleSendFailure(TongzhijiluEntity notification, String errorMsg) {
        int retryCount = notification.getChongshicishu() == null ? 0 : notification.getChongshicishu();
        notification.setChongshicishu(retryCount + 1);
        notification.setShibaiyuanyin(errorMsg);
        
        if (notification.getChongshicishu() >= MAX_RETRY_COUNT) {
            notification.setFasongzhuangtai(2); // 发送失败
        } else {
            notification.setFasongzhuangtai(0); // 保持待发送状态，等待重试
        }
    }

    @Override
    @Async
    public void batchSendNotifications(List<TongzhijiluEntity> notifications) {
        for (TongzhijiluEntity notification : notifications) {
            sendNotification(notification);
        }
    }

    @Override
    @Scheduled(fixedRate = 60000) // 每分钟执行一次
    public void retryFailedNotifications() {
        // 查询需要重试的通知（发送失败且重试次数未超限）
        List<TongzhijiluEntity> retryList = tongzhijiluService.selectRetryList(MAX_RETRY_COUNT);
        
        for (TongzhijiluEntity notification : retryList) {
            if (notification.getFasongzhuangtai() == 2) { // 发送失败
                // 重置为待发送状态
                notification.setFasongzhuangtai(0);
                tongzhijiluService.updateById(notification);
            }
            // 尝试发送
            sendNotification(notification);
        }
    }

    @Override
    @Scheduled(fixedRate = 60000) // 每分钟执行一次
    public void checkAndSendPendingNotifications() {
        // 查询待发送的通知
        List<TongzhijiluEntity> pendingList = tongzhijiluService.selectPendingList();
        Date now = new Date();
        
        for (TongzhijiluEntity notification : pendingList) {
            // 检查是否到达发送时间
            if (notification.getJihuafasongshijian() == null || 
                notification.getJihuafasongshijian().before(now)) {
                sendNotification(notification);
            }
        }
    }

    @Override
    public TongzhijiluEntity createAppointmentSuccessNotification(YishengyuyueEntity yuyue) {
        TongzhijiluEntity notification = new TongzhijiluEntity();
        notification.setYuyuebianhao(yuyue.getYuyuebianhao());
        notification.setYishengzhanghao(yuyue.getYishengzhanghao());
        notification.setZhanghao(yuyue.getZhanghao());
        notification.setTongzhileixing(1);
        notification.setTongzhineirong(String.format(
            "预约成功！您已成功预约%s医生，就诊时间为：%s。请提前做好准备，准时就诊。",
            yuyue.getYishengzhanghao(),
            DATE_FORMAT.format(yuyue.getYuyueshijian())
        ));
        notification.setFasongzhuangtai(0); // 待发送
        notification.setJieshouzhuangtai(0); // 未接收
        notification.setChongshicishu(0);
        notification.setJihuafasongshijian(new Date()); // 立即发送
        return notification;
    }

    @Override
    public TongzhijiluEntity create24HourReminder(YishengyuyueEntity yuyue) {
        TongzhijiluEntity notification = new TongzhijiluEntity();
        notification.setYuyuebianhao(yuyue.getYuyuebianhao());
        notification.setYishengzhanghao(yuyue.getYishengzhanghao());
        notification.setZhanghao(yuyue.getZhanghao());
        notification.setTongzhileixing(2);
        notification.setTongzhineirong(String.format(
            "就诊提醒：您预约的%s医生将在24小时后（%s）为您就诊，请提前做好准备。",
            yuyue.getYishengzhanghao(),
            DATE_FORMAT.format(yuyue.getYuyueshijian())
        ));
        notification.setFasongzhuangtai(0);
        notification.setJieshouzhuangtai(0);
        notification.setChongshicishu(0);
        
        // 计算24小时前的时间
        Calendar cal = Calendar.getInstance();
        cal.setTime(yuyue.getYuyueshijian());
        cal.add(Calendar.HOUR, -24);
        notification.setJihuafasongshijian(cal.getTime());
        
        return notification;
    }

    @Override
    public TongzhijiluEntity create1HourReminder(YishengyuyueEntity yuyue) {
        TongzhijiluEntity notification = new TongzhijiluEntity();
        notification.setYuyuebianhao(yuyue.getYuyuebianhao());
        notification.setYishengzhanghao(yuyue.getYishengzhanghao());
        notification.setZhanghao(yuyue.getZhanghao());
        notification.setTongzhileixing(3);
        notification.setTongzhineirong(String.format(
            "即将就诊：您预约的%s医生将在1小时后（%s）为您就诊，请立即前往医院。",
            yuyue.getYishengzhanghao(),
            DATE_FORMAT.format(yuyue.getYuyueshijian())
        ));
        notification.setFasongzhuangtai(0);
        notification.setJieshouzhuangtai(0);
        notification.setChongshicishu(0);
        
        // 计算1小时前的时间
        Calendar cal = Calendar.getInstance();
        cal.setTime(yuyue.getYuyueshijian());
        cal.add(Calendar.HOUR, -1);
        notification.setJihuafasongshijian(cal.getTime());
        
        return notification;
    }
}
