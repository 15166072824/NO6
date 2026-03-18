package com.cl.service.impl;

import com.cl.dao.JiuzhentongzhiDao;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.service.JiuzhentongzhiService;
import com.cl.service.NotificationService;
import com.baomidou.mybatisplus.mapper.EntityWrapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * 通知服务实现类
 * 实现就诊通知的发送、重试等逻辑
 */
@Service("notificationService")
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Autowired
    private JiuzhentongzhiDao jiuzhentongzhiDao;

    // 最大重试次数
    private static final int MAX_RETRY_COUNT = 3;

    // 发送状态常量
    private static final String STATUS_PENDING = "0";
    private static final String STATUS_SENDING = "1";
    private static final String STATUS_SUCCESS = "2";
    private static final String STATUS_FAILED = "3";

    // 接收状态常量
    private static final String RECEIVE_STATUS_UNRECEIVED = "0";
    private static final String RECEIVE_STATUS_RECEIVED = "1";
    private static final String RECEIVE_STATUS_READ = "2";

    /**
     * 预约审核通过后，立即创建并发送所有后续通知
     * 包括：预约成功通知、就诊前一天提醒、就诊当天提醒
     */
    @Override
    @Transactional
    public void createAndSendNotifications(YishengyuyueEntity yuyue) {
        if (yuyue == null || yuyue.getYuyueshijian() == null) {
            return;
        }

        Date yuyueTime = yuyue.getYuyueshijian();
        Date now = new Date();

        // 1. 创建预约成功通知（立即发送）
        createNotification(yuyue, "预约成功通知", now, "您的预约已成功提交，预约时间为：" + yuyueTime);

        // 2. 创建就诊前一天提醒
        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(yuyueTime);
        cal1.add(Calendar.DAY_OF_MONTH, -1);
        cal1.set(Calendar.HOUR_OF_DAY, 9);
        cal1.set(Calendar.MINUTE, 0);
        cal1.set(Calendar.SECOND, 0);
        
        // 如果前一天提醒时间已过，则立即发送
        Date oneDayBefore = cal1.getTime();
        if (oneDayBefore.before(now)) {
            oneDayBefore = now;
        }
        createNotification(yuyue, "就诊前一天提醒", oneDayBefore, "提醒您明天有就诊预约，预约时间为：" + yuyueTime);

        // 3. 创建就诊当天提醒（提前2小时）
        Calendar cal2 = Calendar.getInstance();
        cal2.setTime(yuyueTime);
        cal2.add(Calendar.HOUR_OF_DAY, -2);
        
        Date twoHoursBefore = cal2.getTime();
        if (twoHoursBefore.before(now)) {
            twoHoursBefore = now;
        }
        createNotification(yuyue, "就诊当天提醒", twoHoursBefore, "提醒您2小时后有就诊预约，请准时到达。预约时间为：" + yuyueTime);

        // 4. 创建就诊前30分钟提醒
        Calendar cal3 = Calendar.getInstance();
        cal3.setTime(yuyueTime);
        cal3.add(Calendar.MINUTE, -30);
        
        Date thirtyMinBefore = cal3.getTime();
        if (thirtyMinBefore.before(now)) {
            thirtyMinBefore = now;
        }
        createNotification(yuyue, "就诊前30分钟提醒", thirtyMinBefore, "提醒您30分钟后有就诊预约，请准备就诊。预约时间为：" + yuyueTime);
    }

    /**
     * 创建单个通知并尝试发送
     */
    private void createNotification(YishengyuyueEntity yuyue, String type, Date tongzhiTime, String beizhu) {
        JiuzhentongzhiEntity tongzhi = new JiuzhentongzhiEntity();
        tongzhi.setTongzhibianhao(System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 6));
        tongzhi.setYuyuebianhao(yuyue.getYuyuebianhao());
        tongzhi.setYishengzhanghao(yuyue.getYishengzhanghao());
        tongzhi.setDianhua(yuyue.getDianhua());
        tongzhi.setJiuzhenshijian(yuyue.getYuyueshijian());
        tongzhi.setTongzhishijian(tongzhiTime);
        tongzhi.setZhanghao(yuyue.getZhanghao());
        tongzhi.setShouji(yuyue.getShouji());
        tongzhi.setTongzhibeizhu(type + " - " + beizhu);
        tongzhi.setFasongzhuangtai(STATUS_PENDING);
        tongzhi.setJieshouzhuangtai(RECEIVE_STATUS_UNRECEIVED);
        tongzhi.setChongshicishu(0);
        tongzhi.setAddtime(new Date());

        // 保存通知记录
        jiuzhentongzhiService.insert(tongzhi);

        // 立即尝试发送
        sendNotification(tongzhi);
    }

    /**
     * 发送单个通知
     * 模拟发送逻辑，实际项目中可替换为短信、推送等真实发送方式
     */
    @Override
    public boolean sendNotification(JiuzhentongzhiEntity tongzhi) {
        if (tongzhi == null || tongzhi.getId() == null) {
            return false;
        }

        try {
            // 更新状态为发送中
            tongzhi.setFasongzhuangtai(STATUS_SENDING);
            jiuzhentongzhiService.updateById(tongzhi);

            // 模拟发送过程（实际项目中这里调用短信接口、推送服务等）
            boolean sendSuccess = doSend(tongzhi);

            if (sendSuccess) {
                // 发送成功
                tongzhi.setFasongzhuangtai(STATUS_SUCCESS);
                tongzhi.setShibaiyuanyin(null);
                jiuzhentongzhiService.updateById(tongzhi);
                return true;
            } else {
                // 发送失败
                handleSendFailure(tongzhi, "发送服务返回失败");
                return false;
            }
        } catch (Exception e) {
            handleSendFailure(tongzhi, e.getMessage());
            return false;
        }
    }

    /**
     * 实际发送逻辑（模拟）
     * 实际项目中可替换为：
     * 1. 短信发送（阿里云短信、腾讯云短信等）
     * 2. 推送通知（极光推送、个推等）
     * 3. 站内信
     * 4. 邮件通知
     */
    private boolean doSend(JiuzhentongzhiEntity tongzhi) {
        // 模拟发送，90%成功率
        // 实际项目中替换为真实的发送逻辑
        double random = Math.random();
        
        // 模拟网络延迟
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        return random > 0.1;
    }

    /**
     * 处理发送失败
     */
    private void handleSendFailure(JiuzhentongzhiEntity tongzhi, String reason) {
        int retryCount = tongzhi.getChongshicishu() == null ? 0 : tongzhi.getChongshicishu();
        tongzhi.setChongshicishu(retryCount + 1);
        tongzhi.setShibaiyuanyin(reason);
        
        if (tongzhi.getChongshicishu() >= MAX_RETRY_COUNT) {
            tongzhi.setFasongzhuangtai(STATUS_FAILED);
        } else {
            tongzhi.setFasongzhuangtai(STATUS_PENDING);
        }
        
        jiuzhentongzhiService.updateById(tongzhi);
    }

    /**
     * 重试发送失败的通知
     */
    @Override
    public boolean retryNotification(Long tongzhiId) {
        JiuzhentongzhiEntity tongzhi = jiuzhentongzhiService.selectById(tongzhiId);
        if (tongzhi == null) {
            return false;
        }
        
        // 重置状态
        tongzhi.setFasongzhuangtai(STATUS_PENDING);
        jiuzhentongzhiService.updateById(tongzhi);
        
        return sendNotification(tongzhi);
    }

    /**
     * 批量重试发送失败的通知
     */
    @Override
    public int retryBatchNotifications(List<Long> ids) {
        int successCount = 0;
        for (Long id : ids) {
            if (retryNotification(id)) {
                successCount++;
            }
        }
        return successCount;
    }

    /**
     * 标记通知为已接收
     */
    @Override
    public void markAsReceived(Long tongzhiId, String status) {
        JiuzhentongzhiEntity tongzhi = jiuzhentongzhiService.selectById(tongzhiId);
        if (tongzhi != null) {
            tongzhi.setJieshouzhuangtai(status);
            jiuzhentongzhiService.updateById(tongzhi);
        }
    }

    /**
     * 获取发送失败的通知列表
     */
    @Override
    public List<JiuzhentongzhiEntity> getFailedNotifications() {
        EntityWrapper<JiuzhentongzhiEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("fasongzhuangtai", STATUS_FAILED);
        return jiuzhentongzhiService.selectList(wrapper);
    }

    /**
     * 自动重试所有失败的通知（定时任务调用）
     */
    @Override
    public void autoRetryFailedNotifications() {
        List<JiuzhentongzhiEntity> failedList = getFailedNotifications();
        for (JiuzhentongzhiEntity tongzhi : failedList) {
            // 检查是否超过最大重试次数
            int retryCount = tongzhi.getChongshicishu() == null ? 0 : tongzhi.getChongshicishu();
            if (retryCount < MAX_RETRY_COUNT) {
                retryNotification(tongzhi.getId());
            }
        }
    }
}
