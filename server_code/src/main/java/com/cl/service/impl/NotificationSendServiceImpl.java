package com.cl.service.impl;

import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.service.NotificationSendService;
import com.cl.service.TongzhijiluService;
import org.springframework.beans.factory.annotation.Autowired;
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
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    @Override
    @Transactional
    public void sendAllNotificationsAfterAppointment(YishengyuyueEntity yuyue) {
        if (yuyue == null || yuyue.getYuyueshijian() == null) {
            return;
        }

        // 1. 立即发送预约成功通知
        TongzhijiluEntity successNotification = createNotificationRecord(yuyue, 1, null);
        sendNotificationImmediately(successNotification);

        // 2. 创建就诊前24小时提醒（设置提醒时间）
        Date appointmentTime = yuyue.getYuyueshijian();
        Calendar cal24 = Calendar.getInstance();
        cal24.setTime(appointmentTime);
        cal24.add(Calendar.HOUR, -24);
        Date reminder24Time = cal24.getTime();

        // 如果24小时前已经过了，立即发送
        if (reminder24Time.after(new Date())) {
            TongzhijiluEntity reminder24 = createNotificationRecord(yuyue, 2, reminder24Time);
            reminder24.setFasongzhuangtai(0); // 待发送
            tongzhijiluService.insert(reminder24);
        } else {
            // 立即发送24小时提醒
            TongzhijiluEntity reminder24 = createNotificationRecord(yuyue, 2, null);
            sendNotificationImmediately(reminder24);
        }

        // 3. 创建就诊前1小时提醒（设置提醒时间）
        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(appointmentTime);
        cal1.add(Calendar.HOUR, -1);
        Date reminder1Time = cal1.getTime();

        // 如果1小时前已经过了，立即发送
        if (reminder1Time.after(new Date())) {
            TongzhijiluEntity reminder1 = createNotificationRecord(yuyue, 3, reminder1Time);
            reminder1.setFasongzhuangtai(0); // 待发送
            tongzhijiluService.insert(reminder1);
        } else {
            // 立即发送1小时提醒
            TongzhijiluEntity reminder1 = createNotificationRecord(yuyue, 3, null);
            sendNotificationImmediately(reminder1);
        }
    }

    /**
     * 创建通知记录
     */
    private TongzhijiluEntity createNotificationRecord(YishengyuyueEntity yuyue, Integer type, Date reminderTime) {
        TongzhijiluEntity notification = new TongzhijiluEntity<>();
        notification.setYuyuebianhao(yuyue.getYuyuebianhao());
        notification.setYishengzhanghao(yuyue.getYishengzhanghao());
        notification.setZhanghao(yuyue.getZhanghao());
        notification.setTongzhileixing(type);
        notification.setTongzhineirong(generateNotificationContent(yuyue, type));
        notification.setFasongzhuangtai(0); // 待发送
        notification.setJieshouzhuangtai(0); // 未接收
        notification.setRetrycount(0);
        notification.setJihuajiuzhenshijian(yuyue.getYuyueshijian());
        notification.setTixingshijian(reminderTime);
        notification.setChulizhuangtai(0); // 未处理
        notification.setAddtime(new Date());
        return notification;
    }

    /**
     * 生成通知内容
     */
    private String generateNotificationContent(YishengyuyueEntity yuyue, Integer type) {
        StringBuilder content = new StringBuilder();
        String timeStr = yuyue.getYuyueshijian() != null ? DATE_FORMAT.format(yuyue.getYuyueshijian()) : "";

        switch (type) {
            case 1:
                content.append("【预约成功】您的预约已成功！\n");
                content.append("医生账号：").append(yuyue.getYishengzhanghao()).append("\n");
                content.append("就诊时间：").append(timeStr).append("\n");
                content.append("我们会提前发送提醒通知，请保持手机畅通。");
                break;
            case 2:
                content.append("【就诊提醒】您明天有就诊安排\n");
                content.append("医生账号：").append(yuyue.getYishengzhanghao()).append("\n");
                content.append("就诊时间：").append(timeStr).append("\n");
                content.append("请提前做好准备，准时就诊。");
                break;
            case 3:
                content.append("【即将就诊】您即将开始就诊\n");
                content.append("医生账号：").append(yuyue.getYishengzhanghao()).append("\n");
                content.append("就诊时间：").append(timeStr).append("\n");
                content.append("请尽快前往就诊地点。");
                break;
            case 4:
                content.append("【时间变更】您的就诊时间已变更\n");
                content.append("医生账号：").append(yuyue.getYishengzhanghao()).append("\n");
                content.append("新的就诊时间：").append(timeStr).append("\n");
                content.append("请留意新的就诊时间。");
                break;
            default:
                content.append("就诊通知");
        }
        return content.toString();
    }

    /**
     * 立即发送通知
     */
    private void sendNotificationImmediately(TongzhijiluEntity notification) {
        // 先保存记录
        tongzhijiluService.insert(notification);

        // 更新状态为发送中
        notification.setFasongzhuangtai(1);
        tongzhijiluService.updateById(notification);

        // 执行发送
        boolean success = doSend(notification);

        if (success) {
            notification.setFasongzhuangtai(2); // 发送成功
            notification.setFasongshijian(new Date());
        } else {
            notification.setFasongzhuangtai(3); // 发送失败
            notification.setShibaiyuanyin("发送失败，请检查用户联系方式");
            notification.setRetrycount(notification.getRetrycount() + 1);
        }

        tongzhijiluService.updateById(notification);
    }

    /**
     * 实际发送通知（模拟发送逻辑）
     */
    private boolean doSend(TongzhijiluEntity notification) {
        try {
            // 这里模拟发送通知的逻辑
            // 实际项目中可以集成短信API、推送服务等

            // 模拟发送延迟
            Thread.sleep(100);

            // 模拟发送成功率95%
            double random = Math.random();
            return random > 0.05;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean sendNotification(TongzhijiluEntity notification) {
        if (notification == null || notification.getId() == null) {
            return false;
        }

        // 更新状态为发送中
        notification.setFasongzhuangtai(1);
        tongzhijiluService.updateById(notification);

        // 执行发送
        boolean success = doSend(notification);

        if (success) {
            notification.setFasongzhuangtai(2); // 发送成功
            notification.setFasongshijian(new Date());
        } else {
            notification.setFasongzhuangtai(3); // 发送失败
            notification.setShibaiyuanyin("发送失败");
            notification.setRetrycount(notification.getRetrycount() + 1);
        }

        return tongzhijiluService.updateById(notification);
    }

    @Override
    public int batchSendNotifications(List<TongzhijiluEntity> notifications) {
        if (notifications == null || notifications.isEmpty()) {
            return 0;
        }

        int successCount = 0;
        for (TongzhijiluEntity notification : notifications) {
            if (sendNotification(notification)) {
                successCount++;
            }
        }
        return successCount;
    }

    @Override
    public boolean retryNotification(Long notificationId) {
        TongzhijiluEntity notification = tongzhijiluService.selectById(notificationId);
        if (notification == null) {
            return false;
        }

        // 检查重试次数
        if (notification.getRetrycount() >= MAX_RETRY_COUNT) {
            notification.setShibaiyuanyin("已达到最大重试次数");
            tongzhijiluService.updateById(notification);
            return false;
        }

        // 重置状态并重新发送
        notification.setFasongzhuangtai(0);
        notification.setShibaiyuanyin(null);
        return sendNotification(notification);
    }

    @Override
    public void checkAndSendPendingNotifications() {
        // 查询所有待发送的通知
        List<TongzhijiluEntity> pendingList = tongzhijiluService.selectList(
            new com.baomidou.mybatisplus.mapper.EntityWrapper<TongzhijiluEntity>()
                .eq("fasongzhuangtai", 0)
                .or()
                .eq("fasongzhuangtai", 3)
                .lt("retrycount", MAX_RETRY_COUNT)
        );

        Date now = new Date();
        for (TongzhijiluEntity notification : pendingList) {
            // 检查是否到达提醒时间
            if (notification.getTixingshijian() != null && notification.getTixingshijian().after(now)) {
                continue; // 还未到提醒时间
            }

            // 发送通知
            sendNotification(notification);
        }
    }

    @Override
    public TongzhijiluEntity sendAppointmentSuccessNotification(YishengyuyueEntity yuyue) {
        TongzhijiluEntity notification = createNotificationRecord(yuyue, 1, null);
        sendNotificationImmediately(notification);
        return notification;
    }

    @Override
    public TongzhijiluEntity send24HourReminder(YishengyuyueEntity yuyue) {
        TongzhijiluEntity notification = createNotificationRecord(yuyue, 2, null);
        sendNotificationImmediately(notification);
        return notification;
    }

    @Override
    public TongzhijiluEntity send1HourReminder(YishengyuyueEntity yuyue) {
        TongzhijiluEntity notification = createNotificationRecord(yuyue, 3, null);
        sendNotificationImmediately(notification);
        return notification;
    }

    @Override
    public void updateReceiveStatus(Long notificationId, boolean received) {
        TongzhijiluEntity notification = tongzhijiluService.selectById(notificationId);
        if (notification != null) {
            notification.setJieshouzhuangtai(received ? 1 : 0);
            if (received) {
                notification.setJieshoushijian(new Date());
            }
            tongzhijiluService.updateById(notification);
        }
    }

    @Override
    public String getNotificationTypeText(Integer type) {
        switch (type) {
            case 1:
                return "预约成功通知";
            case 2:
                return "就诊前24小时提醒";
            case 3:
                return "就诊前1小时提醒";
            case 4:
                return "就诊时间变更通知";
            default:
                return "未知类型";
        }
    }
}
