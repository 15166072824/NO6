package com.cl.service;

import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.entity.YishengEntity;
import com.cl.entity.YonghuEntity;

import java.util.Date;
import java.util.List;

/**
 * 通知服务接口
 * 用于处理就诊通知的发送
 */
public interface NotificationService {
	
	/**
	 * 预约审核通过后，立即发送所有后续提醒
	 * 包括：预约成功通知、就诊前一天提醒、就诊当天提醒
	 * 
	 * @param yuyue 预约信息
	 * @param yisheng 医生信息
	 * @param yonghu 用户信息
	 * @return 是否全部发送成功
	 */
	boolean sendAllNotificationsAfterApproval(YishengyuyueEntity yuyue, YishengEntity yisheng, YonghuEntity yonghu);
	
	/**
	 * 发送单条通知
	 * 
	 * @param notification 通知记录
	 * @return 是否发送成功
	 */
	boolean sendNotification(TongzhijiluEntity notification);
	
	/**
	 * 创建通知记录（不发送）
	 * 
	 * @param yuyue 预约信息
	 * @param yisheng 医生信息
	 * @param yonghu 用户信息
	 * @param tongzhileixing 通知类型（1-预约成功通知 2-就诊前一天提醒 3-就诊当天提醒）
	 * @param scheduledTime 计划发送时间
	 * @return 创建的通知记录
	 */
	TongzhijiluEntity createNotificationRecord(YishengyuyueEntity yuyue, YishengEntity yisheng, 
			YonghuEntity yonghu, Integer tongzhileixing, Date scheduledTime);
	
	/**
	 * 生成通知内容
	 * 
	 * @param tongzhileixing 通知类型
	 * @param yuyue 预约信息
	 * @param yisheng 医生信息
	 * @param yonghu 用户信息
	 * @return 通知内容
	 */
	String generateNotificationContent(Integer tongzhileixing, YishengyuyueEntity yuyue, 
			YishengEntity yisheng, YonghuEntity yonghu);
	
	/**
	 * 获取通知类型名称
	 * 
	 * @param tongzhileixing 通知类型
	 * @return 类型名称
	 */
	String getNotificationTypeName(Integer tongzhileixing);
}
