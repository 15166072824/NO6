package com.cl.service;

import com.cl.entity.TongzhijiluEntity;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 通知发送服务
 * 负责处理通知的发送、状态跟踪和重试逻辑
 * @author 
 * @email 
 * @date 2025-03-08
 */
@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Autowired
    private TongzhijiluService tongzhijiluService;

    /**
     * 发送所有待发送的通知
     * 查询状态为"待发送"或"待重试"的通知记录，并逐个发送
     */
    public void sendPendingNotifications() {
        EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
        wrapper.in("songzhuangtai", Arrays.asList("待发送", "待重试"));
        List<TongzhijiluEntity> pendingList = tongzhijiluService.selectList(wrapper);

        for (TongzhijiluEntity record : pendingList) {
            sendNotification(record);
        }
    }

    /**
     * 发送单条通知
     * 更新通知状态为发送中，执行发送逻辑，然后更新为成功或失败状态
     * @param record 通知记录实体
     */
    public void sendNotification(TongzhijiluEntity record) {
        try {
            record.setSongzhuangtai("发送中");
            record.setSongcishu(record.getSongcishu() + 1);
            record.setZuohoushijian(new Date());
            tongzhijiluService.updateById(record);

            boolean success = doSendNotification(record);

            if (success) {
                record.setSongzhuangtai("已发送");
                record.setCuowuxinxi("");
            } else {
                record.setSongzhuangtai("发送失败");
                record.setCuowuxinxi("发送失败，请重试");
            }
            tongzhijiluService.updateById(record);

        } catch (Exception e) {
            logger.error("发送通知失败", e);
            record.setSongzhuangtai("发送失败");
            record.setCuowuxinxi(e.getMessage());
            tongzhijiluService.updateById(record);
        }
    }

    /**
     * 实际的通知发送逻辑
     * 这是一个模拟方法，实际使用时需要替换为真实的通知发送方式
     * 如短信、邮件、站内消息等
     * @param record 通知记录实体
     * @return 发送是否成功
     */
    private boolean doSendNotification(TongzhijiluEntity record) {
        logger.info("正在发送通知: 用户={}, 内容={}", record.getZhanghao(), record.getTongzhineirong());
        
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        return true;
    }

    /**
     * 重试发送失败的通知
     * 查询状态为"发送失败"且重试次数小于5次的通知，标记为待重试后重新发送
     */
    public void retryFailedNotifications() {
        EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("songzhuangtai", "发送失败");
        wrapper.lt("songcishu", 5);
        List<TongzhijiluEntity> failedList = tongzhijiluService.selectList(wrapper);

        for (TongzhijiluEntity record : failedList) {
            record.setSongzhuangtai("待重试");
            tongzhijiluService.updateById(record);
            sendNotification(record);
        }
    }
}
