package com.cl.service;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.YishengyuyueEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Random;

/**
 * 通知服务类
 * 负责处理就诊通知的发送、状态记录和重试机制
 */
@Service
public class NotificationService {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Autowired
    private YishengyuyueService yishengyuyueService;

    // 最大重试次数
    private static final int MAX_RETRY_COUNT = 3;

    // 通知类型常量
    public static final int NOTIFICATION_TYPE_APPOINTMENT_SUCCESS = 1;  // 预约成功通知
    public static final int NOTIFICATION_TYPE_ONE_DAY_BEFORE = 2;       // 就诊前一天提醒
    public static final int NOTIFICATION_TYPE_ON_DAY = 3;               // 就诊当天提醒

    // 发送状态常量
    public static final int SEND_STATUS_PENDING = 0;    // 待发送
    public static final int SEND_STATUS_SUCCESS = 1;    // 发送成功
    public static final int SEND_STATUS_FAILED = 2;     // 发送失败

    // 接收状态常量
    public static final int RECEIVE_STATUS_UNRECEIVED = 0;  // 未接收
    public static final int RECEIVE_STATUS_RECEIVED = 1;    // 已接收
    public static final int RECEIVE_STATUS_READ = 2;        // 已读

    /**
     * 预约成功后立即创建所有后续通知
     * 在预约审核通过时调用
     */
    @Transactional
    public void createAllNotifications(Long yuyueId) {
        // 获取预约信息
        YishengyuyueEntity yuyue = yishengyuyueService.selectById(yuyueId);
        if (yuyue == null) {
            throw new RuntimeException("预约信息不存在");
        }

        Date yuyueShijian = yuyue.getYuyueshijian();
        if (yuyueShijian == null) {
            throw new RuntimeException("预约时间不能为空");
        }

        // 1. 创建预约成功通知（立即发送）
        createNotification(
            yuyue,
            NOTIFICATION_TYPE_APPOINTMENT_SUCCESS,
            new Date(),
            "您的预约已成功确认，就诊时间为：" + formatDate(yuyueShijian),
            yuyueId
        );

        // 2. 创建就诊前一天提醒
        Calendar oneDayBefore = Calendar.getInstance();
        oneDayBefore.setTime(yuyueShijian);
        oneDayBefore.add(Calendar.DAY_OF_MONTH, -1);
        oneDayBefore.set(Calendar.HOUR_OF_DAY, 9);  // 上午9点发送
        oneDayBefore.set(Calendar.MINUTE, 0);
        oneDayBefore.set(Calendar.SECOND, 0);

        createNotification(
            yuyue,
            NOTIFICATION_TYPE_ONE_DAY_BEFORE,
            oneDayBefore.getTime(),
            "提醒您：明天有就诊安排，请准时到达。就诊时间：" + formatDate(yuyueShijian),
            yuyueId
        );

        // 3. 创建就诊当天提醒
        Calendar onDay = Calendar.getInstance();
        onDay.setTime(yuyueShijian);
        onDay.set(Calendar.HOUR_OF_DAY, 8);  // 上午8点发送
        onDay.set(Calendar.MINUTE, 0);
        onDay.set(Calendar.SECOND, 0);

        createNotification(
            yuyue,
            NOTIFICATION_TYPE_ON_DAY,
            onDay.getTime(),
            "就诊提醒：今天有就诊安排，请准时到达。就诊时间：" + formatDate(yuyueShijian),
            yuyueId
        );
    }

    /**
     * 创建单个通知记录
     */
    private void createNotification(YishengyuyueEntity yuyue, int type, Date tongzhiShijian, 
                                    String beizhu, Long yuyueId) {
        JiuzhentongzhiEntity notification = new JiuzhentongzhiEntity();
        notification.setTongzhibianhao(generateNotificationNo());
        notification.setYishengzhanghao(yuyue.getYishengzhanghao());
        notification.setDianhua(yuyue.getDianhua());
        notification.setJiuzhenshijian(yuyue.getYuyueshijian());
        notification.setTongzhishijian(tongzhiShijian);
        notification.setZhanghao(yuyue.getZhanghao());
        notification.setShouji(yuyue.getShouji());
        notification.setTongzhibeizhu(beizhu);
        notification.setTongzhileixing(type);
        notification.setFasongzhuangtai(SEND_STATUS_PENDING);
        notification.setJieshouzhuangtai(RECEIVE_STATUS_UNRECEIVED);
        notification.setChongshicishu(0);
        notification.setYuyueid(yuyueId);
        notification.setAddtime(new Date());

        jiuzhentongzhiService.insert(notification);

        // 如果是预约成功通知（类型1），立即发送
        if (type == NOTIFICATION_TYPE_APPOINTMENT_SUCCESS) {
            sendNotification(notification);
        }
    }

    /**
     * 发送通知（模拟发送，实际项目中可接入短信、推送等服务）
     */
    @Async
    public void sendNotification(JiuzhentongzhiEntity notification) {
        try {
            // 模拟发送过程
            boolean success = doSend(notification);

            if (success) {
                // 发送成功
                notification.setFasongzhuangtai(SEND_STATUS_SUCCESS);
                notification.setShibaiyuanyin(null);
            } else {
                // 发送失败
                handleSendFailure(notification, "发送服务返回失败");
            }

            jiuzhentongzhiService.updateById(notification);

        } catch (Exception e) {
            handleSendFailure(notification, e.getMessage());
            jiuzhentongzhiService.updateById(notification);
        }
    }

    /**
     * 处理发送失败
     */
    private void handleSendFailure(JiuzhentongzhiEntity notification, String errorMsg) {
        int retryCount = notification.getChongshicishu() == null ? 0 : notification.getChongshicishu();
        notification.setChongshicishu(retryCount + 1);
        notification.setShibaiyuanyin(errorMsg);

        if (notification.getChongshicishu() >= MAX_RETRY_COUNT) {
            notification.setFasongzhuangtai(SEND_STATUS_FAILED);
        } else {
            notification.setFasongzhuangtai(SEND_STATUS_PENDING);
        }
    }

    /**
     * 实际发送逻辑（模拟）
     * 实际项目中可替换为短信API、推送服务等
     */
    private boolean doSend(JiuzhentongzhiEntity notification) {
        // 模拟发送延迟
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // 模拟随机失败（5%概率失败，用于测试重试机制）
        Random random = new Random();
        if (random.nextInt(100) < 5) {
            return false;
        }

        // TODO: 实际项目中接入短信网关或推送服务
        // 例如：调用阿里云短信服务、腾讯云短信服务、极光推送等
        System.out.println("发送通知到手机：" + notification.getShouji() + 
                          "，内容：" + notification.getTongzhibeizhu());

        return true;
    }

    /**
     * 定时任务：每分钟检查待发送的通知
     */
    @Scheduled(fixedRate = 60000)  // 每分钟执行一次
    public void checkAndSendPendingNotifications() {
        Date now = new Date();

        // 查询待发送且通知时间已到的通知
        Wrapper<JiuzhentongzhiEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("fasongzhuangtai", SEND_STATUS_PENDING)
               .le("tongzhishijian", now)
               .lt("chongshicishu", MAX_RETRY_COUNT);

        List<JiuzhentongzhiEntity> pendingList = jiuzhentongzhiService.selectList(wrapper);

        for (JiuzhentongzhiEntity notification : pendingList) {
            sendNotification(notification);
        }
    }

    /**
     * 定时任务：每小时重试发送失败的通知
     */
    @Scheduled(fixedRate = 3600000)  // 每小时执行一次
    public void retryFailedNotifications() {
        // 查询发送失败但重试次数未达上限的通知
        Wrapper<JiuzhentongzhiEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("fasongzhuangtai", SEND_STATUS_FAILED)
               .lt("chongshicishu", MAX_RETRY_COUNT);

        List<JiuzhentongzhiEntity> failedList = jiuzhentongzhiService.selectList(wrapper);

        for (JiuzhentongzhiEntity notification : failedList) {
            // 重置为待发送状态
            notification.setFasongzhuangtai(SEND_STATUS_PENDING);
            jiuzhentongzhiService.updateById(notification);
            sendNotification(notification);
        }
    }

    /**
     * 更新用户接收状态
     */
    public void updateReceiveStatus(Long notificationId, int status) {
        JiuzhentongzhiEntity notification = jiuzhentongzhiService.selectById(notificationId);
        if (notification != null) {
            notification.setJieshouzhuangtai(status);
            jiuzhentongzhiService.updateById(notification);
        }
    }

    /**
     * 手动重试发送通知（供管理员使用）
     */
    public void manualRetry(Long notificationId) {
        JiuzhentongzhiEntity notification = jiuzhentongzhiService.selectById(notificationId);
        if (notification == null) {
            throw new RuntimeException("通知不存在");
        }

        // 重置状态
        notification.setFasongzhuangtai(SEND_STATUS_PENDING);
        notification.setChongshicishu(0);
        notification.setShibaiyuanyin(null);
        jiuzhentongzhiService.updateById(notification);

        // 立即发送
        sendNotification(notification);
    }

    /**
     * 生成通知编号
     */
    private String generateNotificationNo() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        return sdf.format(new Date()) + System.currentTimeMillis() % 1000;
    }

    /**
     * 格式化日期
     */
    private String formatDate(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        return sdf.format(date);
    }
}
