package com.cl.task;

import com.cl.entity.TongzhijiluEntity;
import com.cl.service.TongzhijiluService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * 通知定时任务
 * 用于自动重试发送失败的通知
 */
@Component
@EnableScheduling
public class NotificationTask {
	
	@Autowired
	private TongzhijiluService tongzhijiluService;
	
	/**
	 * 每5分钟自动重试发送失败的通知
	 * 只重试重试次数小于3次的通知
	 */
	@Scheduled(cron = "0 */5 * * * ?")
	public void autoRetryFailedNotifications() {
		// 查询发送失败且重试次数小于3次的通知
		List<TongzhijiluEntity> failedNotifications = tongzhijiluService.selectFailedNotifications(3);
		
		if (failedNotifications == null || failedNotifications.isEmpty()) {
			return;
		}
		
		System.out.println("[" + new Date() + "] 开始自动重试发送失败的通知，共" + failedNotifications.size() + "条");
		
		int successCount = 0;
		int failCount = 0;
		
		for (TongzhijiluEntity notification : failedNotifications) {
			try {
				boolean success = tongzhijiluService.retrySendNotification(notification.getId());
				if (success) {
					successCount++;
				} else {
					failCount++;
				}
			} catch (Exception e) {
				failCount++;
				e.printStackTrace();
			}
		}
		
		System.out.println("[" + new Date() + "] 自动重试完成，成功：" + successCount + "条，失败：" + failCount + "条");
	}
}
