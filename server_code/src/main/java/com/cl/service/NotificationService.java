package com.cl.service;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.YishengyuyueEntity;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Autowired
    private TongzhijiluService tongzhijiluService;

    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public void createAndSendNotifications(YishengyuyueEntity yuyue) {
        String[] notificationTypes = {"预约确认", "就诊前1天", "就诊前2小时", "就诊当天"};

        for (String type : notificationTypes) {
            JiuzhentongzhiEntity tongzhi = new JiuzhentongzhiEntity();
            tongzhi.setTongzhibianhao(generateNotificationNo());
            tongzhi.setYishengzhanghao(yuyue.getYishengzhanghao());
            tongzhi.setDianhua(yuyue.getDianhua());
            tongzhi.setJiuzhenshijian(yuyue.getYuyueshijian());
            tongzhi.setTongzhishijian(new Date());
            tongzhi.setZhanghao(yuyue.getZhanghao());
            tongzhi.setShouji(yuyue.getShouji());
            tongzhi.setTongzhibeizhu(generateNotificationContent(type, yuyue));
            tongzhi.setTongzhileixing(type);
            tongzhi.setSongshizhuangtai("待发送");
            tongzhi.setChongshicishu(0);
            tongzhi.setYuyueid(yuyue.getId());
            tongzhi.setYuyuebianhao(yuyue.getYuyuebianhao());
            tongzhi.setAddtime(new Date());

            jiuzhentongzhiService.insert(tongzhi);

            boolean sent = sendNotification(tongzhi);
            if (sent) {
                tongzhi.setSongshizhuangtai("已发送");
            } else {
                tongzhi.setSongshizhuangtai("发送失败");
            }
            jiuzhentongzhiService.updateById(tongzhi);

            recordNotificationLog(tongzhi, sent, null);
        }
    }

    private boolean sendNotification(JiuzhentongzhiEntity tongzhi) {
        try {
            System.out.println("正在发送通知: " + tongzhi.getTongzhibianhao() + ", 类型: " + tongzhi.getTongzhileixing() + ", 接收人: " + tongzhi.getShouji());
            System.out.println("通知内容: " + tongzhi.getTongzhibeizhu());
            return true;
        } catch (Exception e) {
            System.err.println("通知发送失败: " + e.getMessage());
            return false;
        }
    }

    public boolean retryNotification(Long tongzhiId) {
        JiuzhentongzhiEntity tongzhi = jiuzhentongzhiService.selectById(tongzhiId);
        if (tongzhi == null) {
            return false;
        }

        if (!"发送失败".equals(tongzhi.getSongshizhuangtai())) {
            return false;
        }

        tongzhi.setChongshicishu(tongzhi.getChongshicishu() + 1);

        boolean sent = sendNotification(tongzhi);
        if (sent) {
            tongzhi.setSongshizhuangtai("已发送");
        }
        jiuzhentongzhiService.updateById(tongzhi);

        recordNotificationLog(tongzhi, sent, "重试发送");
        return sent;
    }

    private void recordNotificationLog(JiuzhentongzhiEntity tongzhi, boolean sent, String remark) {
        TongzhijiluEntity jilu = new TongzhijiluEntity();
        jilu.setJilubianhao(generateLogNo());
        jilu.setTongzhiid(tongzhi.getId());
        jilu.setTongzhibianhao(tongzhi.getTongzhibianhao());
        jilu.setZhanghao(tongzhi.getZhanghao());
        jilu.setShouji(tongzhi.getShouji());
        jilu.setTongzhileixing(tongzhi.getTongzhileixing());
        jilu.setSongshizhuangtai(sent ? "成功" : "失败");
        jilu.setSongshicishu(tongzhi.getChongshicishu() + 1);
        jilu.setSongshishijian(sdf.format(new Date()));
        jilu.setCuowuxinxi(remark);
        jilu.setChulizhuangtai(sent ? "已处理" : "待处理");
        jilu.setAddtime(new Date());

        tongzhijiluService.insert(jilu);
    }

    private String generateNotificationContent(String type, YishengyuyueEntity yuyue) {
        String content = "";
        switch (type) {
            case "预约确认":
                content = "【预约确认】尊敬的用户，您已成功预约" + yuyue.getYuyueshijian() + "的就诊，预约编号：" + yuyue.getYuyuebianhao();
                break;
            case "就诊前1天":
                content = "【就诊提醒】尊敬的用户，您预约的就诊时间为明天 " + yuyue.getYuyueshijian() + "，请准时就诊！";
                break;
            case "就诊前2小时":
                content = "【就诊提醒】尊敬的用户，您预约的就诊还有2小时开始，时间：" + yuyue.getYuyueshijian() + "，请做好准备！";
                break;
            case "就诊当天":
                content = "【就诊当天】尊敬的用户，今天是您的就诊日，时间：" + yuyue.getYuyueshijian() + "，祝您就诊顺利！";
                break;
        }
        return content;
    }

    private String generateNotificationNo() {
        return "TZ" + System.currentTimeMillis();
    }

    private String generateLogNo() {
        return "JL" + System.currentTimeMillis();
    }
}
