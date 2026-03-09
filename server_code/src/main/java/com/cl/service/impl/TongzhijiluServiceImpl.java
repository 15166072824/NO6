package com.cl.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;
import java.util.Date;
import java.util.Calendar;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.cl.utils.PageUtils;
import com.cl.utils.Query;


import com.cl.dao.TongzhijiluDao;
import com.cl.entity.TongzhijiluEntity;
import com.cl.service.TongzhijiluService;
import com.cl.entity.view.TongzhijiluView;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

@Service("tongzhijiluService")
public class TongzhijiluServiceImpl extends ServiceImpl<TongzhijiluDao, TongzhijiluEntity> implements TongzhijiluService {

    private static final Logger logger = LoggerFactory.getLogger(TongzhijiluServiceImpl.class);
    
    @Autowired
    private TongzhijiluDao tongzhijiluDao;
	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<TongzhijiluEntity> page = this.selectPage(
                new Query<TongzhijiluEntity>(params).getPage(),
                new EntityWrapper<TongzhijiluEntity>()
        );
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, Wrapper<TongzhijiluEntity> wrapper) {
		  Page<TongzhijiluView> page =new Query<TongzhijiluView>(params).getPage();
	        page.setRecords(baseMapper.selectListView(page,wrapper));
	    	PageUtils pageUtil = new PageUtils(page);
	    	return pageUtil;
 	}
    
	@Override
	public List<TongzhijiluView> selectListView(Wrapper<TongzhijiluEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public TongzhijiluView selectView(Wrapper<TongzhijiluEntity> wrapper) {
		return baseMapper.selectView(wrapper);
	}
	
	

    @Override
    public List<Map<String, Object>> selectValue(Map<String, Object> params, Wrapper<TongzhijiluEntity> wrapper) {
        return baseMapper.selectValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, Wrapper<TongzhijiluEntity> wrapper) {
        return baseMapper.selectTimeStatValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectGroup(Map<String, Object> params, Wrapper<TongzhijiluEntity> wrapper) {
        return baseMapper.selectGroup(params, wrapper);
    }
    
    /**
     * 通知类型常量
     */
    public static final int TYPE_APPOINTMENT_SUCCESS = 1;  // 预约成功通知
    public static final int TYPE_REMINDER = 2;             // 就诊提醒通知
    public static final int TYPE_ONE_DAY_BEFORE = 3;       // 就诊前1天提醒
    public static final int TYPE_ONE_HOUR_BEFORE = 4;      // 就诊前1小时提醒
    
    /**
     * 发送状态常量
     */
    public static final int STATUS_PENDING = 0;      // 待发送
    public static final int STATUS_SENDING = 1;      // 发送中
    public static final int STATUS_SUCCESS = 2;      // 发送成功
    public static final int STATUS_FAILED = 3;       // 发送失败
    
    /**
     * 接收状态常量
     */
    public static final int RECEIVE_UNRECEIVED = 0;  // 未接收
    public static final int RECEIVE_RECEIVED = 1;    // 已接收
    public static final int RECEIVE_READ = 2;        // 已读
    
    /**
     * 最大重试次数
     */
    public static final int MAX_RETRY_COUNT = 3;

    @Override
    public void createAppointmentNotifications(String yuyuebianhao, String yishengzhanghao, String zhanghao, 
            Date yuyueshijian, String yishengxinxi) {
        
        Date now = new Date();
        
        // 1. 创建预约成功通知（立即发送）
        TongzhijiluEntity successNotification = new TongzhijiluEntity();
        successNotification.setYuyuebianhao(yuyuebianhao);
        successNotification.setYishengzhanghao(yishengzhanghao);
        successNotification.setZhanghao(zhanghao);
        successNotification.setTongzhileixing(TYPE_APPOINTMENT_SUCCESS);
        successNotification.setTongzhineirong("您的预约已成功！预约医生：" + yishengxinxi + "，预约时间：" + yuyueshijian);
        successNotification.setFasongzhuangtai(STATUS_PENDING);
        successNotification.setJieshouzhuangtai(RECEIVE_UNRECEIVED);
        successNotification.setChongshicishu(0);
        successNotification.setJihuafasongshijian(now);
        successNotification.setChulizhuangtai(0);
        this.insert(successNotification);
        
        // 立即发送预约成功通知
        sendNotification(successNotification);
        
        // 2. 创建就诊前1天提醒
        Calendar oneDayBefore = Calendar.getInstance();
        oneDayBefore.setTime(yuyueshijian);
        oneDayBefore.add(Calendar.DAY_OF_MONTH, -1);
        
        // 如果就诊时间减去1天已经过了，就不创建这个提醒
        if (oneDayBefore.getTime().after(now)) {
            TongzhijiluEntity oneDayNotification = new TongzhijiluEntity();
            oneDayNotification.setYuyuebianhao(yuyuebianhao);
            oneDayNotification.setYishengzhanghao(yishengzhanghao);
            oneDayNotification.setZhanghao(zhanghao);
            oneDayNotification.setTongzhileixing(TYPE_ONE_DAY_BEFORE);
            oneDayNotification.setTongzhineirong("就诊提醒：您明天有预约就诊！医生：" + yishengxinxi + "，就诊时间：" + yuyueshijian);
            oneDayNotification.setFasongzhuangtai(STATUS_PENDING);
            oneDayNotification.setJieshouzhuangtai(RECEIVE_UNRECEIVED);
            oneDayNotification.setChongshicishu(0);
            oneDayNotification.setJihuafasongshijian(oneDayBefore.getTime());
            oneDayNotification.setChulizhuangtai(0);
            this.insert(oneDayNotification);
            
            // 立即发送（根据需求，预约成功后立即发送所有后续提醒）
            sendNotification(oneDayNotification);
        }
        
        // 3. 创建就诊前1小时提醒
        Calendar oneHourBefore = Calendar.getInstance();
        oneHourBefore.setTime(yuyueshijian);
        oneHourBefore.add(Calendar.HOUR_OF_DAY, -1);
        
        // 如果就诊时间减去1小时已经过了，就不创建这个提醒
        if (oneHourBefore.getTime().after(now)) {
            TongzhijiluEntity oneHourNotification = new TongzhijiluEntity();
            oneHourNotification.setYuyuebianhao(yuyuebianhao);
            oneHourNotification.setYishengzhanghao(yishengzhanghao);
            oneHourNotification.setZhanghao(zhanghao);
            oneHourNotification.setTongzhileixing(TYPE_ONE_HOUR_BEFORE);
            oneHourNotification.setTongzhineirong("就诊提醒：您1小时后有预约就诊！医生：" + yishengxinxi + "，就诊时间：" + yuyueshijian);
            oneHourNotification.setFasongzhuangtai(STATUS_PENDING);
            oneHourNotification.setJieshouzhuangtai(RECEIVE_UNRECEIVED);
            oneHourNotification.setChongshicishu(0);
            oneHourNotification.setJihuafasongshijian(oneHourBefore.getTime());
            oneHourNotification.setChulizhuangtai(0);
            this.insert(oneHourNotification);
            
            // 立即发送（根据需求，预约成功后立即发送所有后续提醒）
            sendNotification(oneHourNotification);
        }
        
        // 4. 创建就诊提醒通知（就诊当天）
        Calendar appointmentDay = Calendar.getInstance();
        appointmentDay.setTime(yuyueshijian);
        appointmentDay.set(Calendar.HOUR_OF_DAY, 8);
        appointmentDay.set(Calendar.MINUTE, 0);
        appointmentDay.set(Calendar.SECOND, 0);
        
        // 如果当天早上8点已经过了，使用当前时间
        if (appointmentDay.getTime().before(now)) {
            appointmentDay.setTime(now);
        }
        
        TongzhijiluEntity reminderNotification = new TongzhijiluEntity();
        reminderNotification.setYuyuebianhao(yuyuebianhao);
        reminderNotification.setYishengzhanghao(yishengzhanghao);
        reminderNotification.setZhanghao(zhanghao);
        reminderNotification.setTongzhileixing(TYPE_REMINDER);
        reminderNotification.setTongzhineirong("就诊提醒：您今天有预约就诊！医生：" + yishengxinxi + "，就诊时间：" + yuyueshijian);
        reminderNotification.setFasongzhuangtai(STATUS_PENDING);
        reminderNotification.setJieshouzhuangtai(RECEIVE_UNRECEIVED);
        reminderNotification.setChongshicishu(0);
        reminderNotification.setJihuafasongshijian(appointmentDay.getTime());
        reminderNotification.setChulizhuangtai(0);
        this.insert(reminderNotification);
        
        // 立即发送（根据需求，预约成功后立即发送所有后续提醒）
        sendNotification(reminderNotification);
        
        logger.info("已为预约 {} 创建并发送所有通知记录", yuyuebianhao);
    }

    @Override
    public boolean sendNotification(TongzhijiluEntity tongzhijilu) {
        try {
            // 更新发送状态为发送中
            tongzhijilu.setFasongzhuangtai(STATUS_SENDING);
            this.updateById(tongzhijilu);
            
            // 模拟发送通知（实际项目中这里应该是调用短信API、推送服务等）
            boolean sendSuccess = simulateSendNotification(tongzhijilu);
            
            if (sendSuccess) {
                // 发送成功
                tongzhijilu.setFasongzhuangtai(STATUS_SUCCESS);
                tongzhijilu.setShijifasongshijian(new Date());
                tongzhijilu.setShibaiyuanyin(null);
                this.updateById(tongzhijilu);
                logger.info("通知 {} 发送成功", tongzhijilu.getId());
                return true;
            } else {
                // 发送失败
                throw new RuntimeException("模拟发送失败");
            }
        } catch (Exception e) {
            // 发送失败，更新状态
            tongzhijilu.setFasongzhuangtai(STATUS_FAILED);
            tongzhijilu.setShibaiyuanyin(e.getMessage());
            tongzhijilu.setChongshicishu(tongzhijilu.getChongshicishu() + 1);
            this.updateById(tongzhijilu);
            logger.error("通知 {} 发送失败: {}", tongzhijilu.getId(), e.getMessage());
            return false;
        }
    }
    
    /**
     * 模拟发送通知
     * 实际项目中应该调用短信API、推送服务等
     */
    private boolean simulateSendNotification(TongzhijiluEntity tongzhijilu) {
        // 这里模拟发送，实际项目中替换为真实的通知发送逻辑
        // 例如：调用阿里云短信服务、极光推送等
        
        // 模拟95%的成功率
        double random = Math.random();
        if (random > 0.05) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void retryFailedNotifications() {
        // 查询发送失败且重试次数小于最大重试次数的通知
        Wrapper<TongzhijiluEntity> wrapper = new EntityWrapper<TongzhijiluEntity>()
                .eq("fasongzhuangtai", STATUS_FAILED)
                .lt("chongshicishu", MAX_RETRY_COUNT);
        
        List<TongzhijiluEntity> failedNotifications = this.selectList(wrapper);
        
        logger.info("发现 {} 条需要重试的通知记录", failedNotifications.size());
        
        for (TongzhijiluEntity notification : failedNotifications) {
            logger.info("重试发送通知 {}，当前重试次数: {}", notification.getId(), notification.getChongshicishu());
            sendNotification(notification);
        }
    }

    @Override
    public void updateReceiveStatus(Long id, Integer status) {
        TongzhijiluEntity notification = this.selectById(id);
        if (notification != null) {
            notification.setJieshouzhuangtai(status);
            if (status == RECEIVE_RECEIVED || status == RECEIVE_READ) {
                notification.setJieshoushijian(new Date());
            }
            this.updateById(notification);
            logger.info("更新通知 {} 接收状态为 {}", id, status);
        }
    }

}
