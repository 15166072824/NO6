
package com.cl.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.service.JiuzhentongzhiService;
import com.cl.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Override
    @Transactional
    public void createAllNotifications(YishengyuyueEntity yuyue) {
        Date yuyueshijian = yuyue.getYuyueshijian();
        if (yuyueshijian == null) {
            yuyueshijian = new Date();
        }

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(yuyueshijian);

        // 1. 预约成功通知（立即发送）
        JiuzhentongzhiEntity successNotification = createNotification(
                yuyue,
                1,
                new Date(),
                "预约成功通知"
        );
        jiuzhentongzhiService.insert(successNotification);

        // 2. 就诊前1天提醒
        calendar.setTime(yuyueshijian);
        calendar.add(Calendar.DAY_OF_MONTH, -1);
        JiuzhentongzhiEntity day1Notification = createNotification(
                yuyue,
                2,
                calendar.getTime(),
                "就诊前1天提醒"
        );
        jiuzhentongzhiService.insert(day1Notification);

        // 3. 就诊前2小时提醒
        calendar.setTime(yuyueshijian);
        calendar.add(Calendar.HOUR_OF_DAY, -2);
        JiuzhentongzhiEntity hour2Notification = createNotification(
                yuyue,
                3,
                calendar.getTime(),
                "就诊前2小时提醒"
        );
        jiuzhentongzhiService.insert(hour2Notification);
    }

    private JiuzhentongzhiEntity createNotification(YishengyuyueEntity yuyue, Integer type, Date tongzhishijian, String beizhu) {
        JiuzhentongzhiEntity tongzhi = new JiuzhentongzhiEntity();
        tongzhi.setTongzhibianhao(UUID.randomUUID().toString().substring(0, 20));
        tongzhi.setYishengzhanghao(yuyue.getYishengzhanghao());
        tongzhi.setDianhua(yuyue.getDianhua());
        tongzhi.setJiuzhenshijian(yuyue.getYuyueshijian());
        tongzhi.setTongzhishijian(tongzhishijian);
        tongzhi.setZhanghao(yuyue.getZhanghao());
        tongzhi.setShouji(yuyue.getShouji());
        tongzhi.setTongzhibeizhu(beizhu);
        tongzhi.setAddtime(new Date());
        tongzhi.setTongzhizhuangtai(0); // 待发送
        tongzhi.setFasongzhuangtai(0); // 未接收
        tongzhi.setChongshicishu(0); // 重试次数
        tongzhi.setYuyueid(yuyue.getId());
        tongzhi.setTongzhileixing(type);
        return tongzhi;
    }

    @Override
    @Transactional
    public boolean sendNotification(JiuzhentongzhiEntity tongzhi) {
        try {
            tongzhi.setZuihoufasongshijian(new Date());
            
            boolean sendSuccess = simulateSendNotification(tongzhi);

            if (sendSuccess) {
                tongzhi.setTongzhizhuangtai(1); // 已发送
                tongzhi.setFasongzhuangtai(1); // 已接收
                tongzhi.setShibaiyuanyin(null);
            } else {
                tongzhi.setTongzhizhuangtai(2); // 发送失败
                tongzhi.setChongshicishu(tongzhi.getChongshicishu() + 1);
                tongzhi.setShibaiyuanyin("发送失败");
            }
            
            jiuzhentongzhiService.updateById(tongzhi);
            return sendSuccess;
        } catch (Exception e) {
            tongzhi.setTongzhizhuangtai(2);
            tongzhi.setChongshicishu(tongzhi.getChongshicishu() + 1);
            tongzhi.setShibaiyuanyin(e.getMessage());
            tongzhi.setZuihoufasongshijian(new Date());
            jiuzhentongzhiService.updateById(tongzhi);
            return false;
        }
    }

    private boolean simulateSendNotification(JiuzhentongzhiEntity tongzhi) {
        return true;
    }

    @Override
    @Transactional
    public void retryFailedNotifications() {
        EntityWrapper&lt;JiuzhentongzhiEntity&gt; wrapper = new EntityWrapper&lt;&gt;();
        wrapper.eq("tongzhizhuangtai", 2);
        wrapper.lt("chongshicishu", 5);
        
        List&lt;JiuzhentongzhiEntity&gt; failedList = jiuzhentongzhiService.selectList(wrapper);
        
        for (JiuzhentongzhiEntity tongzhi : failedList) {
            sendNotification(tongzhi);
        }
    }

    @Override
    public List&lt;JiuzhentongzhiEntity&gt; getFailedNotifications() {
        EntityWrapper&lt;JiuzhentongzhiEntity&gt; wrapper = new EntityWrapper&lt;&gt;();
        wrapper.eq("tongzhizhuangtai", 2);
        return jiuzhentongzhiService.selectList(wrapper);
    }

    @Override
    @Transactional
    public boolean retryNotification(Long id) {
        JiuzhentongzhiEntity tongzhi = jiuzhentongzhiService.selectById(id);
        if (tongzhi != null) {
            return sendNotification(tongzhi);
        }
        return false;
    }
}
