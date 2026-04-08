package com.cl.task;

import com.cl.entity.TongzhijiluEntity;
import com.cl.service.TongzhijiluService;
import com.cl.service.TongzhiService;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * 通知定时任务
 * 负责定时发送通知和重试失败的通知
 */
@Component
public class TongzhiTask {

    @Autowired
    private TongzhijiluService tongzhijiluService;

    @Autowired
    private TongzhiService tongzhiService;

    /**
     * 每分钟检查一次，发送到时间的通知
     */
    @Scheduled(cron = "0 * * * * ?")
    public void sendScheduledNotifications() {
        try {
            // 查询待发送且计划发送时间已到的通知
            EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
            wrapper.eq("fasongzhuangtai", TongzhiService.FASONG_STATUS_PENDING);
            wrapper.le("jihuafasongshijian", new Date());

            List<TongzhijiluEntity> list = tongzhijiluService.selectList(wrapper);

            for (TongzhijiluEntity tongzhi : list) {
                try {
                    boolean success = tongzhiService.sendNotification(tongzhi);
                    if (!success) {
                        System.out.println("通知发送失败，ID: " + tongzhi.getId());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 每5分钟重试一次发送失败的通知
     */
    @Scheduled(cron = "0 0/5 * * * ?")
    public void retryFailedNotifications() {
        try {
            tongzhiService.retryFailedNotifications();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 每天凌晨清理过期的待发送通知（就诊时间已过的通知）
     */
    @Scheduled(cron = "0 0 0 * * ?")
    public void cleanExpiredNotifications() {
        try {
            // 查询就诊时间已过但仍待发送的通知
            EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
            wrapper.eq("fasongzhuangtai", TongzhiService.FASONG_STATUS_PENDING);
            wrapper.lt("jiuzhenshijian", new Date());

            List<TongzhijiluEntity> list = tongzhijiluService.selectList(wrapper);

            for (TongzhijiluEntity tongzhi : list) {
                tongzhi.setFasongzhuangtai(TongzhiService.FASONG_STATUS_FAILED);
                tongzhi.setShibaiyuanyin("就诊时间已过，通知失效");
                tongzhijiluService.updateById(tongzhi);
            }

            if (!list.isEmpty()) {
                System.out.println("清理了 " + list.size() + " 条过期通知");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
