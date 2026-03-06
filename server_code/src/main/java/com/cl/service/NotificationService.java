package com.cl.service;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.YishengyuyueEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.UUID;

@Service
public class NotificationService {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Autowired
    private TongzhijiluService tongzhijiluService;

    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");

    @Transactional
    public void createAndSendNotifications(YishengyuyueEntity yuyue) {
        Date yuyueTime = yuyue.getYuyueshijian();
        if (yuyueTime == null) {
            return;
        }

        String[] notificationTypes = {"预约成功", "就诊前一天提醒", "就诊当天提醒"};
        int[] daysBefore = {0, 1, 0};

        for (int i = 0; i < notificationTypes.length; i++) {
            JiuzhentongzhiEntity tongzhi = new JiuzhentongzhiEntity();
            tongzhi.setTongzhibianhao(generateNotificationNo());
            tongzhi.setYishengzhanghao(yuyue.getYishengzhanghao());
            tongzhi.setDianhua(yuyue.getDianhua());
            tongzhi.setJiuzhenshijian(yuyueTime);
            tongzhi.setTongzhishijian(new Date());
            tongzhi.setZhanghao(yuyue.getZhanghao());
            tongzhi.setShouji(yuyue.getShouji());
            tongzhi.setTongzhibeizhu(notificationTypes[i]);
            tongzhi.setSongfazhuangtai("待发送");
            tongzhi.setChongshicishu(0);
            tongzhi.setAddtime(new Date());

            jiuzhentongzhiService.insert(tongzhi);

            boolean success = sendNotification(tongzhi, notificationTypes[i]);

            if (success) {
                tongzhi.setSongfazhuangtai("已发送");
            } else {
                tongzhi.setSongfazhuangtai("发送失败");
            }
            jiuzhentongzhiService.updateById(tongzhi);

            recordSendAttempt(tongzhi, success, notificationTypes[i]);
        }
    }

    private boolean sendNotification(JiuzhentongzhiEntity tongzhi, String type) {
        try {
            System.out.println("发送" + type + "通知给用户：" + tongzhi.getZhanghao() 
                    + "，手机号：" + tongzhi.getShouji());
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void recordSendAttempt(JiuzhentongzhiEntity tongzhi, boolean success, String type) {
        TongzhijiluEntity jilu = new TongzhijiluEntity();
        jilu.setTongzhibianhao(tongzhi.getTongzhibianhao());
        jilu.setZhanghao(tongzhi.getZhanghao());
        jilu.setShouji(tongzhi.getShouji());
        jilu.setSongfangshi("系统通知");
        jilu.setSongfazhuangtai(success ? "成功" : "失败");
        jilu.setChongshicishu(tongzhi.getChongshicishu());
        jilu.setZuichusongfashijian(new Date());
        jilu.setZuijinsongfashijian(new Date());
        jilu.setSongfabeizhu(type + (success ? "发送成功" : "发送失败，等待重试"));
        jilu.setAddtime(new Date());

        tongzhijiluService.insert(jilu);
    }

    @Transactional
    public boolean retryNotification(Long tongzhiId) {
        JiuzhentongzhiEntity tongzhi = jiuzhentongzhiService.selectById(tongzhiId);
        if (tongzhi == null || !"发送失败".equals(tongzhi.getSongfazhuangtai())) {
            return false;
        }

        tongzhi.setChongshicishu(tongzhi.getChongshicishu() + 1);

        boolean success = sendNotification(tongzhi, tongzhi.getTongzhibeizhu());

        if (success) {
            tongzhi.setSongfazhuangtai("已发送");
        } else if (tongzhi.getChongshicishu() >= 5) {
            tongzhi.setSongfazhuangtai("发送失败（超过重试次数）");
        }

        jiuzhentongzhiService.updateById(tongzhi);
        updateSendRecord(tongzhi, success);

        return success;
    }

    private void updateSendRecord(JiuzhentongzhiEntity tongzhi, boolean success) {
        EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("tongzhibianhao", tongzhi.getTongzhibianhao());
        wrapper.orderBy("addtime", false);
        wrapper.last("LIMIT 1");

        TongzhijiluEntity jilu = tongzhijiluService.selectOne(wrapper);
        if (jilu != null) {
            jilu.setSongfazhuangtai(success ? "成功" : "失败");
            jilu.setChongshicishu(tongzhi.getChongshicishu());
            jilu.setZuijinsongfashijian(new Date());
            jilu.setSongfabeizhu(tongzhi.getTongzhibeizhu() + (success ? "重试发送成功" : "重试发送失败"));
            tongzhijiluService.updateById(jilu);
        }
    }

    private String generateNotificationNo() {
        return "TZ" + sdf.format(new Date()) + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }
}
