package com.cl.task;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.service.JiuzhentongzhiService;
import com.baomidou.mybatisplus.mapper.EntityWrapper;

import java.util.Date;
import java.util.List;

/**
 * 就诊通知定时任务
 * 用于处理通知发送失败的重试
 */
@Component
public class JiuzhenTongzhiTask {
    
    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;
    
    /**
     * 每30分钟重试一次发送失败的通知
     * 重试次数不超过3次
     */
    @Scheduled(cron = "0 0/30 * * * ?")
    @Transactional
    public void retryFailedNotifications() {
        // 查询发送失败且重试次数小于3次的通知
        EntityWrapper<JiuzhentongzhiEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("fasongzhuangtai", 2) // 发送失败
               .lt("chongshicishu", 3); // 重试次数小于3次
        
        List<JiuzhentongzhiEntity> failedNotifications = jiuzhentongzhiService.selectList(wrapper);
        
        for (JiuzhentongzhiEntity notification : failedNotifications) {
            try {
                // TODO: 调用实际的短信发送服务
                
                // 如果发送成功，更新状态
                notification.setFasongzhuangtai(1); // 发送成功
                notification.setChongshicishu(notification.getChongshicishu() + 1);
                notification.setZuihouchongshitime(new Date());
                notification.setShibaoyuanyin(null); // 清空失败原因
                
                jiuzhentongzhiService.updateById(notification);
            } catch (Exception e) {
                // 如果发送仍然失败，更新重试次数和最后重试时间
                notification.setChongshicishu(notification.getChongshicishu() + 1);
                notification.setZuihouchongshitime(new Date());
                notification.setShibaoyuanyin("重试失败：" + e.getMessage());
                
                jiuzhentongzhiService.updateById(notification);
            }
        }
    }
}