package com.cl.service;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.service.JiuzhentongzhiService;
import com.cl.service.TongzhijiluService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Calendar;
import java.util.Date;
import java.util.UUID;

@Service
public class NotificationService {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Autowired
    private TongzhijiluService tongzhijiluService;

    @Transactional
    public void sendNotificationsOnAppointmentSuccess(YishengyuyueEntity yuyue) {
        String[] notificationTypes = {"预约成功提醒", "就诊前1天提醒", "就诊当天提醒"};
        
        for (String type : notificationTypes) {
            createAndSendNotification(yuyue, type);
        }
    }

    @Transactional
    public void createAndSendNotification(YishengyuyueEntity yuyue, String type) {
        System.out.println("开始创建通知: " + type);
        JiuzhentongzhiEntity notification = new JiuzhentongzhiEntity();
        notification.setTongzhibianhao(generateNotificationNo());
        notification.setYishengzhanghao(yuyue.getYishengzhanghao());
        notification.setDianhua(yuyue.getDianhua());
        notification.setJiuzhenshijian(yuyue.getYuyueshijian());
        notification.setTongzhishijian(new Date());
        notification.setZhanghao(yuyue.getZhanghao());
        notification.setShouji(yuyue.getShouji());
        notification.setTongzhibeizhu(type);
        notification.setSongdazhuangtai("待发送");
        notification.setChongshicishu(0);
        
        System.out.println("插入就诊通知到数据库");
        jiuzhentongzhiService.insert(notification);
        System.out.println("通知插入成功，ID: " + notification.getId());
        
        sendNotification(notification, type);
    }

    @Transactional
    public void sendNotification(JiuzhentongzhiEntity notification, String type) {
        System.out.println("开始发送通知，通知ID: " + notification.getId());
        TongzhijiluEntity record = new TongzhijiluEntity();
        record.setTongzhiId(notification.getId());
        record.setTongzhibianhao(notification.getTongzhibianhao());
        record.setZhanghao(notification.getZhanghao());
        record.setShouji(notification.getShouji());
        record.setYishengzhanghao(notification.getYishengzhanghao());
        record.setDianhua(notification.getDianhua());
        record.setTongzhileixing(type);
        record.setChongshicishu(0);
        record.setSongdashijian(new Date());
        record.setAddtime(new Date());

        try {
            boolean success = doSendNotification(notification, type);
            
            if (success) {
                System.out.println("通知发送成功");
                record.setSongdazhuangtai("发送成功");
                notification.setSongdazhuangtai("发送成功");
            } else {
                System.out.println("通知发送失败");
                record.setSongdazhuangtai("发送失败");
                record.setCuowuxinxi("发送失败，未知错误");
                notification.setSongdazhuangtai("发送失败");
                notification.setCuowuxinxi("发送失败，未知错误");
                record.setXiayicishijian(calculateNextRetryTime(0));
            }
        } catch (Exception e) {
            System.out.println("通知发送异常: " + e.getMessage());
            e.printStackTrace();
            record.setSongdazhuangtai("发送失败");
            record.setCuowuxinxi(e.getMessage() != null ? e.getMessage() : "系统异常");
            notification.setSongdazhuangtai("发送失败");
            notification.setCuowuxinxi(e.getMessage() != null ? e.getMessage() : "系统异常");
            record.setXiayicishijian(calculateNextRetryTime(0));
        }

        System.out.println("插入通知发送记录到数据库");
        tongzhijiluService.insert(record);
        System.out.println("通知记录插入成功，更新就诊通知状态");
        jiuzhentongzhiService.updateById(notification);
        System.out.println("通知发送流程完成");
    }

    private boolean doSendNotification(JiuzhentongzhiEntity notification, String type) {
        System.out.println("发送通知: " + type + " 给用户: " + notification.getZhanghao() + ", 手机: " + notification.getShouji());
        System.out.println("就诊时间: " + notification.getJiuzhenshijian());
        return true;
    }

    private Date calculateNextRetryTime(int retryCount) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MINUTE, 30 * (retryCount + 1));
        return calendar.getTime();
    }

    private String generateNotificationNo() {
        return "TZ" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }

    @Transactional
    public void retryFailedNotifications() {
        EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("songdazhuangtai", "发送失败")
               .lt("chongshicishu", 5)
               .le("xiayicishijian", new Date());

        for (TongzhijiluEntity record : tongzhijiluService.selectList(wrapper)) {
            retryNotification(record);
        }
    }

    @Transactional
    public void retryNotification(TongzhijiluEntity record) {
        JiuzhentongzhiEntity notification = jiuzhentongzhiService.selectById(record.getTongzhiId());
        if (notification == null) {
            record.setSongdazhuangtai("已失效");
            tongzhijiluService.updateById(record);
            return;
        }

        record.setChongshicishu(record.getChongshicishu() + 1);
        record.setSongdashijian(new Date());

        try {
            boolean success = doSendNotification(notification, record.getTongzhileixing());
            
            if (success) {
                record.setSongdazhuangtai("发送成功");
                record.setCuowuxinxi(null);
                record.setXiayicishijian(null);
                notification.setSongdazhuangtai("发送成功");
                notification.setCuowuxinxi(null);
                notification.setChongshicishu(record.getChongshicishu());
            } else {
                record.setSongdazhuangtai("发送失败");
                record.setCuowuxinxi("发送失败，未知错误");
                notification.setCuowuxinxi("发送失败，未知错误");
                notification.setChongshicishu(record.getChongshicishu());
                if (record.getChongshicishu() < 5) {
                    record.setXiayicishijian(calculateNextRetryTime(record.getChongshicishu()));
                } else {
                    record.setXiayicishijian(null);
                }
            }
        } catch (Exception e) {
            record.setSongdazhuangtai("发送失败");
            record.setCuowuxinxi(e.getMessage() != null ? e.getMessage() : "系统异常");
            notification.setCuowuxinxi(e.getMessage() != null ? e.getMessage() : "系统异常");
            notification.setChongshicishu(record.getChongshicishu());
            if (record.getChongshicishu() < 5) {
                record.setXiayicishijian(calculateNextRetryTime(record.getChongshicishu()));
            } else {
                record.setXiayicishijian(null);
            }
        }

        tongzhijiluService.updateById(record);
        jiuzhentongzhiService.updateById(notification);
    }
}
