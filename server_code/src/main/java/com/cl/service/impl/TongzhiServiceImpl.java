package com.cl.service.impl;

import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.service.TongzhiService;
import com.cl.service.TongzhijiluService;
import com.cl.service.YishengService;
import com.cl.service.YonghuService;
import com.cl.entity.YishengEntity;
import com.cl.entity.YonghuEntity;
import com.baomidou.mybatisplus.mapper.EntityWrapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 通知服务实现类
 * 处理就诊通知的发送逻辑
 */
@Service("tongzhiService")
public class TongzhiServiceImpl implements TongzhiService {
    
    private static final Logger logger = LoggerFactory.getLogger(TongzhiServiceImpl.class);
    
    @Autowired
    private TongzhijiluService tongzhijiluService;
    
    @Autowired
    private YishengService yishengService;
    
    @Autowired
    private YonghuService yonghuService;
    
    // 通知类型常量
    private static final int TONGZHI_TYPE_YUYUE_SUCCESS = 1;  // 预约成功通知
    private static final int TONGZHI_TYPE_ONE_DAY_BEFORE = 2; // 就诊前一天提醒
    private static final int TONGZHI_TYPE_TODAY = 3;          // 就诊当天提醒
    
    // 发送状态常量
    private static final int FASONG_STATUS_PENDING = 0;   // 待发送
    private static final int FASONG_STATUS_SUCCESS = 1;   // 发送成功
    private static final int FASONG_STATUS_FAILED = 2;    // 发送失败
    
    // 最大重试次数
    private static final int MAX_RETRY_COUNT = 3;
    
    /**
     * 预约审核通过后，异步发送所有后续提醒
     */
    @Override
    @Async
    @Transactional
    public void sendAllNotifications(YishengyuyueEntity yishengyuyue) {
        try {
            logger.info("开始为用户 {} 发送就诊通知，预约编号: {}", yishengyuyue.getZhanghao(), yishengyuyue.getYuyuebianhao());
            
            // 获取用户信息
            YonghuEntity yonghu = getUserInfo(yishengyuyue.getZhanghao());
            YishengEntity yisheng = getDoctorInfo(yishengyuyue.getYishengzhanghao());
            
            // 获取就诊时间
            Date jiuzhenTime = yishengyuyue.getYuyueshijian();
            
            // 1. 立即发送预约成功通知
            sendNotificationImmediately(yishengyuyue, TONGZHI_TYPE_YUYUE_SUCCESS, jiuzhenTime, yonghu, yisheng);
            
            // 2. 创建就诊前一天提醒记录（预约成功后立即发送，但内容包含提醒信息）
            Date oneDayBefore = getOneDayBefore(jiuzhenTime);
            sendNotificationImmediately(yishengyuyue, TONGZHI_TYPE_ONE_DAY_BEFORE, oneDayBefore, yonghu, yisheng);
            
            // 3. 创建就诊当天提醒记录（预约成功后立即发送，但内容包含当天提醒信息）
            sendNotificationImmediately(yishengyuyue, TONGZHI_TYPE_TODAY, jiuzhenTime, yonghu, yisheng);
            
            logger.info("就诊通知发送完成，预约编号: {}", yishengyuyue.getYuyuebianhao());
            
        } catch (Exception e) {
            logger.error("发送就诊通知时发生错误，预约编号: {}", yishengyuyue.getYuyuebianhao(), e);
        }
    }
    
    /**
     * 立即发送通知并记录
     */
    private void sendNotificationImmediately(YishengyuyueEntity yishengyuyue, int tongzhiType, 
                                            Date jiuzhenTime, YonghuEntity yonghu, YishengEntity yisheng) {
        // 创建通知记录
        TongzhijiluEntity tongzhijilu = new TongzhijiluEntity();
        tongzhijilu.setYuyuebianhao(yishengyuyue.getYuyuebianhao());
        tongzhijilu.setYishengzhanghao(yishengyuyue.getYishengzhanghao());
        tongzhijilu.setZhanghao(yishengyuyue.getZhanghao());
        tongzhijilu.setTongzhileixing(tongzhiType);
        tongzhijilu.setJiuzhenshijian(jiuzhenTime);
        tongzhijilu.setFasongzhuangtai(FASONG_STATUS_PENDING);
        tongzhijilu.setChongshicishu(0);
        
        // 生成通知内容
        String content = generateNotificationContent(tongzhiType, yishengyuyue, yonghu, yisheng, jiuzhenTime);
        tongzhijilu.setTongzhineirong(content);
        
        // 保存通知记录
        tongzhijiluService.insert(tongzhijilu);
        
        // 立即尝试发送
        boolean success = doSendNotification(tongzhijilu, yonghu);
        
        // 更新发送状态
        if (success) {
            tongzhijilu.setFasongzhuangtai(FASONG_STATUS_SUCCESS);
            tongzhijilu.setFasongshijian(new Date());
            logger.info("通知发送成功，类型: {}，预约编号: {}", tongzhiType, yishengyuyue.getYuyuebianhao());
        } else {
            tongzhijilu.setFasongzhuangtai(FASONG_STATUS_FAILED);
            tongzhijilu.setShibaiyuanyin("发送失败，等待重试");
            tongzhijilu.setChongshicishu(1);
            logger.warn("通知发送失败，类型: {}，预约编号: {}", tongzhiType, yishengyuyue.getYuyuebianhao());
        }
        
        tongzhijiluService.updateById(tongzhijilu);
    }
    
    /**
     * 生成通知内容
     */
    private String generateNotificationContent(int tongzhiType, YishengyuyueEntity yishengyuyue,
                                               YonghuEntity yonghu, YishengEntity yisheng, Date jiuzhenTime) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日 HH:mm");
        String timeStr = sdf.format(jiuzhenTime);
        
        StringBuilder content = new StringBuilder();
        
        switch (tongzhiType) {
            case TONGZHI_TYPE_YUYUE_SUCCESS:
                content.append("【预约成功】尊敬的").append(yonghu != null ? yonghu.getXingming() : yishengyuyue.getZhanghao())
                       .append("，您已成功预约").append(yisheng != null ? yisheng.getYishengxingming() : yishengyuyue.getYishengzhanghao())
                       .append("医生的就诊服务。就诊时间：").append(timeStr)
                       .append("，请准时前往。如有变动请提前联系。");
                break;
            case TONGZHI_TYPE_ONE_DAY_BEFORE:
                content.append("【就诊提醒】尊敬的").append(yonghu != null ? yonghu.getXingming() : yishengyuyue.getZhanghao())
                       .append("，提醒您明天（").append(timeStr)
                       .append("）有预约就诊，医生：")
                       .append(yisheng != null ? yisheng.getYishengxingming() : yishengyuyue.getYishengzhanghao())
                       .append("，请提前做好准备。");
                break;
            case TONGZHI_TYPE_TODAY:
                content.append("【今日就诊】尊敬的").append(yonghu != null ? yonghu.getXingming() : yishengyuyue.getZhanghao())
                       .append("，您今天（").append(timeStr)
                       .append("）有预约就诊，医生：")
                       .append(yisheng != null ? yisheng.getYishengxingming() : yishengyuyue.getYishengzhanghao())
                       .append("，请准时到达医院。");
                break;
            default:
                content.append("【就诊通知】您有一条就诊相关通知，请查看预约详情。");
        }
        
        return content.toString();
    }
    
    /**
     * 实际发送通知
     */
    private boolean doSendNotification(TongzhijiluEntity tongzhijilu, YonghuEntity yonghu) {
        try {
            // 模拟发送通知（实际项目中这里可以调用短信API、推送服务等）
            // 例如：调用阿里云短信服务、腾讯云短信服务、或系统站内信等
            
            String phone = yonghu != null ? yonghu.getShouji() : null;
            if (phone == null || phone.isEmpty()) {
                logger.warn("用户手机号为空，无法发送通知");
                return false;
            }
            
            // 模拟发送延迟
            Thread.sleep(100);
            
            // 这里可以集成真实的短信发送服务
            // 例如：SmsUtil.sendSms(phone, tongzhijilu.getTongzhineirong());
            
            logger.info("通知已发送至手机: {}，内容: {}", phone, tongzhijilu.getTongzhineirong());
            
            // 模拟随机失败（用于测试重试机制）
            // return Math.random() > 0.3;
            
            return true;
            
        } catch (Exception e) {
            logger.error("发送通知时发生异常", e);
            return false;
        }
    }
    
    /**
     * 发送单条通知（用于重试）
     */
    @Override
    public boolean sendNotification(Long tongzhijiluId) {
        TongzhijiluEntity tongzhijilu = tongzhijiluService.selectById(tongzhijiluId);
        if (tongzhijilu == null) {
            logger.warn("通知记录不存在，ID: {}", tongzhijiluId);
            return false;
        }
        
        YonghuEntity yonghu = getUserInfo(tongzhijilu.getZhanghao());
        boolean success = doSendNotification(tongzhijilu, yonghu);
        
        if (success) {
            tongzhijilu.setFasongzhuangtai(FASONG_STATUS_SUCCESS);
            tongzhijilu.setFasongshijian(new Date());
            tongzhijilu.setShibaiyuanyin(null);
        } else {
            tongzhijilu.setFasongzhuangtai(FASONG_STATUS_FAILED);
            tongzhijilu.setChongshicishu(tongzhijilu.getChongshicishu() + 1);
            tongzhijilu.setShibaiyuanyin("重试发送失败，次数: " + tongzhijilu.getChongshicishu());
        }
        
        tongzhijiluService.updateById(tongzhijilu);
        return success;
    }
    
    /**
     * 重试发送失败的通知
     */
    @Override
    public void retryFailedNotifications() {
        logger.info("开始执行失败通知重试任务");
        
        // 查询发送失败且重试次数小于最大次数的通知
        EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("fasongzhuangtai", FASONG_STATUS_FAILED)
               .lt("chongshicishu", MAX_RETRY_COUNT);
        
        List<TongzhijiluEntity> failedList = tongzhijiluService.selectList(wrapper);
        
        logger.info("找到 {} 条需要重试的通知记录", failedList.size());
        
        for (TongzhijiluEntity tongzhijilu : failedList) {
            try {
                logger.info("重试发送通知，ID: {}，当前重试次数: {}", 
                    tongzhijilu.getId(), tongzhijilu.getChongshicishu());
                
                // 重置状态为待发送
                tongzhijilu.setFasongzhuangtai(FASONG_STATUS_PENDING);
                tongzhijiluService.updateById(tongzhijilu);
                
                // 尝试发送
                sendNotification(tongzhijilu.getId());
                
            } catch (Exception e) {
                logger.error("重试发送通知时发生异常，ID: {}", tongzhijilu.getId(), e);
            }
        }
        
        logger.info("失败通知重试任务执行完成");
    }
    
    /**
     * 获取用户信息
     */
    private YonghuEntity getUserInfo(String zhanghao) {
        try {
            EntityWrapper<YonghuEntity> wrapper = new EntityWrapper<>();
            wrapper.eq("zhanghao", zhanghao);
            return yonghuService.selectOne(wrapper);
        } catch (Exception e) {
            logger.warn("获取用户信息失败，账号: {}", zhanghao);
            return null;
        }
    }
    
    /**
     * 获取医生信息
     */
    private YishengEntity getDoctorInfo(String yishengzhanghao) {
        try {
            EntityWrapper<YishengEntity> wrapper = new EntityWrapper<>();
            wrapper.eq("yishengzhanghao", yishengzhanghao);
            return yishengService.selectOne(wrapper);
        } catch (Exception e) {
            logger.warn("获取医生信息失败，账号: {}", yishengzhanghao);
            return null;
        }
    }
    
    /**
     * 获取前一天的时间
     */
    private Date getOneDayBefore(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DAY_OF_MONTH, -1);
        return cal.getTime();
    }
}
