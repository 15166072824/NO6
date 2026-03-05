package com.cl.service.impl;

import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.service.AppointmentNotificationService;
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
 * 预约通知服务实现类
 * 
 * 修改后的逻辑：
 * 1. 预约成功时立即发送所有后续提醒（不是只创建记录）
 * 2. 定时任务只处理发送失败的通知重试
 * 3. 支持管理员手动重试和标记已处理
 */
@Service("appointmentNotificationService")
public class AppointmentNotificationServiceImpl implements AppointmentNotificationService {

    @Autowired
    private TongzhijiluService tongzhijiluService;

    /**
     * 通知类型常量
     */
    public static final int TONGZHI_TYPE_YUYUE_SUCCESS = 1;      // 预约成功通知
    public static final int TONGZHI_TYPE_24H_REMIND = 2;         // 就诊前24小时提醒
    public static final int TONGZHI_TYPE_1H_REMIND = 3;          // 就诊前1小时提醒
    public static final int TONGZHI_TYPE_TODAY_REMIND = 4;       // 就诊当天提醒

    /**
     * 发送状态常量
     */
    public static final int FASONG_STATUS_PENDING = 0;           // 待发送
    public static final int FASONG_STATUS_SUCCESS = 1;           // 发送成功
    public static final int FASONG_STATUS_FAILED = 2;            // 发送失败
    public static final int FASONG_STATUS_HANDLED = 3;           // 已处理（管理员手动处理）

    /**
     * 接收状态常量
     */
    public static final int JIESHOU_STATUS_UNRECEIVED = 0;       // 未接收
    public static final int JIESHOU_STATUS_RECEIVED = 1;         // 已接收
    public static final int JIESHOU_STATUS_READ = 2;             // 已读

    /**
     * 最大重试次数
     */
    public static final int MAX_RETRY_COUNT = 3;

    @Override
    @Transactional
    public void createAllNotifications(YishengyuyueEntity yuyue) {
        if (yuyue == null || yuyue.getYuyueshijian() == null) {
            return;
        }

        Date yuyueTime = yuyue.getYuyueshijian();
        Date now = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

        // 预约成功时立即发送所有后续提醒
        // 1. 发送预约成功通知（立即发送）
        sendNotificationImmediately(
            yuyue,
            TONGZHI_TYPE_YUYUE_SUCCESS,
            "预约成功通知",
            String.format("尊敬的%s，您已成功预约%s医生，就诊时间为：%s，请准时前往。",
                yuyue.getZhanghao(),
                yuyue.getYishengzhanghao(),
                sdf.format(yuyueTime))
        );

        // 2. 发送就诊前24小时提醒（立即发送）
        Date remind24h = calculateReminderTime(yuyueTime, -24);
        if (remind24h.after(now)) {
            sendNotificationImmediately(
                yuyue,
                TONGZHI_TYPE_24H_REMIND,
                "就诊前24小时提醒",
                String.format("尊敬的%s，提醒您：您预约的%s医生就诊将在24小时后（%s）开始，请做好准备。",
                    yuyue.getZhanghao(),
                    yuyue.getYishengzhanghao(),
                    sdf.format(yuyueTime))
            );
        }

        // 3. 发送就诊前1小时提醒（立即发送）
        Date remind1h = calculateReminderTime(yuyueTime, -1);
        if (remind1h.after(now)) {
            sendNotificationImmediately(
                yuyue,
                TONGZHI_TYPE_1H_REMIND,
                "就诊前1小时提醒",
                String.format("尊敬的%s，提醒您：您预约的%s医生就诊将在1小时后（%s）开始，请尽快前往。",
                    yuyue.getZhanghao(),
                    yuyue.getYishengzhanghao(),
                    sdf.format(yuyueTime))
            );
        }

        // 4. 发送就诊当天提醒（立即发送）
        Date todayRemind = calculateTodayReminder(yuyueTime);
        if (todayRemind.after(now) && todayRemind.before(yuyueTime)) {
            sendNotificationImmediately(
                yuyue,
                TONGZHI_TYPE_TODAY_REMIND,
                "就诊当天提醒",
                String.format("尊敬的%s，提醒您：您预约的%s医生就诊就在今天（%s），请准时前往。",
                    yuyue.getZhanghao(),
                    yuyue.getYishengzhanghao(),
                    sdf.format(yuyueTime))
            );
        }
    }

    /**
     * 立即发送单条通知并记录结果
     */
    private void sendNotificationImmediately(YishengyuyueEntity yuyue, int type, String title, String content) {
        TongzhijiluEntity tongzhi = new TongzhijiluEntity();
        tongzhi.setYuyuebianhao(yuyue.getYuyuebianhao());
        tongzhi.setYishengzhanghao(yuyue.getYishengzhanghao());
        tongzhi.setZhanghao(yuyue.getZhanghao());
        tongzhi.setTongzhileixing(type);
        tongzhi.setTongzhineirong(content);
        tongzhi.setJihuafasongshijian(new Date());
        tongzhi.setChongshicishu(0);
        tongzhi.setJieshouzhuangtai(JIESHOU_STATUS_UNRECEIVED);
        tongzhi.setAddtime(new Date());

        // 立即执行发送
        try {
            boolean success = doSendNotification(tongzhi);
            if (success) {
                tongzhi.setFasongzhuangtai(FASONG_STATUS_SUCCESS);
                tongzhi.setShijifasongshijian(new Date());
                System.out.println("[通知发送成功] 类型：" + type + "，用户：" + yuyue.getZhanghao());
            } else {
                tongzhi.setFasongzhuangtai(FASONG_STATUS_FAILED);
                tongzhi.setShibaiyuanyin("通知发送失败");
                System.out.println("[通知发送失败] 类型：" + type + "，用户：" + yuyue.getZhanghao());
            }
        } catch (Exception e) {
            tongzhi.setFasongzhuangtai(FASONG_STATUS_FAILED);
            tongzhi.setShibaiyuanyin(e.getMessage());
            System.err.println("[通知发送异常] 类型：" + type + "，用户：" + yuyue.getZhanghao() + "，错误：" + e.getMessage());
        }

        tongzhijiluService.insert(tongzhi);
    }

    /**
     * 计算提醒时间
     */
    private Date calculateReminderTime(Date baseTime, int hoursBefore) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(baseTime);
        cal.add(Calendar.HOUR_OF_DAY, hoursBefore);
        return cal.getTime();
    }

    /**
     * 计算当天提醒时间（就诊当天早上8点）
     */
    private Date calculateTodayReminder(Date yuyueTime) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(yuyueTime);
        cal.set(Calendar.HOUR_OF_DAY, 8);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    /**
     * 实际发送通知的方法
     * 这里可以实现短信、站内信、推送等多种通知方式
     */
    private boolean doSendNotification(TongzhijiluEntity tongzhi) {
        // TODO: 在这里实现实际的通知发送逻辑
        // 例如：
        // 1. 发送短信
        // 2. 发送站内信
        // 3. 推送APP通知
        // 4. 发送邮件

        // 目前模拟发送成功
        // 实际项目中应该调用相应的通知服务

        System.out.println("[通知发送] 类型：" + tongzhi.getTongzhileixing() +
            "，接收人：" + tongzhi.getZhanghao() +
            "，内容：" + tongzhi.getTongzhineirong());

        return true;
    }

    @Override
    public boolean sendNotification(Long tongzhiId) {
        TongzhijiluEntity tongzhi = tongzhijiluService.selectById(tongzhiId);
        if (tongzhi == null) {
            return false;
        }

        try {
            boolean success = doSendNotification(tongzhi);

            if (success) {
                tongzhi.setFasongzhuangtai(FASONG_STATUS_SUCCESS);
                tongzhi.setShijifasongshijian(new Date());
                tongzhi.setShibaiyuanyin(null);
            } else {
                tongzhi.setFasongzhuangtai(FASONG_STATUS_FAILED);
                tongzhi.setShibaiyuanyin("通知发送失败");
            }

            tongzhijiluService.updateById(tongzhi);
            return success;
        } catch (Exception e) {
            tongzhi.setFasongzhuangtai(FASONG_STATUS_FAILED);
            tongzhi.setShibaiyuanyin(e.getMessage());
            tongzhijiluService.updateById(tongzhi);
            return false;
        }
    }

    @Override
    public boolean retryNotification(Long tongzhiId) {
        TongzhijiluEntity tongzhi = tongzhijiluService.selectById(tongzhiId);
        if (tongzhi == null) {
            return false;
        }

        // 只有失败状态的通知才能重试
        if (tongzhi.getFasongzhuangtai() != FASONG_STATUS_FAILED) {
            System.out.println("[重试跳过] 通知ID：" + tongzhiId + " 不是失败状态，当前状态：" + tongzhi.getFasongzhuangtai());
            return false;
        }

        if (tongzhi.getChongshicishu() >= MAX_RETRY_COUNT) {
            tongzhi.setShibaiyuanyin("已达到最大重试次数");
            tongzhijiluService.updateById(tongzhi);
            System.out.println("[重试失败] 通知ID：" + tongzhiId + " 已达到最大重试次数");
            return false;
        }

        tongzhi.setChongshicishu(tongzhi.getChongshicishu() + 1);
        tongzhi.setShibaiyuanyin("正在重试...");
        tongzhijiluService.updateById(tongzhi);

        System.out.println("[开始重试] 通知ID：" + tongzhiId + "，第" + tongzhi.getChongshicishu() + "次重试");

        boolean success = sendNotification(tongzhiId);

        if (success) {
            System.out.println("[重试成功] 通知ID：" + tongzhiId);
        } else {
            System.out.println("[重试失败] 通知ID：" + tongzhiId);
        }

        return success;
    }

    @Override
    public void markAsReceived(Long tongzhiId) {
        TongzhijiluEntity tongzhi = tongzhijiluService.selectById(tongzhiId);
        if (tongzhi != null && tongzhi.getJieshouzhuangtai() == JIESHOU_STATUS_UNRECEIVED) {
            tongzhi.setJieshouzhuangtai(JIESHOU_STATUS_RECEIVED);
            tongzhi.setJieshoushijian(new Date());
            tongzhijiluService.updateById(tongzhi);
        }
    }

    @Override
    public void markAsRead(Long tongzhiId) {
        TongzhijiluEntity tongzhi = tongzhijiluService.selectById(tongzhiId);
        if (tongzhi != null) {
            tongzhi.setJieshouzhuangtai(JIESHOU_STATUS_READ);
            if (tongzhi.getJieshoushijian() == null) {
                tongzhi.setJieshoushijian(new Date());
            }
            tongzhijiluService.updateById(tongzhi);
        }
    }

    @Override
    public void checkAndSendPendingNotifications() {
        // 此方法不再主动发送待发送通知
        // 预约成功时已立即发送所有通知
        // 只记录日志，不执行任何操作
        System.out.println("[定时任务] 预约成功时已立即发送所有通知，无需定时发送");
    }

    @Override
    public void retryFailedNotifications() {
        // 只查询发送失败且未达到最大重试次数的通知
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<>();
        ew.eq("fasongzhuangtai", FASONG_STATUS_FAILED);
        ew.lt("chongshicishu", MAX_RETRY_COUNT);

        List<TongzhijiluEntity> list = tongzhijiluService.selectList(ew);

        if (list.isEmpty()) {
            System.out.println("[定时任务] 没有需要重试的失败通知");
            return;
        }

        System.out.println("[定时任务] 发现 " + list.size() + " 条失败通知需要重试");

        int successCount = 0;
        int failCount = 0;

        for (TongzhijiluEntity tongzhi : list) {
            boolean success = retryNotification(tongzhi.getId());
            if (success) {
                successCount++;
            } else {
                failCount++;
            }
        }

        System.out.println("[定时任务] 重试完成，成功：" + successCount + "，失败：" + failCount);
    }
}
