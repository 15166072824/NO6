package com.cl.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.*;
import com.cl.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 通知服务实现类
 */
@Service("notificationService")
public class NotificationServiceImpl implements NotificationService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationServiceImpl.class);
    
    @Autowired
    private TongzhijiluService tongzhijiluService;
    
    @Autowired
    private YishengService yishengService;
    
    @Autowired
    private YonghuService yonghuService;
    
    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;
    
    private static final int MAX_RETRY_COUNT = 3;
    
    /**
     * 通知类型常量
     */
    public static final int TYPE_APPOINTMENT_SUCCESS = 1;  // 预约成功通知
    public static final int TYPE_ONE_DAY_BEFORE = 2;       // 就诊前一天提醒
    public static final int TYPE_APPOINTMENT_DAY = 3;      // 就诊当天提醒
    
    /**
     * 发送状态常量
     */
    public static final int STATUS_PENDING = 0;   // 待发送
    public static final int STATUS_SUCCESS = 1;   // 发送成功
    public static final int STATUS_FAILED = 2;    // 发送失败
    
    /**
     * 接收状态常量
     */
    public static final int RECEIVE_UNRECEIVED = 0;  // 未接收
    public static final int RECEIVE_RECEIVED = 1;    // 已接收
    public static final int RECEIVE_READ = 2;        // 已读

    @Override
    @Transactional
    public void sendAllNotificationsAfterApproval(YishengyuyueEntity yuyue) {
        logger.info("开始为预约 {} 发送所有通知", yuyue.getYuyuebianhao());
        
        // 获取医生和用户信息
        YishengEntity yisheng = yishengService.selectOne(
            new EntityWrapper<YishengEntity>().eq("yishengzhanghao", yuyue.getYishengzhanghao())
        );
        YonghuEntity yonghu = yonghuService.selectOne(
            new EntityWrapper<YonghuEntity>().eq("zhanghao", yuyue.getZhanghao())
        );
        
        String yishengXingming = yisheng != null ? yisheng.getYishengxingming() : yuyue.getYishengzhanghao();
        String yonghuXingming = yonghu != null ? yonghu.getXingming() : yuyue.getZhanghao();
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日 HH:mm");
        String jiuzhenTimeStr = yuyue.getYuyueshijian() != null ? sdf.format(yuyue.getYuyueshijian()) : "";
        
        // 1. 创建并发送预约成功通知
        TongzhijiluEntity successNotification = new TongzhijiluEntity();
        successNotification.setYuyuebianhao(yuyue.getYuyuebianhao());
        successNotification.setYishengzhanghao(yuyue.getYishengzhanghao());
        successNotification.setZhanghao(yuyue.getZhanghao());
        successNotification.setTongzhileixing(TYPE_APPOINTMENT_SUCCESS);
        successNotification.setTongzhineirong(
            String.format("尊敬的%s，您已成功预约%s医生的就诊，就诊时间为%s，请准时前往。",
                yonghuXingming, yishengXingming, jiuzhenTimeStr)
        );
        successNotification.setFasongzhuangtai(STATUS_PENDING);
        successNotification.setChongshicishu(0);
        successNotification.setJieshouzhuangtai(RECEIVE_UNRECEIVED);
        successNotification.setJiuzhenshijian(yuyue.getYuyueshijian());
        tongzhijiluService.insert(successNotification);
        
        // 立即发送
        boolean success1 = sendNotification(successNotification);
        logger.info("预约成功通知发送结果: {}", success1);
        
        // 2. 创建就诊前一天提醒
        TongzhijiluEntity oneDayNotification = new TongzhijiluEntity();
        oneDayNotification.setYuyuebianhao(yuyue.getYuyuebianhao());
        oneDayNotification.setYishengzhanghao(yuyue.getYishengzhanghao());
        oneDayNotification.setZhanghao(yuyue.getZhanghao());
        oneDayNotification.setTongzhileixing(TYPE_ONE_DAY_BEFORE);
        oneDayNotification.setTongzhineirong(
            String.format("尊敬的%s，提醒您明天(%s)有预约的就诊，医生：%s，请提前做好准备。",
                yonghuXingming, jiuzhenTimeStr, yishengXingming)
        );
        oneDayNotification.setFasongzhuangtai(STATUS_PENDING);
        oneDayNotification.setChongshicishu(0);
        oneDayNotification.setJieshouzhuangtai(RECEIVE_UNRECEIVED);
        oneDayNotification.setJiuzhenshijian(yuyue.getYuyueshijian());
        tongzhijiluService.insert(oneDayNotification);
        
        // 立即发送（而非等待到前一天）
        boolean success2 = sendNotification(oneDayNotification);
        logger.info("就诊前一天提醒发送结果: {}", success2);
        
        // 3. 创建就诊当天提醒
        TongzhijiluEntity dayNotification = new TongzhijiluEntity();
        dayNotification.setYuyuebianhao(yuyue.getYuyuebianhao());
        dayNotification.setYishengzhanghao(yuyue.getYishengzhanghao());
        dayNotification.setZhanghao(yuyue.getZhanghao());
        dayNotification.setTongzhileixing(TYPE_APPOINTMENT_DAY);
        dayNotification.setTongzhineirong(
            String.format("尊敬的%s，您今天(%s)有预约的就诊，医生：%s，请准时到达。",
                yonghuXingming, jiuzhenTimeStr, yishengXingming)
        );
        dayNotification.setFasongzhuangtai(STATUS_PENDING);
        dayNotification.setChongshicishu(0);
        dayNotification.setJieshouzhuangtai(RECEIVE_UNRECEIVED);
        dayNotification.setJiuzhenshijian(yuyue.getYuyueshijian());
        tongzhijiluService.insert(dayNotification);
        
        // 立即发送（而非等待到当天）
        boolean success3 = sendNotification(dayNotification);
        logger.info("就诊当天提醒发送结果: {}", success3);
        
        // 4. 同时在就诊通知表创建记录（兼容原有功能）
        JiuzhentongzhiEntity jiuzhentongzhi = new JiuzhentongzhiEntity();
        jiuzhentongzhi.setTongzhibianhao("TZ" + System.currentTimeMillis());
        jiuzhentongzhi.setYishengzhanghao(yuyue.getYishengzhanghao());
        jiuzhentongzhi.setDianhua(yuyue.getDianhua());
        jiuzhentongzhi.setJiuzhenshijian(yuyue.getYuyueshijian());
        jiuzhentongzhi.setTongzhishijian(new Date());
        jiuzhentongzhi.setZhanghao(yuyue.getZhanghao());
        jiuzhentongzhi.setShouji(yuyue.getShouji());
        jiuzhentongzhi.setTongzhibeizhu("预约审核通过，已发送所有提醒通知");
        // 设置发送状态为成功，接收状态为未接收
        jiuzhentongzhi.setFasongzhuangtai(STATUS_SUCCESS);
        jiuzhentongzhi.setJieshouzhuangtai(RECEIVE_UNRECEIVED);
        jiuzhentongzhiService.insert(jiuzhentongzhi);
        
        logger.info("预约 {} 的所有通知处理完成", yuyue.getYuyuebianhao());
    }

    @Override
    public boolean sendNotification(TongzhijiluEntity tongzhijilu) {
        try {
            logger.info("发送通知: {}, 类型: {}", tongzhijilu.getId(), tongzhijilu.getTongzhileixing());
            
            // 模拟发送通知（实际项目中这里调用短信API、推送服务等）
            boolean sendResult = doSendNotification(tongzhijilu);
            
            if (sendResult) {
                // 发送成功
                tongzhijilu.setFasongzhuangtai(STATUS_SUCCESS);
                tongzhijilu.setFasongshijian(new Date());
                tongzhijilu.setShibaiyuanyin(null);
                logger.info("通知 {} 发送成功", tongzhijilu.getId());
            } else {
                // 发送失败
                tongzhijilu.setFasongzhuangtai(STATUS_FAILED);
                tongzhijilu.setShibaiyuanyin("通知服务返回失败");
                tongzhijilu.setChongshicishu(tongzhijilu.getChongshicishu() + 1);
                logger.warn("通知 {} 发送失败", tongzhijilu.getId());
            }
            
            tongzhijiluService.updateById(tongzhijilu);
            return sendResult;
            
        } catch (Exception e) {
            logger.error("发送通知 {} 时发生异常: {}", tongzhijilu.getId(), e.getMessage());
            
            // 记录失败信息
            tongzhijilu.setFasongzhuangtai(STATUS_FAILED);
            tongzhijilu.setShibaiyuanyin(e.getMessage());
            tongzhijilu.setChongshicishu(tongzhijilu.getChongshicishu() + 1);
            tongzhijiluService.updateById(tongzhijilu);
            
            return false;
        }
    }
    
    /**
     * 实际执行通知发送（模拟实现）
     * 实际项目中应该调用短信网关、推送服务等
     */
    private boolean doSendNotification(TongzhijiluEntity tongzhijilu) {
        // 这里模拟发送逻辑
        // 实际项目中应该：
        // 1. 调用短信API发送短信
        // 2. 调用推送服务发送APP推送
        // 3. 或者通过WebSocket发送实时通知
        
        // 模拟随机成功（95%成功率）
        double random = Math.random();
        return random > 0.05;
    }

    @Override
    public void retryFailedNotifications() {
        logger.info("开始重试发送失败的通知");
        
        // 查询所有发送失败且重试次数未超过最大值的记录
        List<TongzhijiluEntity> failedNotifications = tongzhijiluService.selectList(
            new EntityWrapper<TongzhijiluEntity>()
                .eq("fasongzhuangtai", STATUS_FAILED)
                .lt("chongshicishu", MAX_RETRY_COUNT)
        );
        
        logger.info("找到 {} 条需要重试的通知", failedNotifications.size());
        
        int successCount = 0;
        for (TongzhijiluEntity notification : failedNotifications) {
            boolean result = sendNotification(notification);
            if (result) {
                successCount++;
            }
        }
        
        logger.info("重试完成，成功 {} 条", successCount);
    }

    @Override
    public void markAsReceived(Long tongzhiId, String zhanghao) {
        TongzhijiluEntity tongzhijilu = tongzhijiluService.selectById(tongzhiId);
        if (tongzhijilu != null && tongzhijilu.getZhanghao().equals(zhanghao)) {
            tongzhijilu.setJieshouzhuangtai(RECEIVE_RECEIVED);
            tongzhijilu.setJieshoushijian(new Date());
            tongzhijiluService.updateById(tongzhijilu);
            logger.info("用户 {} 已接收通知 {}", zhanghao, tongzhiId);
        }
    }

    @Override
    public void markAsRead(Long tongzhiId, String zhanghao) {
        TongzhijiluEntity tongzhijilu = tongzhijiluService.selectById(tongzhiId);
        if (tongzhijilu != null && tongzhijilu.getZhanghao().equals(zhanghao)) {
            tongzhijilu.setJieshouzhuangtai(RECEIVE_READ);
            tongzhijiluService.updateById(tongzhijilu);
            logger.info("用户 {} 已读通知 {}", zhanghao, tongzhiId);
        }
    }

    @Override
    public List<TongzhijiluEntity> getUnreadNotifications(String zhanghao) {
        return tongzhijiluService.selectList(
            new EntityWrapper<TongzhijiluEntity>()
                .eq("zhanghao", zhanghao)
                .eq("jieshouzhuangtai", RECEIVE_UNRECEIVED)
                .eq("fasongzhuangtai", STATUS_SUCCESS)
                .orderBy("addtime", false)
        );
    }

    @Override
    public Map<String, Object> getNotificationStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 统计各种状态的数量
        int total = tongzhijiluService.selectCount(new EntityWrapper<TongzhijiluEntity>());
        int pending = tongzhijiluService.selectCount(
            new EntityWrapper<TongzhijiluEntity>().eq("fasongzhuangtai", STATUS_PENDING)
        );
        int success = tongzhijiluService.selectCount(
            new EntityWrapper<TongzhijiluEntity>().eq("fasongzhuangtai", STATUS_SUCCESS)
        );
        int failed = tongzhijiluService.selectCount(
            new EntityWrapper<TongzhijiluEntity>().eq("fasongzhuangtai", STATUS_FAILED)
        );
        int unreceived = tongzhijiluService.selectCount(
            new EntityWrapper<TongzhijiluEntity>().eq("jieshouzhuangtai", RECEIVE_UNRECEIVED)
        );
        
        stats.put("total", total);
        stats.put("pending", pending);
        stats.put("success", success);
        stats.put("failed", failed);
        stats.put("unreceived", unreceived);
        
        return stats;
    }
}
