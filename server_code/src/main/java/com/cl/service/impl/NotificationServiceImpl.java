package com.cl.service.impl;

import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.entity.YishengEntity;
import com.cl.entity.YonghuEntity;
import com.cl.service.NotificationService;
import com.cl.service.TongzhijiluService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Pattern;

/**
 * 通知服务实现类
 */
@Service
public class NotificationServiceImpl implements NotificationService {
	
	@Autowired
	private TongzhijiluService tongzhijiluService;
	
	// 手机号正则表达式
	private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
	
	@Override
	public boolean sendAllNotificationsAfterApproval(YishengyuyueEntity yuyue, YishengEntity yisheng, YonghuEntity yonghu) {
		if (yuyue == null || yisheng == null || yonghu == null) {
			return false;
		}
		
		boolean allSuccess = true;
		
		// 一次性生成并立即尝试发送所有3条通知
		// 1. 预约成功通知
		TongzhijiluEntity notification1 = createAndSendNotification(yuyue, yisheng, yonghu, 1);
		if (notification1 == null || notification1.getFasongzhuangtai() != 1) {
			allSuccess = false;
		}
		
		// 2. 就诊前一天提醒
		TongzhijiluEntity notification2 = createAndSendNotification(yuyue, yisheng, yonghu, 2);
		if (notification2 == null || notification2.getFasongzhuangtai() != 1) {
			allSuccess = false;
		}
		
		// 3. 就诊当天提醒
		TongzhijiluEntity notification3 = createAndSendNotification(yuyue, yisheng, yonghu, 3);
		if (notification3 == null || notification3.getFasongzhuangtai() != 1) {
			allSuccess = false;
		}
		
		return allSuccess;
	}
	
	/**
	 * 创建并发送通知（立即尝试发送）
	 */
	private TongzhijiluEntity createAndSendNotification(YishengyuyueEntity yuyue, YishengEntity yisheng, 
			YonghuEntity yonghu, Integer tongzhileixing) {
		
		// 先创建记录
		TongzhijiluEntity notification = createNotificationRecord(yuyue, yisheng, yonghu, tongzhileixing);
		
		// 立即尝试发送
		boolean success = sendNotification(notification);
		
		return notification;
	}
	
	@Override
	public boolean sendNotification(TongzhijiluEntity notification) {
		if (notification == null) {
			return false;
		}
		
		// 检查手机号是否有效
		String phone = notification.getShouji();
		if (!isValidPhone(phone)) {
			notification.setFasongzhuangtai(2); // 发送失败
			notification.setShibaiyuanyin("手机号格式无效: " + (phone == null ? "空" : phone));
			tongzhijiluService.updateById(notification);
			return false;
		}
		
		// 检查重试次数
		if (notification.getChongshicishu() >= 3) {
			notification.setFasongzhuangtai(2); // 发送失败
			notification.setShibaiyuanyin("已超过最大重试次数(3次)");
			tongzhijiluService.updateById(notification);
			return false;
		}
		
		// 执行发送
		boolean sendSuccess = doSend(notification);
		
		Date now = new Date();
		notification.setFasongshijian(now);
		notification.setChongshicishu(notification.getChongshicishu() + 1);
		
		if (sendSuccess) {
			notification.setFasongzhuangtai(1); // 发送成功
			notification.setShibaiyuanyin(null);
		} else {
			notification.setFasongzhuangtai(2); // 发送失败
			if (notification.getChongshicishu() >= 3) {
				notification.setShibaiyuanyin("发送失败，已达到最大重试次数(3次)");
			} else {
				notification.setShibaiyuanyin("发送失败，将进行第" + (notification.getChongshicishu() + 1) + "次重试");
			}
		}
		
		tongzhijiluService.updateById(notification);
		return sendSuccess;
	}
	
	/**
	 * 验证手机号是否有效
	 */
	private boolean isValidPhone(String phone) {
		if (phone == null || phone.trim().isEmpty()) {
			return false;
		}
		return PHONE_PATTERN.matcher(phone.trim()).matches();
	}
	
	/**
	 * 执行实际发送
	 * 规则：手机号合法就成功，不合法就失败（可预期，用于测试）
	 */
	private boolean doSend(TongzhijiluEntity notification) {
		// 发送前再次检查手机号
		if (!isValidPhone(notification.getShouji())) {
			return false;
		}
		// 手机号合法，发送成功
		return true;
	}
	
	@Override
	public TongzhijiluEntity createNotificationRecord(YishengyuyueEntity yuyue, YishengEntity yisheng, 
			YonghuEntity yonghu, Integer tongzhileixing) {
		
		TongzhijiluEntity notification = new TongzhijiluEntity();
		notification.setYuyuebianhao(yuyue.getYuyuebianhao());
		notification.setTongzhileixing(tongzhileixing);
		notification.setYishengzhanghao(yisheng.getYishengzhanghao());
		notification.setYishengxingming(yisheng.getYishengxingming());
		notification.setZhanghao(yonghu.getZhanghao());
		notification.setXingming(yonghu.getXingming());
		notification.setShouji(yonghu.getShouji());
		notification.setJiuzhenshijian(yuyue.getYuyueshijian());
		notification.setTongzhineirong(generateNotificationContent(tongzhileixing, yuyue, yisheng, yonghu));
		notification.setFasongzhuangtai(0); // 待发送
		notification.setChongshicishu(0);
		notification.setChuangjianshijian(new Date());
		
		tongzhijiluService.insert(notification);
		
		return notification;
	}
	
	@Override
	public String generateNotificationContent(Integer tongzhileixing, YishengyuyueEntity yuyue, 
			YishengEntity yisheng, YonghuEntity yonghu) {
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
		String yuyueTimeStr = yuyue.getYuyueshijian() != null ? sdf.format(yuyue.getYuyueshijian()) : "";
		
		switch (tongzhileixing) {
			case 1:
				return String.format("【预约成功】尊敬的%s，您已成功预约%s医生的就诊，预约时间：%s，请按时前往。",
						yonghu.getXingming(), yisheng.getYishengxingming(), yuyueTimeStr);
			case 2:
				return String.format("【就诊提醒】尊敬的%s，提醒您明天有预约的就诊，医生：%s，预约时间：%s，请提前做好准备。",
						yonghu.getXingming(), yisheng.getYishengxingming(), yuyueTimeStr);
			case 3:
				return String.format("【就诊提醒】尊敬的%s，提醒您今天有预约的就诊，医生：%s，预约时间：%s，请按时前往。",
						yonghu.getXingming(), yisheng.getYishengxingming(), yuyueTimeStr);
			default:
				return "就诊通知";
		}
	}
	
	@Override
	public String getNotificationTypeName(Integer tongzhileixing) {
		switch (tongzhileixing) {
			case 1:
				return "预约成功通知";
			case 2:
				return "就诊前一天提醒";
			case 3:
				return "就诊当天提醒";
			default:
				return "未知类型";
		}
	}
}
