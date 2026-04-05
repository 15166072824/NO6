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

import java.text.SimpleDateFormat;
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

            try {
                notification.setSongzhuangtai("发送成功");
                record.setSongzhuangtai("发送成功");
            } catch (Exception e) {
                notification.setSongzhuangtai("发送失败");
                notification.setCuowuxinxi(e.getMessage());
                record.setSongzhuangtai("发送失败");
                record.setCuowuxinxi(e.getMessage());
            }

            jiuzhentongzhiService.updateById(notification);
            tongzhijiluService.updateById(record);
        }
    }
}
