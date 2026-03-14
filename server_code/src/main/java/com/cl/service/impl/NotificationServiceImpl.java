package com.cl.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cl.entity.YishengyuyueEntity;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.NotificationLogEntity;
import com.cl.entity.YonghuEntity;
import com.cl.entity.YishengEntity;
import com.cl.service.NotificationService;
import com.cl.service.NotificationLogService;
import com.cl.service.YishengyuyueService;
import com.cl.service.JiuzhentongzhiService;
import com.cl.service.YonghuService;
import com.cl.service.YishengService;

import java.text.SimpleDateFormat;
import java.util.*;

@Service("notificationService")
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationLogService notificationLogService;
    
    @Autowired
    private YishengyuyueService yishengyuyueService;
    
    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;
    
    @Autowired
    private YonghuService yonghuService;
    
    @Autowired
    private YishengService yishengService;

    @Override
    @Transactional
    public void sendAppointmentSuccessNotification(String yuyueId, String yishengZhanghao, String yishengDianhua, String yonghuZhanghao, String yonghuShouji, Date jiuzhenShijian) {
        try {
            YishengEntity yisheng = getYishengByZhanghao(yishengZhanghao);
            YonghuEntity yonghu = getYonghuByZhanghao(yonghuZhanghao);
            
            String yishengName = yisheng != null ? yisheng.getYishengxingming() : yishengZhanghao;
            // Code Review: 有错误，类字段不存在
            String yonghuName = yonghu != null ? yonghu.getYonghuxingming() : yonghuZhanghao;
            
            createJiuzhenTongzhi(yuyueId, yishengZhanghao, yishengDianhua, yonghuZhanghao, yonghuShouji, jiuzhenShijian);
            // Code Review: 用java.time.* 下的LocalDateTime
            Date now = new Date();

            // Code Review: 没有下面的需求，只需要单独的日志
            Date remind24hTime = new Date(jiuzhenShijian.getTime() - 24 * 60 * 60 * 1000);
            if (remind24hTime.after(now)) {
                String notificationId24h = "NOTIFY_24H_" + yuyueId;
                String content24h = String.format("【就诊提醒】尊敬的%s，您明天%s有就诊安排，医生：%s，请准时到达。", 
                    yonghuName, formatDateTime(jiuzhenShijian), yishengName);
                notificationLogService.saveNotificationLog(notificationId24h, "REMIND_24H", 
                    yonghuZhanghao, yonghuShouji, yonghuName, content24h, remind24hTime);
            }
            
            Date remind1hTime = new Date(jiuzhenShijian.getTime() - 60 * 60 * 1000);
            if (remind1hTime.after(now)) {
                String notificationId1h = "NOTIFY_1H_" + yuyueId;
                String content1h = String.format("【就诊提醒】尊敬的%s，您 1 小时后 (%s) 有就诊安排，医生：%s，请提前做好准备。", 
                    yonghuName, formatDateTime(jiuzhenShijian), yishengName);
                notificationLogService.saveNotificationLog(notificationId1h, "REMIND_1H", 
                    yonghuZhanghao, yonghuShouji, yonghuName, content1h, remind1hTime);
            }
            
            Date doctorRemindTime = new Date(jiuzhenShijian.getTime() - 30 * 60 * 1000);
            if (doctorRemindTime.after(now)) {
                String notificationIdDoctor = "NOTIFY_DOCTOR_" + yuyueId;
                String contentDoctor = String.format("【诊前提醒】%s医生，您将在 30 分钟后 (%s) 为患者%s看诊，请做好准备。", 
                    yishengName, formatDateTime(jiuzhenShijian), yonghuName);
                notificationLogService.saveNotificationLog(notificationIdDoctor, "DOCTOR_REMIND", 
                    yishengZhanghao, yishengDianhua, yishengName, contentDoctor, doctorRemindTime);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void sendReminderNotification(String notificationId, String type, String phone, String name, String content) {
        try {
            boolean success = sendSms(phone, content);
            
            if (success) {
                notificationLogService.updateNotificationStatus(notificationId, true, null);
                
                String[] parts = notificationId.split("_");
                if (parts.length > 1 && parts[0].equals("NOTIFY")) {
                    String yuyueId = parts[parts.length - 1];
                    try {
                        Long id = Long.parseLong(yuyueId);
                        createOrUpdateJiuzhentongzhi(id, type);
                    } catch (NumberFormatException e) {
                    }
                }
            } else {
                notificationLogService.updateNotificationStatus(notificationId, false, "短信发送失败");
            }
        } catch (Exception e) {
            notificationLogService.updateNotificationStatus(notificationId, false, "发送异常：" + e.getMessage());
        }
    }

    @Override
    @Scheduled(cron = "0 */5 * * * ?")
    public void processScheduledNotifications() {
        try {
            List<NotificationLogEntity> notifications = notificationLogService.getFailedNotificationsNeedRetry();
            
            for (NotificationLogEntity notification : notifications) {
                sendReminderNotification(
                    notification.getNotificationId(),
                    notification.getNotificationType(),
                    notification.getRecipientPhone(),
                    notification.getRecipientName(),
                    notification.getContent()
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    @Scheduled(cron = "0 0 */1 * * ?")
    public void retryFailedNotifications() {
        try {
            List<NotificationLogEntity> failedNotifications = notificationLogService.getFailedNotificationsNeedRetry();
            
            for (NotificationLogEntity notification : failedNotifications) {
                if (notification.getRetryCount() < 3) {
                    sendReminderNotification(
                        notification.getNotificationId(),
                        notification.getNotificationType(),
                        notification.getRecipientPhone(),
                        notification.getRecipientName(),
                        notification.getContent()
                    );
                } else {
                    notificationLogService.markAsPermanentFailure(
                        notification.getNotificationId(),
                        "超过最大重试次数 (" + notification.getRetryCount() + "次)"
                    );
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean sendSms(String phone, String content) {
        System.out.println("=== 发送短信 ===");
        System.out.println("手机号：" + phone);
        System.out.println("内容：" + content);
        System.out.println("===============");
        return true;
    }

    private void createJiuzhenTongzhi(String yuyueId, String yishengZhanghao, String yishengDianhua, 
                                      String yonghuZhanghao, String yonghuShouji, Date jiuzhenShijian) {
        try {
            JiuzhentongzhiEntity tongzhi = new JiuzhentongzhiEntity();
            tongzhi.setTongzhibianhao("TZ" + System.currentTimeMillis());
            tongzhi.setYishengzhanghao(yishengZhanghao);
            tongzhi.setDianhua(yishengDianhua);
            tongzhi.setJiuzhenshijian(jiuzhenShijian);
            tongzhi.setTongzhishijian(new Date());
            tongzhi.setZhanghao(yonghuZhanghao);
            tongzhi.setShouji(yonghuShouji);
            tongzhi.setTongzhibeizhu("预约成功后自动生成");
            
            jiuzhentongzhiService.insert(tongzhi);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void createOrUpdateJiuzhentongzhi(Long yuyueId, String type) {
    }

    private YishengEntity getYishengByZhanghao(String zhanghao) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("yishengzhanghao", zhanghao);
            List<YishengEntity> list = yishengService.selectByMap(params);
            return list.isEmpty() ? null : list.get(0);
        } catch (Exception e) {
            return null;
        }
    }

    private YonghuEntity getYonghuByZhanghao(String zhanghao) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("zhanghao", zhanghao);
            List<YonghuEntity> list = yonghuService.selectByMap(params);
            return list.isEmpty() ? null : list.get(0);
        } catch (Exception e) {
            return null;
        }
    }

    private String formatDateTime(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy 年 MM 月 dd 日 HH:mm");
        return sdf.format(date);
    }
}
