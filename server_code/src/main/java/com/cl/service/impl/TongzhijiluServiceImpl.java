package com.cl.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;
import java.util.Date;
import java.util.Calendar;
import java.text.SimpleDateFormat;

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

@Service("tongzhijiluService")
public class TongzhijiluServiceImpl extends ServiceImpl<TongzhijiluDao, TongzhijiluEntity> implements TongzhijiluService {

    	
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
	public List<TongzhijiluEntity> selectRetryList(Integer maxRetryCount) {
		return baseMapper.selectRetryList(maxRetryCount);
	}
	
	@Override
	public boolean retrySendNotification(Long id) {
		TongzhijiluEntity record = this.selectById(id);
		if (record == null) {
			return false;
		}
		
		// 模拟发送通知
		boolean sendSuccess = simulateSendNotification(record);
		
		if (sendSuccess) {
			record.setFasongzhuangtai(1); // 发送成功
			record.setFasongshijian(new Date());
			record.setShibaiyuanyin(null);
		} else {
			record.setFasongzhuangtai(2); // 发送失败
			record.setRetryCount(record.getRetryCount() + 1);
			record.setShibaiyuanyin("网络连接失败");
		}
		
		return this.updateById(record);
	}
	
	@Override
	public boolean batchRetrySendNotifications(Long[] ids) {
		if (ids == null || ids.length == 0) {
			return false;
		}
		
		boolean allSuccess = true;
		for (Long id : ids) {
			if (!retrySendNotification(id)) {
				allSuccess = false;
			}
		}
		return allSuccess;
	}
	
	@Override
	public boolean markAsReceived(Long id) {
		TongzhijiluEntity record = this.selectById(id);
		if (record == null) {
			return false;
		}
		record.setJieshouzhuangtai(1); // 已接收
		record.setJieshoushijian(new Date());
		return this.updateById(record);
	}
	
	@Override
	public boolean markAsRead(Long id) {
		TongzhijiluEntity record = this.selectById(id);
		if (record == null) {
			return false;
		}
		record.setJieshouzhuangtai(2); // 已读
		return this.updateById(record);
	}
	
	@Override
	public boolean createNotificationsForAppointment(String yuyuebianhao, String yishengzhanghao, 
	        String zhanghao, Date jiuzhenshijian, String doctorName, String userPhone) {
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
		Date now = new Date();
		
		// 1. 创建预约成功通知（立即发送）
		TongzhijiluEntity successNotify = new TongzhijiluEntity();
		successNotify.setYuyuebianhao(yuyuebianhao);
		successNotify.setYishengzhanghao(yishengzhanghao);
		successNotify.setZhanghao(zhanghao);
		successNotify.setTongzhileixing(1);
		successNotify.setTongzhineirong("预约成功！您已预约" + doctorName + "医生，就诊时间为：" + sdf.format(jiuzhenshijian));
		successNotify.setFasongzhuangtai(0); // 待发送
		successNotify.setJieshouzhuangtai(0); // 未接收
		successNotify.setRetryCount(0);
		successNotify.setYujifasongshijian(now);
		successNotify.setJiuzhenshijian(jiuzhenshijian);
		successNotify.setAddtime(now);
		
		// 2. 创建就诊前一天提醒
		TongzhijiluEntity oneDayBeforeNotify = new TongzhijiluEntity();
		oneDayBeforeNotify.setYuyuebianhao(yuyuebianhao);
		oneDayBeforeNotify.setYishengzhanghao(yishengzhanghao);
		oneDayBeforeNotify.setZhanghao(zhanghao);
		oneDayBeforeNotify.setTongzhileixing(2);
		oneDayBeforeNotify.setTongzhineirong("就诊提醒：您明天（" + sdf.format(jiuzhenshijian) + "）有就诊预约，请准时前往。");
		oneDayBeforeNotify.setFasongzhuangtai(0);
		oneDayBeforeNotify.setJieshouzhuangtai(0);
		oneDayBeforeNotify.setRetryCount(0);
		
		// 计算前一天的时间
		Calendar cal = Calendar.getInstance();
		cal.setTime(jiuzhenshijian);
		cal.add(Calendar.DAY_OF_MONTH, -1);
		oneDayBeforeNotify.setYujifasongshijian(cal.getTime());
		oneDayBeforeNotify.setJiuzhenshijian(jiuzhenshijian);
		oneDayBeforeNotify.setAddtime(now);
		
		// 3. 创建就诊当天提醒
		TongzhijiluEntity sameDayNotify = new TongzhijiluEntity();
		sameDayNotify.setYuyuebianhao(yuyuebianhao);
		sameDayNotify.setYishengzhanghao(yishengzhanghao);
		sameDayNotify.setZhanghao(zhanghao);
		sameDayNotify.setTongzhileixing(3);
		sameDayNotify.setTongzhineirong("就诊提醒：您今天（" + sdf.format(jiuzhenshijian) + "）有就诊预约，请准时前往。");
		sameDayNotify.setFasongzhuangtai(0);
		sameDayNotify.setJieshouzhuangtai(0);
		sameDayNotify.setRetryCount(0);
		
		// 计算就诊当天早上8点
		Calendar cal2 = Calendar.getInstance();
		cal2.setTime(jiuzhenshijian);
		cal2.set(Calendar.HOUR_OF_DAY, 8);
		cal2.set(Calendar.MINUTE, 0);
		cal2.set(Calendar.SECOND, 0);
		sameDayNotify.setYujifasongshijian(cal2.getTime());
		sameDayNotify.setJiuzhenshijian(jiuzhenshijian);
		sameDayNotify.setAddtime(now);
		
		// 立即发送所有通知
		boolean success1 = sendNotificationImmediately(successNotify);
		boolean success2 = sendNotificationImmediately(oneDayBeforeNotify);
		boolean success3 = sendNotificationImmediately(sameDayNotify);
		
		return success1 && success2 && success3;
	}
	
	/**
	 * 模拟发送通知
	 */
	private boolean simulateSendNotification(TongzhijiluEntity record) {
		// 这里可以实现实际的通知发送逻辑，如短信、邮件、站内信等
		// 目前模拟90%成功率
		return Math.random() > 0.1;
	}
	
	/**
	 * 立即发送通知
	 */
	private boolean sendNotificationImmediately(TongzhijiluEntity record) {
		boolean sendSuccess = simulateSendNotification(record);
		
		if (sendSuccess) {
			record.setFasongzhuangtai(1); // 发送成功
			record.setFasongshijian(new Date());
		} else {
			record.setFasongzhuangtai(2); // 发送失败
			record.setShibaiyuanyin("网络连接失败");
		}
		
		return this.insert(record);
	}

}
