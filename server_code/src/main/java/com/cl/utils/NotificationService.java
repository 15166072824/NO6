package com.cl.utils;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.TongzhisongjiluEntity;
import com.cl.service.JiuzhentongzhiService;
import com.cl.service.TongzhisongjiluService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Date;

@Component
public class NotificationService {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Autowired
    private TongzhisongjiluService tongzhisongjiluService;

    public void sendNotification(JiuzhentongzhiEntity notification) {
        String status = "待发送";
        String errorMsg = "";
        int retryCount = 0;
        
        try {
            status = "发送中";
            updateNotificationStatus(notification, status);
            
            sendNotificationLogic(notification);
            
            status = "发送成功";
            errorMsg = "";
            
        } catch (Exception e) {
            status = "发送失败";
            errorMsg = e.getMessage();
            retryCount = 1;
        } finally {
            updateNotificationStatus(notification, status);
            recordSendLog(notification, status, errorMsg, retryCount, null);
        }
    }

    public boolean retryNotification(TongzhisongjiluEntity sendLog) {
        JiuzhentongzhiEntity notification = jiuzhentongzhiService.selectOne(
            new com.baomidou.mybatisplus.mapper.EntityWrapper<JiuzhentongzhiEntity>()
                .eq("tongzhibianhao", sendLog.getTongzhibianhao())
        );
        
        if (notification == null) {
            return false;
        }
        
        String status = "重试中";
        String errorMsg = "";
        int retryCount = sendLog.getChongshicishu() + 1;
        
        try {
            sendNotificationLogic(notification);
            status = "发送成功";
            errorMsg = "";
            updateNotificationStatus(notification, status);
            updateSendLog(sendLog, status, errorMsg, retryCount, null);
            return true;
            
        } catch (Exception e) {
            status = "发送失败";
            errorMsg = e.getMessage();
            
            Calendar cal = Calendar.getInstance();
            cal.setTime(new Date());
            cal.add(Calendar.MINUTE, 30 * retryCount);
            Date nextSendTime = cal.getTime();
            
            updateSendLog(sendLog, status, errorMsg, retryCount, nextSendTime);
            return false;
        }
    }

    private void sendNotificationLogic(JiuzhentongzhiEntity notification) {
        System.out.println("正在发送就诊通知: " + notification.getTongzhibianhao());
        System.out.println("接收人: " + notification.getZhanghao() + " (" + notification.getShouji() + ")");
        System.out.println("就诊时间: " + notification.getJiuzhenshijian());
        
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void updateNotificationStatus(JiuzhentongzhiEntity notification, String status) {
        notification.setSongzhizhuangtai(status);
        jiuzhentongzhiService.updateById(notification);
    }

    private void recordSendLog(JiuzhentongzhiEntity notification, String status, String errorMsg, int retryCount, Date nextSendTime) {
        TongzhisongjiluEntity sendLog = new TongzhisongjiluEntity();
        sendLog.setTongzhibianhao(notification.getTongzhibianhao());
        sendLog.setYishengzhanghao(notification.getYishengzhanghao());
        sendLog.setZhanghao(notification.getZhanghao());
        sendLog.setShouji(notification.getShouji());
        sendLog.setSongzhizhuangtai(status);
        sendLog.setCuowuxinxi(errorMsg);
        sendLog.setChongshicishu(retryCount);
        sendLog.setSongshishijian(new Date());
        sendLog.setXiayicisongshishijian(nextSendTime);
        tongzhisongjiluService.insert(sendLog);
    }

    private void updateSendLog(TongzhisongjiluEntity sendLog, String status, String errorMsg, int retryCount, Date nextSendTime) {
        sendLog.setSongzhizhuangtai(status);
        sendLog.setCuowuxinxi(errorMsg);
        sendLog.setChongshicishu(retryCount);
        sendLog.setXiayicisongshishijian(nextSendTime);
        sendLog.setSongshishijian(new Date());
        tongzhisongjiluService.updateById(sendLog);
    }
}
