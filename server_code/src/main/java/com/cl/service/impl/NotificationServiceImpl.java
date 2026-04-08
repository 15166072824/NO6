package com.cl.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.service.JiuzhentongzhiService;
import com.cl.service.NotificationService;
import com.cl.service.YishengyuyueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Autowired
    private YishengyuyueService yishengyuyueService;

    @Override
    @Async
    public void sendNotification(JiuzhentongzhiEntity notification) {
        try {
            notification.setSongzhuangtai("发送中");
            notification.setTongzhishijian(new Date());
            jiuzhentongzhiService.updateById(notification);

            boolean sendSuccess = doSend(notification);

            if (sendSuccess) {
                notification.setSongzhuangtai("发送成功");
            } else {
                notification.setSongzhuangtai("发送失败");
                notification.setCuowuxinxi("发送失败，请重试");
            }
            jiuzhentongzhiService.updateById(notification);
        } catch (Exception e) {
            notification.setSongzhuangtai("发送失败");
            notification.setCuowuxinxi(e.getMessage());
            jiuzhentongzhiService.updateById(notification);
        }
    }

    @Override
    public void retryNotification(JiuzhentongzhiEntity notification) {
        if (notification.getChongcishu() == null) {
            notification.setChongcishu(0);
        }
        if (notification.getMaxchongcishu() == null) {
            notification.setMaxchongcishu(3);
        }
        
        if (notification.getChongcishu() >= notification.getMaxchongcishu()) {
            notification.setSongzhuangtai("发送失败");
            notification.setCuowuxinxi("已达到最大重试次数");
            jiuzhentongzhiService.updateById(notification);
            return;
        }

        notification.setChongcishu(notification.getChongcishu() + 1);
        sendNotification(notification);
    }

    @Override
    public void createNotificationsForAppointment(Long appointmentId) {
        YishengyuyueEntity appointment = yishengyuyueService.selectById(appointmentId);
        if (appointment == null) {
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        
        String[] notificationTypes = {"预约成功提醒", "就诊前1天提醒", "就诊前1小时提醒"};
        for (String type : notificationTypes) {
            JiuzhentongzhiEntity notification = new JiuzhentongzhiEntity();
            notification.setTongzhibianhao(UUID.randomUUID().toString().substring(0, 12));
            notification.setYishengzhanghao(appointment.getYishengzhanghao());
            notification.setDianhua(appointment.getDianhua());
            notification.setJiuzhenshijian(appointment.getYuyueshijian());
            notification.setZhanghao(appointment.getZhanghao());
            notification.setShouji(appointment.getShouji());
            notification.setTongzhileixing(type);
            notification.setTongzhibeizhu("尊敬的用户，您已成功预约就诊。" + (type.equals("预约成功提醒") ? "" : "请按时就诊。"));
            notification.setSongzhuangtai("待发送");
            notification.setChongcishu(0);
            notification.setMaxchongcishu(3);
            notification.setYuyueid(appointmentId);
            notification.setAddtime(new Date());
            
            jiuzhentongzhiService.insert(notification);
            
            sendNotification(notification);
        }
    }

    private boolean doSend(JiuzhentongzhiEntity notification) {
        System.out.println("发送通知: 类型=" + notification.getTongzhileixing() + 
                          ", 接收人=" + notification.getZhanghao() + 
                          ", 手机=" + notification.getShouji() +
                          ", 内容=" + notification.getTongzhibeizhu());
        return true;
    }
}
