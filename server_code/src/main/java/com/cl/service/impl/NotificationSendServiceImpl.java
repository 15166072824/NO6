package com.cl.service.impl;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.TongzhijiluEntity;
import com.cl.service.JiuzhentongzhiService;
import com.cl.service.NotificationSendService;
import com.cl.service.TongzhijiluService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.UUID;

@Service
public class NotificationSendServiceImpl implements NotificationSendService {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Autowired
    private TongzhijiluService tongzhijiluService;

    private static final int MAX_RETRY_TIMES = 3;

    @Override
    @Transactional
    public boolean sendNotification(JiuzhentongzhiEntity notification) {
        boolean success = false;
        String errorInfo = null;
        
        try {
            success = doSendNotification(notification);
        } catch (Exception e) {
            errorInfo = e.getMessage();
            success = false;
        }

        TongzhijiluEntity record = createSendRecord(notification, 
                success ? "发送成功" : "发送失败", errorInfo);
        
        notification.setSongzhuangtai(success ? "发送成功" : "发送失败");
        notification.setChongshicishu(0);
        jiuzhentongzhiService.updateById(notification);

        return success;
    }

    @Override
    @Transactional
    public boolean retryNotification(Long recordId) {
        TongzhijiluEntity record = tongzhijiluService.selectById(recordId);
        if (record == null) {
            return false;
        }

        JiuzhentongzhiEntity notification = jiuzhentongzhiService.selectOne(
                new com.baomidou.mybatisplus.mapper.EntityWrapper<JiuzhentongzhiEntity>()
                        .eq("tongzhibianhao", record.getTongzhibianhao())
        );

        if (notification == null) {
            return false;
        }

        if (notification.getChongshicishu() >= MAX_RETRY_TIMES) {
            record.setSongzhuangtai("重试次数超限");
            record.setCuowuxinxi("已超过最大重试次数" + MAX_RETRY_TIMES + "次");
            tongzhijiluService.updateById(record);
            return false;
        }

        boolean success = false;
        String errorInfo = null;
        
        try {
            success = doSendNotification(notification);
        } catch (Exception e) {
            errorInfo = e.getMessage();
            success = false;
        }

        int retryCount = notification.getChongshicishu() + 1;
        
        record.setSongzhuangtai(success ? "重试成功" : "重试失败");
        record.setCuowuxinxi(errorInfo);
        record.setChongshicishu(retryCount);
        record.setSongshijian(new Date());
        tongzhijiluService.updateById(record);

        notification.setChongshicishu(retryCount);
        notification.setSongzhuangtai(success ? "发送成功" : "发送失败");
        jiuzhentongzhiService.updateById(notification);

        return success;
    }

    @Override
    public TongzhijiluEntity createSendRecord(JiuzhentongzhiEntity notification, String status, String errorInfo) {
        TongzhijiluEntity record = new TongzhijiluEntity();
        record.setJilubianhao(UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        record.setTongzhibianhao(notification.getTongzhibianhao());
        record.setZhanghao(notification.getZhanghao());
        record.setShouji(notification.getShouji());
        record.setSongfangshi("系统通知");
        record.setSongzhuangtai(status);
        record.setChongshicishu(0);
        record.setSongshijian(new Date());
        record.setCuowuxinxi(errorInfo);
        record.setChulizhuangtai("待处理");
        record.setAddtime(new Date());
        tongzhijiluService.insert(record);
        return record;
    }

    private boolean doSendNotification(JiuzhentongzhiEntity notification) {
        System.out.println("正在发送就诊通知给用户: " + notification.getZhanghao());
        System.out.println("通知内容: " + notification.getTongzhibeizhu());
        System.out.println("就诊时间: " + notification.getJiuzhenshijian());
        
        return true;
    }
}
