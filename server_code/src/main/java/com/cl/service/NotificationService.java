package com.cl.service;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.TongzhiLogEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.utils.CommonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Autowired
    private TongzhiLogService tongzhiLogService;

    @Transactional
    public List<JiuzhentongzhiEntity> createAndSendAllNotifications(YishengyuyueEntity yishengyuyue) {
        List<JiuzhentongzhiEntity> notifications = new ArrayList<>();
        
        String phone = yishengyuyue.getShouji();
        boolean phoneValid = validatePhone(phone);
        
        if (!phoneValid) {
            notifications.add(createFailedNotification(yishengyuyue, "Appointment Successful", "Your appointment has been confirmed. Please arrive on time.", "Invalid phone number format"));
            
            Calendar cal = Calendar.getInstance();
            cal.setTime(yishengyuyue.getYuyueshijian());
            cal.add(Calendar.DAY_OF_MONTH, -1);
            Date oneDayBefore = cal.getTime();
            notifications.add(createFailedNotification(yishengyuyue, "One Day Before Appointment", "Reminder: You have an appointment tomorrow. Please prepare in advance.", "Invalid phone number format"));
            
            Date appointmentDay = yishengyuyue.getYuyueshijian();
            notifications.add(createFailedNotification(yishengyuyue, "Appointment Day", "Today is your appointment day. We look forward to seeing you!", "Invalid phone number format"));
            
            return notifications;
        }
        
        notifications.add(createNotification(yishengyuyue, "Appointment Successful", "Your appointment has been confirmed. Please arrive on time.", new Date()));
        
        Calendar cal = Calendar.getInstance();
        cal.setTime(yishengyuyue.getYuyueshijian());
        cal.add(Calendar.DAY_OF_MONTH, -1);
        Date oneDayBefore = cal.getTime();
        notifications.add(createNotification(yishengyuyue, "One Day Before Appointment", "Reminder: You have an appointment tomorrow. Please prepare in advance.", oneDayBefore));
        
        Date appointmentDay = yishengyuyue.getYuyueshijian();
        notifications.add(createNotification(yishengyuyue, "Appointment Day", "Today is your appointment day. We look forward to seeing you!", appointmentDay));
        
        for (JiuzhentongzhiEntity notification : notifications) {
            sendNotification(notification);
        }
        
        return notifications;
    }

    private JiuzhentongzhiEntity createFailedNotification(YishengyuyueEntity yishengyuyue, String type, String remark, String errorMsg) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String notificationNo = "TZ" + sdf.format(new Date()) + CommonUtil.getRandomNumber(4);
        
        JiuzhentongzhiEntity notification = new JiuzhentongzhiEntity();
        notification.setTongzhibianhao(notificationNo);
        notification.setYishengzhanghao(yishengyuyue.getYishengzhanghao());
        notification.setDianhua(yishengyuyue.getDianhua());
        notification.setJiuzhenshijian(yishengyuyue.getYuyueshijian());
        notification.setTongzhishijian(new Date());
        notification.setZhanghao(yishengyuyue.getZhanghao());
        notification.setShouji(yishengyuyue.getShouji());
        notification.setTongzhibeizhu(remark);
        notification.setTongzhizhuangtai("Send Failed");
        notification.setChongcishu(0);
        notification.setAddtime(new Date());
        jiuzhentongzhiService.insert(notification);
        
        TongzhiLogEntity log = new TongzhiLogEntity();
        log.setTongzhiId(notification.getId());
        log.setTongzhibianhao(notification.getTongzhibianhao());
        log.setZhanghao(notification.getZhanghao());
        log.setShouji(notification.getShouji());
        log.setStatus("Send Failed");
        log.setErrorMsg(errorMsg);
        log.setRetryCount(0);
        log.setAddtime(new Date());
        tongzhiLogService.insert(log);
        
        return notification;
    }

    private JiuzhentongzhiEntity createNotification(YishengyuyueEntity yishengyuyue, String type, String remark, Date notifyTime) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String notificationNo = "TZ" + sdf.format(new Date()) + CommonUtil.getRandomNumber(4);
        
        JiuzhentongzhiEntity notification = new JiuzhentongzhiEntity();
        notification.setTongzhibianhao(notificationNo);
        notification.setYishengzhanghao(yishengyuyue.getYishengzhanghao());
        notification.setDianhua(yishengyuyue.getDianhua());
        notification.setJiuzhenshijian(yishengyuyue.getYuyueshijian());
        notification.setTongzhishijian(new Date());
        notification.setZhanghao(yishengyuyue.getZhanghao());
        notification.setShouji(yishengyuyue.getShouji());
        notification.setTongzhibeizhu(remark);
        notification.setTongzhizhuangtai("Pending");
        notification.setChongcishu(0);
        notification.setAddtime(new Date());
        
        jiuzhentongzhiService.insert(notification);
        return notification;
    }

    private boolean validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        String phoneRegex = "^1[3-9]\\d{9}$";
        return phone.matches(phoneRegex);
    }

    @Transactional
    public void sendNotification(JiuzhentongzhiEntity notification) {
        TongzhiLogEntity log = new TongzhiLogEntity();
        log.setTongzhiId(notification.getId());
        log.setTongzhibianhao(notification.getTongzhibianhao());
        log.setZhanghao(notification.getZhanghao());
        log.setShouji(notification.getShouji());
        log.setStatus("Sending");
        log.setRetryCount(0);
        log.setAddtime(new Date());
        tongzhiLogService.insert(log);

        try {
            boolean sent = doSendNotification(notification);
            if (sent) {
                notification.setTongzhizhuangtai("Sent Successfully");
                log.setStatus("Sent Successfully");
                log.setSendTime(new Date());
            } else {
                notification.setTongzhizhuangtai("Send Failed");
                log.setStatus("Send Failed");
                log.setErrorMsg("Send Failed");
            }
        } catch (Exception e) {
            notification.setTongzhizhuangtai("Send Failed");
            log.setStatus("Send Failed");
            log.setErrorMsg(e.getMessage());
        }

        jiuzhentongzhiService.updateById(notification);
        tongzhiLogService.updateById(log);
    }

    @Transactional
    public boolean retryNotification(Long logId) {
        TongzhiLogEntity log = tongzhiLogService.selectById(logId);
        if (log == null) {
            return false;
        }

        JiuzhentongzhiEntity notification = jiuzhentongzhiService.selectById(log.getTongzhiId());
        if (notification == null) {
            return false;
        }

        if ("Invalid phone number format".equals(log.getErrorMsg())) {
            log.setRetryCount(log.getRetryCount() + 1);
            tongzhiLogService.updateById(log);
            return false;
        }

        log.setStatus("Retrying");
        log.setRetryCount(log.getRetryCount() + 1);
        tongzhiLogService.updateById(log);

        try {
            boolean sent = doSendNotification(notification);
            if (sent) {
                notification.setTongzhizhuangtai("Sent Successfully");
                log.setStatus("Sent Successfully");
                log.setSendTime(new Date());
            } else {
                log.setStatus("Send Failed");
                log.setErrorMsg("Retry Send Failed");
            }
        } catch (Exception e) {
            log.setStatus("Send Failed");
            log.setErrorMsg(e.getMessage());
        }

        jiuzhentongzhiService.updateById(notification);
        tongzhiLogService.updateById(log);

        return "Sent Successfully".equals(log.getStatus());
    }

    @Transactional
    public void autoRetryFailedNotifications() {
        List<TongzhiLogEntity> failedLogs = tongzhiLogService.selectList(
            new com.baomidou.mybatisplus.mapper.EntityWrapper<TongzhiLogEntity>()
                .eq("status", "Send Failed")
                .lt("retry_count", 3)
                .ne("error_msg", "Invalid phone number format")
        );

        for (TongzhiLogEntity log : failedLogs) {
            retryNotification(log.getId());
        }
    }

    private boolean doSendNotification(JiuzhentongzhiEntity notification) {
        System.out.println("Sending notification to user: " + notification.getZhanghao() + ", phone: " + notification.getShouji());
        System.out.println("Appointment time: " + notification.getJiuzhenshijian());
        System.out.println("Notification remark: " + notification.getTongzhibeizhu());
        
        return true;
    }
}
