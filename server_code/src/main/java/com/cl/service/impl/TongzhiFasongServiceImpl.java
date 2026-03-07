package com.cl.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.*;
import com.cl.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 通知发送服务实现类
 */
@Service("tongzhiFasongService")
public class TongzhiFasongServiceImpl implements TongzhiFasongService {

    @Autowired
    private TongzhijiluService tongzhijiluService;

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Autowired
    private YishengService yishengService;

    @Autowired
    private YonghuService yonghuService;

    @Autowired
    private YishengyuyueService yishengyuyueService;

    private static final int MAX_RETRY_COUNT = 3;

    @Override
    @Transactional
    public void createAllNotifications(YishengyuyueEntity yuyue) {
        if (yuyue == null || yuyue.getYuyueshijian() == null) {
            return;
        }

        Date yuyueTime = yuyue.getYuyueshijian();
        Date now = new Date();

        // 1. 创建预约成功通知（立即发送）
        createNotificationRecord(yuyue, 1, now, "预约成功通知");

        // 2. 创建就诊前一天提醒
        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(yuyueTime);
        cal1.add(Calendar.DAY_OF_MONTH, -1);
        cal1.set(Calendar.HOUR_OF_DAY, 9);
        cal1.set(Calendar.MINUTE, 0);
        cal1.set(Calendar.SECOND, 0);
        Date oneDayBefore = cal1.getTime();
        
        // 如果前一天时间已过，则立即发送
        if (oneDayBefore.before(now)) {
            oneDayBefore = now;
        }
        createNotificationRecord(yuyue, 2, oneDayBefore, "就诊前一天提醒");

        // 3. 创建就诊当天提醒
        Calendar cal2 = Calendar.getInstance();
        cal2.setTime(yuyueTime);
        cal2.set(Calendar.HOUR_OF_DAY, 7);
        cal2.set(Calendar.MINUTE, 0);
        cal2.set(Calendar.SECOND, 0);
        Date sameDay = cal2.getTime();
        
        // 如果当天提醒时间已过，则立即发送
        if (sameDay.before(now)) {
            sameDay = now;
        }
        createNotificationRecord(yuyue, 3, sameDay, "就诊当天提醒");
    }

    /**
     * 创建通知记录
     */
    private void createNotificationRecord(YishengyuyueEntity yuyue, Integer tongzhileixing, 
                                          Date jihuafasongshijian, String tongzhiTypeName) {
        // 获取医生和用户信息
        YishengEntity yisheng = yishengService.selectOne(
            new EntityWrapper<YishengEntity>().eq("yishengzhanghao", yuyue.getYishengzhanghao()));
        YonghuEntity yonghu = yonghuService.selectOne(
            new EntityWrapper<YonghuEntity>().eq("zhanghao", yuyue.getZhanghao()));

        // 生成通知内容
        String content = generateNotificationContent(tongzhileixing, yuyue, yisheng, yonghu);

        // 创建通知记录
        TongzhijiluEntity tongzhijilu = new TongzhijiluEntity();
        tongzhijilu.setYuyueid(yuyue.getId());
        tongzhijilu.setTongzhileixing(tongzhileixing);
        tongzhijilu.setTongzhineirong(content);
        tongzhijilu.setFasongzhuangtai(0); // 待发送
        tongzhijilu.setZhongshicishu(0);
        tongzhijilu.setZhanghao(yuyue.getZhanghao());
        tongzhijilu.setYishengzhanghao(yuyue.getYishengzhanghao());
        tongzhijilu.setJiuzhenshijian(yuyue.getYuyueshijian());
        tongzhijilu.setJihuafasongshijian(jihuafasongshijian);
        tongzhijilu.setAddtime(new Date());

        tongzhijiluService.insert(tongzhijilu);

        // 如果是立即发送的通知类型，立即执行发送
        if (jihuafasongshijian.compareTo(new Date()) <= 0) {
            sendNotification(tongzhijilu);
        }
    }

    @Override
    public boolean sendNotification(TongzhijiluEntity tongzhijilu) {
        try {
            // 模拟发送通知的逻辑
            // 实际项目中这里可能是调用短信API、推送服务等
            boolean sendSuccess = doSendNotification(tongzhijilu);

            if (sendSuccess) {
                tongzhijilu.setFasongzhuangtai(1); // 发送成功
                tongzhijilu.setFasongshijian(new Date());
                tongzhijilu.setShibaiyuanyin(null);
                
                // 同时创建就诊通知记录（用于前端展示）
                createJiuzhenTongzhi(tongzhijilu);
            } else {
                tongzhijilu.setFasongzhuangtai(2); // 发送失败
                tongzhijilu.setShibaiyuanyin("发送服务返回失败");
            }

            tongzhijiluService.updateById(tongzhijilu);
            return sendSuccess;

        } catch (Exception e) {
            tongzhijilu.setFasongzhuangtai(2); // 发送失败
            tongzhijilu.setShibaiyuanyin(e.getMessage());
            tongzhijiluService.updateById(tongzhijilu);
            return false;
        }
    }

    /**
     * 实际发送通知的方法
     */
    private boolean doSendNotification(TongzhijiluEntity tongzhijilu) {
        // 这里模拟通知发送
        // 实际项目中可以集成短信服务（如阿里云短信、腾讯云短信）或推送服务
        
        // 模拟发送成功率95%
        double random = Math.random();
        return random > 0.05;
    }

    @Override
    public void processPendingNotifications() {
        // 查询所有待发送且计划发送时间已到的通知
        EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("fasongzhuangtai", 0);
        wrapper.le("jihuafasongshijian", new Date());
        wrapper.orderBy("jihuafasongshijian", true);
        
        List<TongzhijiluEntity> pendingList = tongzhijiluService.selectList(wrapper);
        
        for (TongzhijiluEntity tongzhijilu : pendingList) {
            sendNotification(tongzhijilu);
        }
    }

    @Override
    public void retryFailedNotifications() {
        // 查询发送失败且重试次数未超过最大值的通知
        EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("fasongzhuangtai", 2);
        wrapper.lt("zhongshicishu", MAX_RETRY_COUNT);
        wrapper.orderBy("addtime", true);
        
        List<TongzhijiluEntity> failedList = tongzhijiluService.selectList(wrapper);
        
        for (TongzhijiluEntity tongzhijilu : failedList) {
            // 增加重试次数
            tongzhijilu.setZhongshicishu(tongzhijilu.getZhongshicishu() + 1);
            tongzhijilu.setFasongzhuangtai(0); // 重置为待发送状态
            tongzhijiluService.updateById(tongzhijilu);
            
            // 重新发送
            sendNotification(tongzhijilu);
        }
    }

    @Override
    public String generateNotificationContent(Integer tongzhileixing, YishengyuyueEntity yuyue, 
                                               YishengEntity yisheng, YonghuEntity yonghu) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        String yishengName = yisheng != null ? yisheng.getYishengxingming() : yuyue.getYishengzhanghao();
        String yonghuName = yonghu != null ? yonghu.getXingming() : yuyue.getZhanghao();
        
        StringBuilder content = new StringBuilder();
        
        switch (tongzhileixing) {
            case 1: // 预约成功通知
                content.append("【预约成功】尊敬的").append(yonghuName).append("，您已成功预约");
                content.append(yishengName).append("医生的就诊服务。");
                content.append("就诊时间：").append(sdf.format(yuyue.getYuyueshijian()));
                content.append("，请准时到达。");
                break;
            case 2: // 就诊前一天提醒
                content.append("【就诊提醒】尊敬的").append(yonghuName).append("，提醒您明天（");
                content.append(sdf.format(yuyue.getYuyueshijian()));
                content.append("）有预约的就诊，医生：").append(yishengName);
                content.append("，请提前做好准备。");
                break;
            case 3: // 就诊当天提醒
                content.append("【就诊提醒】尊敬的").append(yonghuName).append("，您今天（");
                content.append(sdf.format(yuyue.getYuyueshijian()));
                content.append("）有预约的就诊，医生：").append(yishengName);
                content.append("，请准时到达医院。");
                break;
            default:
                content.append("【就诊通知】尊敬的").append(yonghuName).append("，您有预约的就诊服务。");
        }
        
        return content.toString();
    }

    @Override
    @Transactional
    public void createJiuzhenTongzhi(TongzhijiluEntity tongzhijilu) {
        // 创建就诊通知记录（用于前端展示）
        JiuzhentongzhiEntity jiuzhentongzhi = new JiuzhentongzhiEntity();
        jiuzhentongzhi.setTongzhibianhao("TZ" + System.currentTimeMillis());
        jiuzhentongzhi.setYishengzhanghao(tongzhijilu.getYishengzhanghao());
        jiuzhentongzhi.setDianhua(null); // 可以从医生信息获取
        jiuzhentongzhi.setJiuzhenshijian(tongzhijilu.getJiuzhenshijian());
        jiuzhentongzhi.setTongzhishijian(new Date());
        jiuzhentongzhi.setZhanghao(tongzhijilu.getZhanghao());
        jiuzhentongzhi.setShouji(null); // 可以从用户信息获取
        
        // 根据通知类型设置备注
        String beizhu = "";
        switch (tongzhijilu.getTongzhileixing()) {
            case 1:
                beizhu = "预约成功通知";
                break;
            case 2:
                beizhu = "就诊前一天提醒";
                break;
            case 3:
                beizhu = "就诊当天提醒";
                break;
        }
        jiuzhentongzhi.setTongzhibeizhu(beizhu + "：" + tongzhijilu.getTongzhineirong());
        jiuzhentongzhi.setAddtime(new Date());
        
        jiuzhentongzhiService.insert(jiuzhentongzhi);
    }
}
