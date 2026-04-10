package com.cl.service.impl;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.entity.YishengEntity;
import com.cl.service.JiuzhentongzhiService;
import com.cl.service.YishengyuyueService;
import com.cl.service.YishengService;
import com.cl.service.TongzhiFasongService;
import com.baomidou.mybatisplus.mapper.EntityWrapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * 通知发送服务实现类
 * 负责处理所有通知的发送、重试和状态管理
 */
@Service("tongzhiFasongService")
public class TongzhiFasongServiceImpl implements TongzhiFasongService {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Autowired
    private YishengyuyueService yishengyuyueService;

    @Autowired
    private YishengService yishengService;

    // 通知状态常量
    public static final String STATUS_PENDING = "0";      // 待发送
    public static final String STATUS_SUCCESS = "1";      // 发送成功
    public static final String STATUS_FAILED = "2";       // 发送失败
    public static final String STATUS_RECEIVED = "3";     // 已接收

    // 通知类型常量
    public static final String TYPE_YUYUE_SUCCESS = "1";  // 预约成功通知
    public static final String TYPE_ONE_DAY_BEFORE = "2"; // 就诊前一天提醒
    public static final String TYPE_DAY_OF_VISIT = "3";   // 就诊当天提醒
    public static final String TYPE_AFTER_VISIT = "4";    // 就诊后评价提醒

    // 最大重试次数
    private static final int MAX_RETRY_COUNT = 3;

    /**
     * 预约成功后创建并发送所有后续通知
     * 在预约审核通过后立即调用
     */
    @Override
    @Transactional
    public void createAndSendAllNotifications(Long yuyueId) {
        YishengyuyueEntity yuyue = yishengyuyueService.selectById(yuyueId);
        if (yuyue == null) {
            return;
        }

        // 获取医生信息
        YishengEntity yisheng = null;
        if (yuyue.getYishengzhanghao() != null) {
            EntityWrapper<YishengEntity> ew = new EntityWrapper<>();
            ew.eq("yishengzhanghao", yuyue.getYishengzhanghao());
            yisheng = yishengService.selectOne(ew);
        }

        Date yuyueTime = yuyue.getYuyueshijian();
        if (yuyueTime == null) {
            yuyueTime = new Date();
        }

        // 1. 创建并发送预约成功通知
        JiuzhentongzhiEntity tongzhi1 = createNotification(
            yuyue, yisheng, TYPE_YUYUE_SUCCESS, 
            "预约成功通知", 
            "您的预约已成功提交，预约时间：" + formatDate(yuyueTime),
            new Date()
        );
        sendNotification(tongzhi1);

        // 2. 创建就诊前一天提醒(预约时间前一天)
        Date oneDayBefore = calculateOneDayBefore(yuyueTime);
        JiuzhentongzhiEntity tongzhi2 = createNotification(
            yuyue, yisheng, TYPE_ONE_DAY_BEFORE,
            "就诊前一天提醒",
            "提醒您明天有就诊预约，预约时间：" + formatDate(yuyueTime),
            oneDayBefore
        );
        sendNotification(tongzhi2);

        // 3. 创建就诊当天提醒(预约时间当天早上8点)
        Date dayOfVisit = calculateDayOfVisit(yuyueTime);
        JiuzhentongzhiEntity tongzhi3 = createNotification(
            yuyue, yisheng, TYPE_DAY_OF_VISIT,
            "就诊当天提醒",
            "提醒您今天有就诊预约，请准时到达，预约时间：" + formatDate(yuyueTime),
            dayOfVisit
        );
        sendNotification(tongzhi3);

        // 4. 创建就诊后评价提醒(预约时间后1小时)
        Date afterVisit = calculateAfterVisit(yuyueTime);
        JiuzhentongzhiEntity tongzhi4 = createNotification(
            yuyue, yisheng, TYPE_AFTER_VISIT,
            "就诊后评价提醒",
            "您的就诊已完成，请对本次服务进行评价",
            afterVisit
        );
        sendNotification(tongzhi4);
    }

    /**
     * 创建通知实体
     */
    private JiuzhentongzhiEntity createNotification(YishengyuyueEntity yuyue, YishengEntity yisheng,
                                                    String type, String title, String content, Date sendTime) {
        JiuzhentongzhiEntity tongzhi = new JiuzhentongzhiEntity();
        tongzhi.setTongzhibianhao(UUID.randomUUID().toString().replaceAll("-", "").substring(0, 20));
        tongzhi.setYishengzhanghao(yuyue.getYishengzhanghao());
        tongzhi.setDianhua(yuyue.getDianhua());
        tongzhi.setJiuzhenshijian(yuyue.getYuyueshijian());
        tongzhi.setTongzhishijian(sendTime);
        tongzhi.setZhanghao(yuyue.getZhanghao());
        tongzhi.setShouji(yuyue.getShouji());
        tongzhi.setTongzhibeizhu(title + "：" + content);
        tongzhi.setTongzhizhuangtai(STATUS_PENDING);
        tongzhi.setChongshicishu(0);
        tongzhi.setYuyueid(yuyue.getId());
        tongzhi.setTongzhileixing(type);
        tongzhi.setAddtime(new Date());

        // 保存到数据库
        jiuzhentongzhiService.insert(tongzhi);

        return tongzhi;
    }

    /**
     * 发送通知(包含重试逻辑)
     */
    @Override
    @Async
    public void sendNotification(JiuzhentongzhiEntity tongzhi) {
        if (tongzhi == null || tongzhi.getId() == null) {
            return;
        }

        // 检查是否需要发送(根据通知时间)
        Date now = new Date();
        if (tongzhi.getTongzhishijian() != null && tongzhi.getTongzhishijian().after(now)) {
            // 通知时间未到，暂不发送，只记录为待发送状态
            tongzhi.setTongzhizhuangtai(STATUS_PENDING);
            jiuzhentongzhiService.updateById(tongzhi);
            return;
        }

        boolean success = false;
        String errorMsg = null;

        try {
            // 模拟发送通知(实际项目中这里调用短信/邮件/推送服务)
            success = doSendNotification(tongzhi);
        } catch (Exception e) {
            success = false;
            errorMsg = e.getMessage();
            if (errorMsg != null && errorMsg.length() > 500) {
                errorMsg = errorMsg.substring(0, 500);
            }
        }

        // 更新发送状态
        tongzhi.setZuihoufasongshijian(new Date());
        if (success) {
            tongzhi.setTongzhizhuangtai(STATUS_SUCCESS);
            tongzhi.setCuowuxinxi(null);
        } else {
            // 增加重试次数
            Integer retryCount = tongzhi.getChongshicishu();
            if (retryCount == null) {
                retryCount = 0;
            }
            tongzhi.setChongshicishu(retryCount + 1);
            tongzhi.setTongzhizhuangtai(STATUS_FAILED);
            tongzhi.setCuowuxinxi(errorMsg != null ? errorMsg : "发送失败");
        }
        jiuzhentongzhiService.updateById(tongzhi);
    }

    /**
     * 执行实际的发送通知操作
     * 这里模拟发送，实际项目中替换为真实的短信/邮件/推送服务
     */
    private boolean doSendNotification(JiuzhentongzhiEntity tongzhi) {
        // 模拟发送逻辑
        // 实际项目中应该调用短信服务、邮件服务或推送服务
        // 这里简单模拟：如果手机号有效则视为发送成功
        
        if (tongzhi.getShouji() == null || tongzhi.getShouji().trim().isEmpty()) {
            throw new RuntimeException("手机号为空，无法发送通知");
        }

        if (!isValidPhone(tongzhi.getShouji())) {
            throw new RuntimeException("手机号格式不正确");
        }

        // 模拟发送成功
        // 在实际项目中，这里应该包含真实的发送逻辑
        // 例如: smsService.send(tongzhi.getShouji(), tongzhi.getTongzhibeizhu());
        return true;
    }

    /**
     * 验证手机号格式
     */
    private boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        return phone.matches("^1[3-9]\\d{9}$");
    }

    /**
     * 定时重试失败的通知
     * 每5分钟执行一次
     */
    @Override
    @Scheduled(fixedRate = 300000) // 5分钟
    public void retryFailedNotifications() {
        List<JiuzhentongzhiEntity> failedList = jiuzhentongzhiService.selectFailedNotifications();
        for (JiuzhentongzhiEntity tongzhi : failedList) {
            if (tongzhi.getChongshicishu() < MAX_RETRY_COUNT) {
                sendNotification(tongzhi);
            }
        }
    }

    /**
     * 手动重试单个通知
     */
    @Override
    public boolean retrySingleNotification(Long notificationId) {
        JiuzhentongzhiEntity tongzhi = jiuzhentongzhiService.selectById(notificationId);
        if (tongzhi == null) {
            return false;
        }

        // 只允许重试失败的通知
        if (!STATUS_FAILED.equals(tongzhi.getTongzhizhuangtai())) {
            return false;
        }

        sendNotification(tongzhi);
        return true;
    }

    /**
     * 标记通知已接收
     */
    @Override
    public boolean markAsReceived(Long notificationId) {
        JiuzhentongzhiEntity tongzhi = jiuzhentongzhiService.selectById(notificationId);
        if (tongzhi == null) {
            return false;
        }

        tongzhi.setTongzhizhuangtai(STATUS_RECEIVED);
        tongzhi.setJieshouquerenshijian(new Date());
        return jiuzhentongzhiService.updateById(tongzhi);
    }

    /**
     * 计算前一天日期
     */
    private Date calculateOneDayBefore(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DAY_OF_MONTH, -1);
        cal.set(Calendar.HOUR_OF_DAY, 9);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        return cal.getTime();
    }

    /**
     * 计算就诊当天提醒时间
     */
    private Date calculateDayOfVisit(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, 8);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        return cal.getTime();
    }

    /**
     * 计算就诊后评价时间(预约时间后1小时)
     */
    private Date calculateAfterVisit(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.HOUR_OF_DAY, 1);
        return cal.getTime();
    }

    /**
     * 格式化日期
     */
    private String formatDate(Date date) {
        if (date == null) {
            return "";
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        return sdf.format(date);
    }
}