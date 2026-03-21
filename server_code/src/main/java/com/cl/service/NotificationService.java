package com.cl.service;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.TongzhiRecordEntity;
import com.cl.entity.YishengyuyueEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class NotificationService {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Autowired
    private TongzhiRecordService tongzhiRecordService;

    @Transactional
    public void createAndSendNotifications(YishengyuyueEntity yuyue) {
        String[] notificationTypes = {"预约成功通知", "就诊前一天提醒", "就诊当天提醒"};
        String[] notificationContents = {
            "您已成功预约就诊，请按时前往。",
            "明天是您的预约就诊日期，请做好准备。",
            "今天是您的预约就诊日期，请按时到达。"
        };

        for (int i = 0; i < notificationTypes.length; i++) {
            JiuzhentongzhiEntity tongzhi = new JiuzhentongzhiEntity();
            tongzhi.setTongzhibianhao(generateNotificationNo());
            tongzhi.setYishengzhanghao(yuyue.getYishengzhanghao());
            tongzhi.setDianhua(yuyue.getDianhua());
            tongzhi.setJiuzhenshijian(yuyue.getYuyueshijian());
            tongzhi.setTongzhishijian(new Date());
            tongzhi.setZhanghao(yuyue.getZhanghao());
            tongzhi.setShouji(yuyue.getShouji());
            tongzhi.setTongzhibeizhu(notificationContents[i]);
            tongzhi.setTongzhileixing(notificationTypes[i]);
            tongzhi.setYuyueId(yuyue.getId());
            tongzhi.setAddtime(new Date());
            
            jiuzhentongzhiService.insert(tongzhi);
            
            sendNotification(tongzhi);
        }
    }

    @Async
    public void sendNotification(JiuzhentongzhiEntity tongzhi) {
        TongzhiRecordEntity record = new TongzhiRecordEntity();
        record.setTongzhiId(tongzhi.getId());
        record.setTongzhibianhao(tongzhi.getTongzhibianhao());
        record.setZhanghao(tongzhi.getZhanghao());
        record.setShouji(tongzhi.getShouji());
        record.setTongzhileixing(tongzhi.getTongzhileixing());
        record.setChongshicishu(0);
        record.setAddtime(new Date());
        record.setZuihoufasongshijian(new Date());

        try {
            boolean success = doSendNotification(tongzhi);
            if (success) {
                record.setSongzhuangtai("成功");
                record.setShibaiyuanyin("");
            } else {
                record.setSongzhuangtai("失败");
                record.setShibaiyuanyin("发送失败");
            }
        } catch (Exception e) {
            record.setSongzhuangtai("失败");
            record.setShibaiyuanyin(e.getMessage());
        }

        tongzhiRecordService.insert(record);
    }

    private boolean doSendNotification(JiuzhentongzhiEntity tongzhi) {
        System.out.println("正在发送通知: " + tongzhi.getTongzhileixing() + " 给用户: " + tongzhi.getZhanghao());
        return true;
    }

    private String generateNotificationNo() {
        return "TZ" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }

    @Transactional
    public void retryFailedNotifications() {
        EntityWrapper<TongzhiRecordEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("songzhuangtai", "失败");
        wrapper.lt("chongshicishu", 5);
        
        List<TongzhiRecordEntity> failedRecords = tongzhiRecordService.selectList(wrapper);
        
        for (TongzhiRecordEntity record : failedRecords) {
            retryNotification(record);
        }
    }

    @Async
    public void retryNotification(TongzhiRecordEntity record) {
        JiuzhentongzhiEntity tongzhi = jiuzhentongzhiService.selectById(record.getTongzhiId());
        if (tongzhi == null) {
            return;
        }

        try {
            boolean success = doSendNotification(tongzhi);
            if (success) {
                record.setSongzhuangtai("成功");
                record.setShibaiyuanyin("");
            } else {
                record.setSongzhuangtai("失败");
                record.setShibaiyuanyin("重试发送失败");
            }
        } catch (Exception e) {
            record.setSongzhuangtai("失败");
            record.setShibaiyuanyin(e.getMessage());
        }
        
        record.setChongshicishu(record.getChongshicishu() + 1);
        record.setZuihoufasongshijian(new Date());
        tongzhiRecordService.updateById(record);
    }
}
