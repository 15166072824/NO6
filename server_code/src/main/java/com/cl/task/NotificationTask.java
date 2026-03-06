package com.cl.task;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.TongzhijiluEntity;
import com.cl.service.TongzhijiluService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
public class NotificationTask {

    @Autowired
    private TongzhijiluService tongzhijiluService;

    @Scheduled(cron = "0 */5 * * * ?")
    public void retryFailedNotifications() {
        System.out.println("开始执行通知重试任务...");
        
        EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("zhuangtai", "失败")
                .lt("chongshicishu", 5);
        
        List<TongzhijiluEntity> failedList = tongzhijiluService.selectList(wrapper);
        
        for (TongzhijiluEntity record : failedList) {
            try {
                boolean success = sendNotification(record);
                record.setChongshicishu(record.getChongshicishu() + 1);
                record.setZuizhongxinshijian(new Date());
                
                if (success) {
                    record.setZhuangtai("成功");
                    record.setCuowuxinxi("");
                } else if (record.getChongshicishu() >= 5) {
                    record.setZhuangtai("已放弃");
                    record.setCuowuxinxi("重试次数达到上限，已放弃发送");
                }
                
                tongzhijiluService.updateById(record);
            } catch (Exception e) {
                System.err.println("处理通知失败: " + record.getId() + ", 错误: " + e.getMessage());
            }
        }
        
        System.out.println("通知重试任务执行完成");
    }

    private boolean sendNotification(TongzhijiluEntity record) {
        try {
            System.out.println("发送通知: ID=" + record.getId() + 
                             ", 类型=" + record.getTongzhileixing() + 
                             ", 手机=" + record.getShouji());
            return true;
        } catch (Exception e) {
            System.err.println("发送通知异常: " + e.getMessage());
            return false;
        }
    }
}
