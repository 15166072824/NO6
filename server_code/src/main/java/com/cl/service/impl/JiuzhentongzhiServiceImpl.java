package com.cl.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.List;
import java.util.Date;
import java.util.Calendar;
import java.util.HashMap;
import java.text.SimpleDateFormat;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.cl.utils.PageUtils;
import com.cl.utils.Query;


import com.cl.dao.JiuzhentongzhiDao;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.service.JiuzhentongzhiService;
import com.cl.entity.view.JiuzhentongzhiView;

@Service("jiuzhentongzhiService")
public class JiuzhentongzhiServiceImpl extends ServiceImpl<JiuzhentongzhiDao, JiuzhentongzhiEntity> implements JiuzhentongzhiService {

    @Autowired
    private JiuzhentongzhiDao jiuzhentongzhiDao;
    
    // 发送状态常量
    public static final int SEND_STATUS_PENDING = 0;      // 待发送
    public static final int SEND_STATUS_SENDING = 1;      // 发送中
    public static final int SEND_STATUS_SUCCESS = 2;      // 发送成功
    public static final int SEND_STATUS_FAILED = 3;       // 发送失败
    
    // 接收状态常量
    public static final int RECEIVE_STATUS_UNRECEIVED = 0; // 未接收
    public static final int RECEIVE_STATUS_RECEIVED = 1;   // 已接收
    public static final int RECEIVE_STATUS_READ = 2;       // 已读
    
    // 通知类型常量
    public static final int NOTIFY_TYPE_APPOINTMENT = 1;   // 预约成功通知
    public static final int NOTIFY_TYPE_BEFORE_VISIT = 2;  // 就诊前提醒
    public static final int NOTIFY_TYPE_VISIT_DAY = 3;     // 就诊当天提醒
    
    // 最大重试次数
    public static final int MAX_RETRY_COUNT = 3;
    
    	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<JiuzhentongzhiEntity> page = this.selectPage(
                new Query<JiuzhentongzhiEntity>(params).getPage(),
                new EntityWrapper<JiuzhentongzhiEntity>()
        );
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, Wrapper<JiuzhentongzhiEntity> wrapper) {
		  Page<JiuzhentongzhiView> page =new Query<JiuzhentongzhiView>(params).getPage();
	        page.setRecords(baseMapper.selectListView(page,wrapper));
	    	PageUtils pageUtil = new PageUtils(page);
	    	return pageUtil;
 	}
    
	@Override
	public List<JiuzhentongzhiView> selectListView(Wrapper<JiuzhentongzhiEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public JiuzhentongzhiView selectView(Wrapper<JiuzhentongzhiEntity> wrapper) {
		return baseMapper.selectView(wrapper);
	}
	
	@Override
	@Transactional
	public void createAppointmentNotifications(Long yuyueId, YishengyuyueEntity yishengyuyue) {
		if (yishengyuyue == null || yishengyuyue.getYuyueshijian() == null) {
			return;
		}
		
		Date appointmentTime = yishengyuyue.getYuyueshijian();
		Date now = new Date();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
		
		// 1. 创建预约成功通知（立即发送）
		JiuzhentongzhiEntity appointmentNotify = new JiuzhentongzhiEntity();
		appointmentNotify.setTongzhibianhao("TZ" + sdf.format(now) + "_" + yuyueId + "_1");
		appointmentNotify.setYishengzhanghao(yishengyuyue.getYishengzhanghao());
		appointmentNotify.setDianhua(yishengyuyue.getDianhua());
		appointmentNotify.setJiuzhenshijian(appointmentTime);
		appointmentNotify.setTongzhishijian(now);
		appointmentNotify.setZhanghao(yishengyuyue.getZhanghao());
		appointmentNotify.setShouji(yishengyuyue.getShouji());
		appointmentNotify.setTongzhibeizhu("您的预约已成功！就诊时间：" + new SimpleDateFormat("yyyy-MM-dd HH:mm").format(appointmentTime));
		appointmentNotify.setFasongzhuangtai(SEND_STATUS_PENDING);
		appointmentNotify.setJieshouzhuangtai(RECEIVE_STATUS_UNRECEIVED);
		appointmentNotify.setChongshicishu(0);
		appointmentNotify.setYuyueid(yuyueId);
		appointmentNotify.setTongzhileixing(NOTIFY_TYPE_APPOINTMENT);
		this.insert(appointmentNotify);
		
		// 异步发送预约成功通知（等待事务提交后再发送）
		asyncSendNotification(appointmentNotify.getId());
		
		// 2. 创建就诊前提醒（提前1天）
		Calendar beforeVisitCal = Calendar.getInstance();
		beforeVisitCal.setTime(appointmentTime);
		beforeVisitCal.add(Calendar.DAY_OF_YEAR, -1);
		Date beforeVisitTime = beforeVisitCal.getTime();
		
		// 如果提前1天已经过了，就不创建
		if (beforeVisitTime.after(now)) {
			JiuzhentongzhiEntity beforeVisitNotify = new JiuzhentongzhiEntity();
			beforeVisitNotify.setTongzhibianhao("TZ" + sdf.format(now) + "_" + yuyueId + "_2");
			beforeVisitNotify.setYishengzhanghao(yishengyuyue.getYishengzhanghao());
			beforeVisitNotify.setDianhua(yishengyuyue.getDianhua());
			beforeVisitNotify.setJiuzhenshijian(appointmentTime);
			beforeVisitNotify.setTongzhishijian(beforeVisitTime);
			beforeVisitNotify.setZhanghao(yishengyuyue.getZhanghao());
			beforeVisitNotify.setShouji(yishengyuyue.getShouji());
			beforeVisitNotify.setTongzhibeizhu("温馨提醒：您明天有就诊安排，请准时到达！就诊时间：" + new SimpleDateFormat("yyyy-MM-dd HH:mm").format(appointmentTime));
			beforeVisitNotify.setFasongzhuangtai(SEND_STATUS_PENDING);
			beforeVisitNotify.setJieshouzhuangtai(RECEIVE_STATUS_UNRECEIVED);
			beforeVisitNotify.setChongshicishu(0);
			beforeVisitNotify.setYuyueid(yuyueId);
			beforeVisitNotify.setTongzhileixing(NOTIFY_TYPE_BEFORE_VISIT);
			this.insert(beforeVisitNotify);
		}
		
		// 3. 创建就诊当天提醒（就诊当天早上8点）
		Calendar visitDayCal = Calendar.getInstance();
		visitDayCal.setTime(appointmentTime);
		visitDayCal.set(Calendar.HOUR_OF_DAY, 8);
		visitDayCal.set(Calendar.MINUTE, 0);
		visitDayCal.set(Calendar.SECOND, 0);
		Date visitDayTime = visitDayCal.getTime();
		
		// 如果就诊当天8点已经过了，就不创建
		if (visitDayTime.after(now)) {
			JiuzhentongzhiEntity visitDayNotify = new JiuzhentongzhiEntity();
			visitDayNotify.setTongzhibianhao("TZ" + sdf.format(now) + "_" + yuyueId + "_3");
			visitDayNotify.setYishengzhanghao(yishengyuyue.getYishengzhanghao());
			visitDayNotify.setDianhua(yishengyuyue.getDianhua());
			visitDayNotify.setJiuzhenshijian(appointmentTime);
			visitDayNotify.setTongzhishijian(visitDayTime);
			visitDayNotify.setZhanghao(yishengyuyue.getZhanghao());
			visitDayNotify.setShouji(yishengyuyue.getShouji());
			visitDayNotify.setTongzhibeizhu("今日就诊提醒：您今天有就诊安排，请准时到达！就诊时间：" + new SimpleDateFormat("yyyy-MM-dd HH:mm").format(appointmentTime));
			visitDayNotify.setFasongzhuangtai(SEND_STATUS_PENDING);
			visitDayNotify.setJieshouzhuangtai(RECEIVE_STATUS_UNRECEIVED);
			visitDayNotify.setChongshicishu(0);
			visitDayNotify.setYuyueid(yuyueId);
			visitDayNotify.setTongzhileixing(NOTIFY_TYPE_VISIT_DAY);
			this.insert(visitDayNotify);
		}
	}
	
	@Override
	@Transactional
	public boolean sendNotification(Long tongzhiId) {
		JiuzhentongzhiEntity tongzhi = this.selectById(tongzhiId);
		if (tongzhi == null) {
			return false;
		}
		
		// 更新为发送中状态
		tongzhi.setFasongzhuangtai(SEND_STATUS_SENDING);
		this.updateById(tongzhi);
		
		try {
			// 模拟发送通知（实际项目中这里调用短信接口、推送服务等）
			boolean sendResult = doSendNotification(tongzhi);
			
			if (sendResult) {
				// 发送成功
				tongzhi.setFasongzhuangtai(SEND_STATUS_SUCCESS);
				tongzhi.setShibaiyuanyin(null);
				this.updateById(tongzhi);
				return true;
			} else {
				// 发送失败
				throw new RuntimeException("通知发送失败");
			}
		} catch (Exception e) {
			// 发送失败，记录失败原因
			tongzhi.setFasongzhuangtai(SEND_STATUS_FAILED);
			tongzhi.setShibaiyuanyin(e.getMessage());
			Integer retryCount = tongzhi.getChongshicishu();
			if (retryCount == null) {
				retryCount = 0;
			}
			tongzhi.setChongshicishu(retryCount + 1);
			this.updateById(tongzhi);
			return false;
		}
	}
	
	/**
	 * 异步发送通知（用于事务提交后发送）
	 * @param tongzhiId 通知ID
	 */
	@Async
	public void asyncSendNotification(Long tongzhiId) {
		// 等待1秒，确保事务已提交
		try {
			Thread.sleep(1000);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
		
		System.out.println("【异步发送】开始发送通知 ID: " + tongzhiId);
		boolean success = sendNotification(tongzhiId);
		if (success) {
			System.out.println("【异步发送】通知发送成功 ID: " + tongzhiId);
		} else {
			System.out.println("【异步发送】通知发送失败 ID: " + tongzhiId);
		}
	}
	
	/**
	 * 实际发送通知的方法（模拟实现）
	 * 实际项目中这里应该调用短信接口、推送服务等
	 */
	private boolean doSendNotification(JiuzhentongzhiEntity tongzhi) {
		// 模拟发送逻辑
		// 实际项目中应该调用短信接口（如阿里云短信、腾讯云短信等）
		// 或者调用推送服务（如极光推送、个推等）
		
		String phone = tongzhi.getShouji();
		String content = tongzhi.getTongzhibeizhu();
		
		// 模拟发送成功率95%
		double random = Math.random();
		if (random > 0.05) {
			System.out.println("通知发送成功 - 手机号：" + phone + "，内容：" + content);
			return true;
		} else {
			System.out.println("通知发送失败 - 手机号：" + phone);
			return false;
		}
	}
	
	@Override
	@Transactional
	public boolean retryNotification(Long tongzhiId) {
		JiuzhentongzhiEntity tongzhi = this.selectById(tongzhiId);
		if (tongzhi == null) {
			return false;
		}
		
		// 检查重试次数
		Integer retryCount = tongzhi.getChongshicishu();
		if (retryCount == null) {
			retryCount = 0;
		}
		
		if (retryCount >= MAX_RETRY_COUNT) {
			// 超过最大重试次数
			tongzhi.setShibaiyuanyin("超过最大重试次数（" + MAX_RETRY_COUNT + "次）");
			this.updateById(tongzhi);
			return false;
		}
		
		// 重置状态为待发送
		tongzhi.setFasongzhuangtai(SEND_STATUS_PENDING);
		this.updateById(tongzhi);
		
		// 重新发送
		return sendNotification(tongzhiId);
	}
	
	@Override
	@Transactional
	public void updateReceiveStatus(Long tongzhiId, Integer status) {
		JiuzhentongzhiEntity tongzhi = this.selectById(tongzhiId);
		if (tongzhi != null) {
			tongzhi.setJieshouzhuangtai(status);
			this.updateById(tongzhi);
		}
	}
	
	@Override
	public PageUtils getFailedNotifications(Map<String, Object> params) {
		Wrapper<JiuzhentongzhiEntity> wrapper = new EntityWrapper<JiuzhentongzhiEntity>();
		wrapper.eq("fasongzhuangtai", SEND_STATUS_FAILED);
		
		// 添加排序，按重试次数升序，创建时间降序
		wrapper.orderBy("chongshicishu", true);
		wrapper.orderBy("addtime", false);
		
		Page<JiuzhentongzhiView> page = new Query<JiuzhentongzhiView>(params).getPage();
        page.setRecords(baseMapper.selectListView(page, wrapper));
    	PageUtils pageUtil = new PageUtils(page);
    	return pageUtil;
	}
	
	@Override
	@Transactional
	public Map<String, Object> batchRetryNotifications(Long[] ids) {
		Map<String, Object> result = new HashMap<>();
		int successCount = 0;
		int failCount = 0;
		List<String> failMessages = new java.util.ArrayList<>();
		
		for (Long id : ids) {
			try {
				boolean success = retryNotification(id);
				if (success) {
					successCount++;
				} else {
					failCount++;
					failMessages.add("ID " + id + ": 重试失败");
				}
			} catch (Exception e) {
				failCount++;
				failMessages.add("ID " + id + ": " + e.getMessage());
			}
		}
		
		result.put("successCount", successCount);
		result.put("failCount", failCount);
		result.put("failMessages", failMessages);
		return result;
	}
	


}
