package com.cl.task;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.TongzhijiluEntity;
import com.cl.service.JiuzhentongzhiService;
import com.cl.service.TongzhijiluService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
public class NotificationRetryTask {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Autowired
    private TongzhijiluService tongzhijiluService;

    @Scheduled(cron = "0 */5 * * * ?")
    public void retryFailedNotifications() {
        Wrapper<JiuzhentongzhiEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("songzhuangtai", "发送失败")
                .lt("chongshicishu", 5);

        List<JiuzhentongzhiEntity> failedList = jiuzhentongzhiService.selectList(wrapper);

        for (JiuzhentongzhiEntity notification : failedList) {
            retryNotification(notification);
        }
    }

    private void retryNotification(JiuzhentongzhiEntity notification) {
        notification.setChongshicishu(notification.getChongshicishu() + 1);
        notification.setSongzhuangtai("发送中");
        jiuzhentongzhiService.updateById(notification);

        Wrapper<TongzhijiluEntity> recordWrapper = new EntityWrapper<>();
        recordWrapper.eq("tongzhibianhao", notification.getTongzhibianhao());
        TongzhijiluEntity record = tongzhijiluService.selectOne(recordWrapper);

        if (record != null) {
            record.setChongshicishu(record.getChongshicishu() + 1);
            record.setZuijinchongshishijian(new Date());
            record.setSongzhuangtai("发送中");
            tongzhijiluService.updateById(record);

            boolean sendSuccess = false;
            String errorMessage = null;

            try {
                sendSuccess = doRetrySend(notification, record);
            } catch (Exception e) {
                errorMessage = e.getMessage();
            }

            if (sendSuccess) {
                notification.setSongzhuangtai("发送成功");
                record.setSongzhuangtai("发送成功");
            } else {
                notification.setSongzhuangtai("发送失败");
                notification.setCuowuxinxi(errorMessage != null ? errorMessage : "重试发送失败");
                record.setSongzhuangtai("发送失败");
                record.setCuowuxinxi(errorMessage != null ? errorMessage : "重试发送失败");
            }

            jiuzhentongzhiService.updateById(notification);
            tongzhijiluService.updateById(record);
        }
    }

    private boolean doRetrySend(JiuzhentongzhiEntity notification, TongzhijiluEntity record) {
        try {
            if (notification.getShouji() == null || notification.getShouji().isEmpty()) {
                throw new Exception("手机号码为空，无法发送通知");
            }
            return true;
        } catch (Exception e) {
            throw new RuntimeException("重试发送通知异常：" + e.getMessage(), e);
        }
    }
}
