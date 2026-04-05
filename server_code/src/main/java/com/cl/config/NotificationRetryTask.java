package com.cl.config;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.TongzhijiluEntity;
import com.cl.service.NotificationSendService;
import com.cl.service.TongzhijiluService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NotificationRetryTask {

    @Autowired
    private TongzhijiluService tongzhijiluService;

    @Autowired
    private NotificationSendService notificationSendService;

    private static final int MAX_RETRY_TIMES = 3;

    @Scheduled(fixedDelay = 5 * 60 * 1000)
    public void retryFailedNotifications() {
        System.out.println("开始执行通知重试任务...");
        
        EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("songzhuangtai", "发送失败")
               .or()
               .eq("songzhuangtai", "重试失败")
               .lt("chongshicishu", MAX_RETRY_TIMES)
               .eq("chulizhuangtai", "待处理");
        
        List<TongzhijiluEntity> failedRecords = tongzhijiluService.selectList(wrapper);
        
        System.out.println("找到 " + failedRecords.size() + " 条需要重试的通知记录");
        
        for (TongzhijiluEntity record : failedRecords) {
            try {
                notificationSendService.retryNotification(record.getId());
                System.out.println("重试通知记录: " + record.getJilubianhao());
            } catch (Exception e) {
                System.err.println("重试通知失败: " + record.getJilubianhao() + ", 错误: " + e.getMessage());
            }
        }
        
        System.out.println("通知重试任务执行完成");
    }
}
