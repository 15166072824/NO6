package com.cl.service.impl;

import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.service.NotificationService;
import com.cl.service.TongzhijiluService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 通知服务实现类
 */
@Service("notificationService")
public class NotificationServiceImpl implements NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationServiceImpl.class);

    @Autowired
    private TongzhijiluService tongzhijiluService;

    // 最大重试次数
    private static final int MAX_RETRY_COUNT = 3;
    // 通知类型常量
    private static final int TYPE_APPOINTMENT_SUCCESS = 1;
    private static final int TYPE_REMINDER_24H = 2;
    private static final int TYPE_REMINDER_1H = 3;
    private static final int TYPE_REMINDER_15MIN = 4;

    @Override
    @Transactional
    public void createAppointmentNotifications(YishengyuyueEntity yuyue) {
        if (yuyue == null || yuyue.getYuyueshijian() == null) {
            logger.error("预约信息为空或预约时间为空，无法创建通知");
            return;
        }

        Date appointmentTime = yuyue.getYuyueshijian();
        Date now = new Date();
        List<TongzhijiluEntity> notifications = new ArrayList<>();

        // 1. 预约成功通知 - 立即发送
        TongzhijiluEntity successNotification = createNotification(
                yuyue,
                TYPE_APPOINTMENT_SUCCESS,
                generateAppointmentSuccessContent(yuyue),
                now
        );
        notifications.add(successNotification);

        // 2. 就诊前24小时提醒
        Date reminder24h = calculateReminderTime(appointmentTime, -24);
        if (reminder24h.after(now)) {
            TongzhijiluEntity notification24h = createNotification(
                    yuyue,
                    TYPE_REMINDER_24H,
                    generateReminderContent(yuyue, TYPE_REMINDER_24H, reminder24h),
                    reminder24h
            );
            notifications.add(notification24h);
        }

        // 3. 就诊前1小时提醒
        Date reminder1h = calculateReminderTime(appointmentTime, -1);
        if (reminder1h.after(now)) {
            TongzhijiluEntity notification1h = createNotification(
                    yuyue,
                    TYPE_REMINDER_1H,
                    generateReminderContent(yuyue, TYPE_REMINDER_1H, reminder1h),
                    reminder1h
            );
            notifications.add(notification1h);
        }

        // 4. 就诊前15分钟提醒
        Date reminder15min = calculateReminderTime(appointmentTime, 0, -15);
        if (reminder15min.after(now)) {
            TongzhijiluEntity notification15min = createNotification(
                    yuyue,
                    TYPE_REMINDER_15MIN,
                    generateReminderContent(yuyue, TYPE_REMINDER_15MIN, reminder15min),
                    reminder15min
            );
            notifications.add(notification15min);
        }

        // 保存所有通知记录到数据库
        for (TongzhijiluEntity notification : notifications) {
            tongzhijiluService.insert(notification);
            logger.info("创建通知记录成功: 预约编号={}, 通知类型={}, 计划发送时间={}",
                    notification.getYuyuebianhao(),
                    notification.getTongzhileixing(),
                    notification.getJihuafasongshijian());
        }

        // 立即发送预约成功通知
        sendNotification(successNotification);

        logger.info("预约审核通过，已创建 {} 条通知记录", notifications.size());
    }

    /**
     * 创建通知实体
     */
    private TongzhijiluEntity createNotification(YishengyuyueEntity yuyue, int type, String content, Date planSendTime) {
        TongzhijiluEntity notification = new TongzhijiluEntity();
        notification.setYuyuebianhao(yuyue.getYuyuebianhao());
        notification.setYishengzhanghao(yuyue.getYishengzhanghao());
        notification.setZhanghao(yuyue.getZhanghao());
        notification.setTongzhileixing(type);
        notification.setTongzhineirong(content);
        notification.setFasongzhuangtai(0); // 待发送
        notification.setJieshouzhuangtai(0); // 未接收
        notification.setChongshicishu(0);
        notification.setJihuafasongshijian(planSendTime);
        notification.setAddtime(new Date());
        return notification;
    }

    /**
     * 计算提醒时间
     * @param appointmentTime 预约时间
     * @param hours 提前小时数（负数表示提前）
     * @param minutes 提前分钟数（负数表示提前）
     * @return 提醒时间
     */
    private Date calculateReminderTime(Date appointmentTime, int hours) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(appointmentTime);
        cal.add(Calendar.HOUR_OF_DAY, hours);
        return cal.getTime();
    }

    private Date calculateReminderTime(Date appointmentTime, int hours, int minutes) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(appointmentTime);
        cal.add(Calendar.HOUR_OF_DAY, hours);
        cal.add(Calendar.MINUTE, minutes);
        return cal.getTime();
    }

    @Override
    @Async
    public boolean sendNotification(TongzhijiluEntity notification) {
        if (notification == null) {
            return false;
        }

        try {
            // 更新发送状态为发送中
            notification.setFasongzhuangtai(1);
            tongzhijiluService.updateById(notification);

            // 模拟发送通知（实际项目中这里调用短信/邮件/推送服务）
            boolean sendSuccess = doSendNotification(notification);

            if (sendSuccess) {
                // 发送成功
                notification.setFasongzhuangtai(2); // 发送成功
                notification.setFasongshijian(new Date());
                notification.setShibaiyuanyin(null);
                logger.info("通知发送成功: id={}, 类型={}, 用户={}",
                        notification.getId(),
                        notification.getTongzhileixing(),
                        notification.getZhanghao());
            } else {
                // 发送失败
                notification.setFasongzhuangtai(3); // 发送失败
                notification.setShibaiyuanyin("发送服务返回失败");
                notification.setChongshicishu(notification.getChongshicishu() + 1);
                logger.error("通知发送失败: id={}, 类型={}, 用户={}",
                        notification.getId(),
                        notification.getTongzhileixing(),
                        notification.getZhanghao());
            }

            tongzhijiluService.updateById(notification);
            return sendSuccess;

        } catch (Exception e) {
            // 发送异常
            notification.setFasongzhuangtai(3); // 发送失败
            notification.setShibaiyuanyin(e.getMessage());
            notification.setChongshicishu(notification.getChongshicishu() + 1);
            tongzhijiluService.updateById(notification);

            logger.error("通知发送异常: id={}, 异常信息={}", notification.getId(), e.getMessage());
            return false;
        }
    }

    /**
     * 实际发送通知的方法（模拟）
     * 实际项目中这里调用短信网关、邮件服务或推送服务
     */
    private boolean doSendNotification(TongzhijiluEntity notification) {
        // 模拟发送，实际项目中需要集成真实的通知服务
        // 例如：调用短信API、邮件服务、APP推送等

        String typeName = getNotificationTypeName(notification.getTongzhileixing());
        logger.info("正在发送{}给用户 {}: {}",
                typeName,
                notification.getZhanghao(),
                notification.getTongzhineirong());

        // 模拟90%成功率
        return Math.random() > 0.1;
    }

    @Override
    public void batchSendNotifications(List<TongzhijiluEntity> notifications) {
        if (notifications == null || notifications.isEmpty()) {
            return;
        }
        for (TongzhijiluEntity notification : notifications) {
            sendNotification(notification);
        }
    }

    @Override
    @Scheduled(fixedRate = 60000) // 每分钟执行一次
    public void retryFailedNotifications() {
        logger.debug("开始执行失败通知重试任务");

        List<TongzhijiluEntity> failedNotifications = tongzhijiluService.selectRetryNotifications(MAX_RETRY_COUNT);

        if (failedNotifications != null && !failedNotifications.isEmpty()) {
            logger.info("发现 {} 条需要重试的通知", failedNotifications.size());

            for (TongzhijiluEntity notification : failedNotifications) {
                if (notification.getChongshicishu() < MAX_RETRY_COUNT) {
                    logger.info("重试发送通知: id={}, 当前重试次数={}",
                            notification.getId(), notification.getChongshicishu());
                    sendNotification(notification);
                } else {
                    logger.warn("通知重试次数已达上限: id={}, 重试次数={}",
                            notification.getId(), notification.getChongshicishu());
                }
            }
        }
    }

    @Override
    @Scheduled(fixedRate = 30000) // 每30秒执行一次
    public void checkAndSendPendingNotifications() {
        logger.debug("开始检查待发送通知");

        Date now = new Date();
        // 查询计划发送时间已到但还未发送的通知
        List<TongzhijiluEntity> pendingNotifications = tongzhijiluService.selectList(
                new com.baomidou.mybatisplus.mapper.EntityWrapper<TongzhijiluEntity>()
                        .eq("fasongzhuangtai", 0) // 待发送
                        .le("jihuafasongshijian", now) // 计划发送时间已到
        );

        if (pendingNotifications != null && !pendingNotifications.isEmpty()) {
            logger.info("发现 {} 条待发送的通知", pendingNotifications.size());
            batchSendNotifications(pendingNotifications);
        }
    }

    @Override
    public String generateAppointmentSuccessContent(YishengyuyueEntity yuyue) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日 HH:mm");
        return String.format(
                "【预约成功】尊敬的%s，您已成功预约%s医生，就诊时间为%s，请准时到达。",
                yuyue.getZhanghao(),
                yuyue.getYishengzhanghao(),
                sdf.format(yuyue.getYuyueshijian())
        );
    }

    @Override
    public String generateReminderContent(YishengyuyueEntity yuyue, int reminderType, Date reminderTime) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日 HH:mm");
        String timeStr = sdf.format(yuyue.getYuyueshijian());

        switch (reminderType) {
            case TYPE_REMINDER_24H:
                return String.format(
                        "【就诊提醒】尊敬的%s，您预约的%s医生就诊将在24小时后（%s）开始，请做好准备。",
                        yuyue.getZhanghao(),
                        yuyue.getYishengzhanghao(),
                        timeStr
                );
            case TYPE_REMINDER_1H:
                return String.format(
                        "【就诊提醒】尊敬的%s，您预约的%s医生就诊将在1小时后（%s）开始，请尽快前往。",
                        yuyue.getZhanghao(),
                        yuyue.getYishengzhanghao(),
                        timeStr
                );
            case TYPE_REMINDER_15MIN:
                return String.format(
                        "【就诊提醒】尊敬的%s，您预约的%s医生就诊将在15分钟后（%s）开始，请立即前往诊室。",
                        yuyue.getZhanghao(),
                        yuyue.getYishengzhanghao(),
                        timeStr
                );
            default:
                return "【就诊提醒】您有即将开始的就诊预约，请注意时间。";
        }
    }

    @Override
    public boolean markNotificationAsReceived(Long notificationId) {
        return tongzhijiluService.markAsReceived(notificationId);
    }

    @Override
    public boolean markNotificationAsRead(Long notificationId) {
        return tongzhijiluService.markAsRead(notificationId);
    }

    @Override
    public List<TongzhijiluEntity> getUserNotifications(String zhanghao) {
        return tongzhijiluService.selectList(
                new com.baomidou.mybatisplus.mapper.EntityWrapper<TongzhijiluEntity>()
                        .eq("zhanghao", zhanghao)
                        .orderBy("addtime", false)
        );
    }

    @Override
    public int getUnreadNotificationCount(String zhanghao) {
        return tongzhijiluService.selectCount(
                new com.baomidou.mybatisplus.mapper.EntityWrapper<TongzhijiluEntity>()
                        .eq("zhanghao", zhanghao)
                        .eq("jieshouzhuangtai", 0) // 未接收
        );
    }

    private String getNotificationTypeName(int type) {
        switch (type) {
            case TYPE_APPOINTMENT_SUCCESS: return "预约成功通知";
            case TYPE_REMINDER_24H: return "24小时就诊提醒";
            case TYPE_REMINDER_1H: return "1小时就诊提醒";
            case TYPE_REMINDER_15MIN: return "15分钟就诊提醒";
            default: return "未知通知";
        }
    }
}
