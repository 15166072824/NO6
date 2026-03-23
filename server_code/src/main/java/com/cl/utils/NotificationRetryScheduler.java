package com.cl.utils;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.TongzhisongjiluEntity;
import com.cl.service.TongzhisongjiluService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
public class NotificationRetryScheduler {

    @Autowired
    private TongzhisongjiluService tongzhisongjiluService;

    @Scheduled(fixedRate = 5 * 60 * 1000)
    public void retryFailedNotifications() {
        EntityWrapper<TongzhisongjiluEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("songzhuangtai", "发送失败");
        wrapper.lt("chongshi", 5);
        
        List<TongzhisongjiluEntity> failedRecords = tongzhisongjiluService.selectList(wrapper);
        
        for (TongzhisongjiluEntity record : failedRecords) {
            try {
                record.setChongshi(record.getChongshi() + 1);
                record.setZuihoufasong(new Date());
                record.setSongzhuangtai("发送成功");
                record.setCuowuxinxi("");
            } catch (Exception e) {
                record.setSongzhuangtai("发送失败");
                record.setCuowuxinxi(e.getMessage());
            }
            tongzhisongjiluService.updateById(record);
        }
    }
}
