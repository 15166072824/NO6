package com.cl.service.impl;

import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.service.NotificationService;
import com.cl.service.TongzhijiluService;
import com.baomidou.mybatisplus.mapper.EntityWrapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 通知服务实现类
 */
@Service("notificationService")
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private TongzhijiluService tongzhijiluService;

    private static final int MAX_RETRY_COUNT = 3;
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    @Override
    @Transactional
    public void sendAllNotificationsAfterApproval(YishengyuyueEntity yuyue) {
        if (yuyue == null || yuyue.getYuyueshijian() == null) {
            return;
        }

        Date yuyueTime = yuyue.getYuyueshijian();
        Date now = new Date();

        // 1. 立即发送预约成功通知
        String successContent = generateNotificationContent(1, yuyue);
        TongzhijiluEntity successRecord = createNotificationRecord(
                yuyue.getYuyuebianhao(),
                yuyue.getYishengzhanghao(),
                yuyue.getZhanghao(),
                1, // 预约成功通知
                successContent,
                now
        );
        // 立即发送
        sendNotificationImmediately(successRecord);

        // 2. 创建就诊前24小时提醒
        Date before24Hour = calculateTimeBefore(yuyueTime, 24);
        if (before24Hour.after(now)) {
            String before24Content = generateNotificationContent(2, yuyue);
            TongzhijiluEntity before24Record = createNotificationRecord(
                    yuyue.getYuyuebianhao(),
                    yuyue.getYishengzhanghao(),
                    yuyue.getZhanghao(),
                    2, // 就诊前24小时提醒
                    before24Content,
                    before24Hour
            );
            // 如果计划发送时间已过期，立即发送
            if (before24Hour.before(now)) {
                sendNotificationImmediately(before24Record);
            }
        }

        // 3. 创建就诊前1小时提醒
        Date before1Hour = calculateTimeBefore(yuyueTime, 1);
        if (before1Hour.after(now)) {
            String before1Content = generateNotificationContent(3, yuyue);
            TongzhijiluEntity before1Record = createNotificationRecord(
                    yuyue.getYuyuebianhao(),
                    yuyue.getYishengzhanghao(),
                    yuyue.getZhanghao(),
                    3, // 就诊前1小时提醒
                    before1Content,
                    before1Hour
            );
            // 如果计划发送时间已过期，立即发送
            if (before1Hour.before(now)) {
                sendNotificationImmediately(before1Record);
            }
        }

        // 4. 创建就诊开始提醒
        String startContent = generateNotificationContent(4, yuyue);
        TongzhijiluEntity startRecord = createNotificationRecord(
                yuyue.getYuyuebianhao(),
                yuyue.getYishengzhanghao(),
                yuyue.getZhanghao(),
                4, // 就诊开始提醒
                startContent,
                yuyueTime
        );
        // 如果预约时间已过期，立即发送
        if (yuyueTime.before(now)) {
            sendNotificationImmediately(startRecord);
        }
    }

    @Override
    public TongzhijiluEntity createNotificationRecord(String yuyuebianhao, String yishengzhanghao, String zhanghao,
                                                       Integer tongzhileixing, String tongzhineirong, Date jihuafasongshijian) {
        TongzhijiluEntity record = new TongzhijiluEntity();
        record.setYuyuebianhao(yuyuebianhao);
        record.setYishengzhanghao(yishengzhanghao);
        record.setZhanghao(zhanghao);
        record.setTongzhileixing(tongzhileixing);
        record.setTongzhineirong(tongzhineirong);
        record.setJihuafasongshijian(jihuafasongshijian);
        record.setFasongzhuangtai(0); // 待发送
        record.setChongshicishu(0);
        record.setJieshouzhuangtai(0); // 未接收
        record.setAddtime(new Date());

        tongzhijiluService.insert(record);
        return record;
    }

    @Override
    public boolean sendNotificationImmediately(TongzhijiluEntity record) {
        if (record == null) {
            return false;
        }

        try {
            // 模拟发送通知（实际项目中这里调用短信网关、推送服务等）
            boolean sendSuccess = simulateSendNotification(record);

            if (sendSuccess) {
                record.setFasongzhuangtai(1); // 发送成功
                record.setShijifasongshijian(new Date());
                record.setShibaiyuanyin(null);
            } else {
                record.setFasongzhuangtai(2); // 发送失败
                record.setShibaiyuanyin("发送失败，网络异常或服务不可用");
            }

            record.setChongshicishu(record.getChongshicishu() + 1);
            tongzhijiluService.updateById(record);

            return sendSuccess;
        } catch (Exception e) {
            record.setFasongzhuangtai(2); // 发送失败
            record.setShibaiyuanyin(e.getMessage());
            record.setChongshicishu(record.getChongshicishu() + 1);
            tongzhijiluService.updateById(record);
            return false;
        }
    }

    @Override
    public String generateNotificationContent(Integer tongzhileixing, YishengyuyueEntity yuyue) {
        String typeName = getNotificationTypeName(tongzhileixing);
        String timeStr = DATE_FORMAT.format(yuyue.getYuyueshijian());

        switch (tongzhileixing) {
            case 1:
                return String.format("【%s】您的预约已成功！预约编号：%s，医生：%s，就诊时间：%s。请按时就诊。",
                        typeName, yuyue.getYuyuebianhao(), yuyue.getYishengzhanghao(), timeStr);
            case 2:
                return String.format("【%s】提醒您：您预约的就诊将在24小时后（%s）开始，医生：%s，请提前做好准备。",
                        typeName, timeStr, yuyue.getYishengzhanghao());
            case 3:
                return String.format("【%s】提醒您：您预约的就诊将在1小时后（%s）开始，医生：%s，请尽快前往医院。",
                        typeName, timeStr, yuyue.getYishengzhanghao());
            case 4:
                return String.format("【%s】您预约的就诊时间已到！医生：%s，请立即前往就诊。",
                        typeName, yuyue.getYishengzhanghao());
            default:
                return String.format("【系统通知】您的预约信息：%s，就诊时间：%s",
                        yuyue.getYuyuebianhao(), timeStr);
        }
    }

    @Override
    public String getNotificationTypeName(Integer tongzhileixing) {
        switch (tongzhileixing) {
            case 1:
                return "预约成功通知";
            case 2:
                return "就诊前24小时提醒";
            case 3:
                return "就诊前1小时提醒";
            case 4:
                return "就诊开始提醒";
            default:
                return "系统通知";
        }
    }

    @Override
    public void processScheduledNotifications() {
        // 查询所有待发送且计划发送时间已到的通知
        EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("fasongzhuangtai", 0); // 待发送
        wrapper.le("jihuafasongshijian", new Date()); // 计划发送时间已到

        List<TongzhijiluEntity> pendingList = tongzhijiluService.selectList(wrapper);

        for (TongzhijiluEntity record : pendingList) {
            sendNotificationImmediately(record);
        }
    }

    @Override
    public void processRetryNotifications() {
        // 查询需要重试的通知（发送失败且重试次数小于最大值）
        List<TongzhijiluEntity> retryList = tongzhijiluService.selectRetryList(MAX_RETRY_COUNT);

        for (TongzhijiluEntity record : retryList) {
            // 重试间隔：根据重试次数增加间隔时间（指数退避）
            int retryCount = record.getChongshicishu();
            long delayMinutes = (long) Math.pow(2, retryCount); // 2, 4, 8 分钟

            Date lastTryTime = record.getShijifasongshijian();
            if (lastTryTime == null) {
                lastTryTime = record.getAddtime();
            }

            long minutesSinceLastTry = (new Date().getTime() - lastTryTime.getTime()) / (1000 * 60);

            if (minutesSinceLastTry >= delayMinutes) {
                sendNotificationImmediately(record);
            }
        }
    }

    @Override
    public void updateUserReceiveStatus(Long id, Integer status) {
        TongzhijiluEntity record = tongzhijiluService.selectById(id);
        if (record != null) {
            record.setJieshouzhuangtai(status);
            if (status == 1 || status == 2) {
                record.setJieshoushijian(new Date());
            }
            tongzhijiluService.updateById(record);
        }
    }

    @Override
    public List<TongzhijiluEntity> getUserNotifications(String zhanghao) {
        EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("zhanghao", zhanghao);
        wrapper.orderBy("addtime", false);
        return tongzhijiluService.selectList(wrapper);
    }

    /**
     * 计算指定时间前的小时数
     */
    private Date calculateTimeBefore(Date date, int hours) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.HOUR_OF_DAY, -hours);
        return calendar.getTime();
    }

    /**
     * 模拟发送通知
     * 实际项目中这里应该调用短信网关、推送服务等
     */
    private boolean simulateSendNotification(TongzhijiluEntity record) {
        // 模拟90%成功率
        return Math.random() > 0.1;
    }
}
