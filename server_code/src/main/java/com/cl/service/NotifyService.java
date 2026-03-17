package com.cl.service;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.service.JiuzhentongzhiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Random;

@Service
public class NotifyService {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    // 最大重试次数
    private static final int MAX_RETRY_COUNT = 3;

    /**
     * 发送通知 - 增强版，包含用户接收状态判断
     * @param notification 通知实体
     * @return 发送是否成功
     */
    public boolean sendNotification(JiuzhentongzhiEntity notification) {
        try {
            // 模拟发送通知的逻辑
            // 实际项目中这里应该调用短信、邮件、推送等发送接口
            System.out.println("发送通知: " + notification.getTongzhibeizhu() + "，类型: " + getNotificationTypeName(notification.getTongzhileixing()));

            // 模拟发送过程 - 随机模拟成功或失败
            boolean sendSuccess = simulateSend(notification);

            if (sendSuccess) {
                // 更新发送状态为成功
                notification.setFasongzhuangtai(1);
                notification.setShibaiyuanyin(null);
                // 用户接收状态设为未确认，等待用户确认
                notification.setJieshouzhuangtai(0);
            } else {
                // 更新发送状态为失败
                notification.setFasongzhuangtai(2);
                notification.setShibaiyuanyin("发送失败：网络异常或用户设备离线");
                notification.setChongshicishu(
                    notification.getChongshicishu() != null ? notification.getChongshicishu() + 1 : 1
                );
            }

            // 保存通知状态
            jiuzhentongzhiService.updateById(notification);
            return sendSuccess;
        } catch (Exception e) {
            // 记录发送失败
            notification.setFasongzhuangtai(2);
            notification.setShibaiyuanyin("发送异常: " + e.getMessage());
            notification.setChongshicishu(
                notification.getChongshicishu() != null ? notification.getChongshicishu() + 1 : 1
            );
            jiuzhentongzhiService.updateById(notification);
            return false;
        }
    }

    /**
     * 模拟发送通知 - 实际项目中替换为真实的发送逻辑
     * @param notification 通知实体
     * @return 是否发送成功
     */
    private boolean simulateSend(JiuzhentongzhiEntity notification) {
        // 模拟发送成功率95%
        Random random = new Random();
        int success = random.nextInt(100);

        // 模拟网络延迟
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return success < 95; // 95%成功率
    }

    /**
     * 获取通知类型名称
     */
    private String getNotificationTypeName(Integer type) {
        if (type == null) return "未知类型";
        switch (type) {
            case 1: return "预约确认";
            case 2: return "就诊提醒";
            case 3: return "就诊前1天提醒";
            case 4: return "就诊前1小时提醒";
            default: return "未知类型";
        }
    }

    /**
     * 重试发送失败的通知 - 定时任务调用
     */
    public void retryFailedNotifications() {
        // 查询所有发送失败且重试次数小于最大次数的通知
        List<JiuzhentongzhiEntity> failedNotifications = jiuzhentongzhiService.selectList(
                new com.baomidou.mybatisplus.mapper.EntityWrapper<JiuzhentongzhiEntity>()
                        .eq("fasongzhuangtai", 2)
                        .lt("chongshicishu", MAX_RETRY_COUNT)
                        .orderBy("chongshicishu", true)
        );

        System.out.println("开始重试发送失败的通知，共 " + failedNotifications.size() + " 条");

        for (JiuzhentongzhiEntity notification : failedNotifications) {
            System.out.println("重试发送通知: " + notification.getTongzhibianhao() + "，第 " + (notification.getChongshicishu() + 1) + " 次重试");
            sendNotification(notification);
        }
    }

    /**
     * 更新用户接收状态 - 用户确认接收后调用
     * @param notificationId 通知ID
     * @param receiveStatus 接收状态（1:已接收, 2:接收失败）
     * @return 是否更新成功
     */
    public boolean updateUserReceiveStatus(Long notificationId, Integer receiveStatus) {
        try {
            JiuzhentongzhiEntity notification = jiuzhentongzhiService.selectById(notificationId);
            if (notification == null) {
                return false;
            }

            notification.setJieshouzhuangtai(receiveStatus);
            notification.setJieshoushijian(new Date());
            jiuzhentongzhiService.updateById(notification);

            System.out.println("更新用户接收状态成功: 通知ID=" + notificationId + ", 状态=" + receiveStatus);
            return true;
        } catch (Exception e) {
            System.err.println("更新用户接收状态失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 批量更新用户接收状态
     * @param notificationIds 通知ID列表
     * @param receiveStatus 接收状态
     * @return 更新成功的数量
     */
    public int batchUpdateReceiveStatus(List<Long> notificationIds, Integer receiveStatus) {
        int successCount = 0;
        for (Long id : notificationIds) {
            if (updateUserReceiveStatus(id, receiveStatus)) {
                successCount++;
            }
        }
        return successCount;
    }

    /**
     * 手动重试单条通知
     * @param notificationId 通知ID
     * @return 是否发送成功
     */
    public boolean retrySingleNotification(Long notificationId) {
        JiuzhentongzhiEntity notification = jiuzhentongzhiService.selectById(notificationId);
        if (notification == null) {
            return false;
        }

        // 重置发送状态为待发送
        notification.setFasongzhuangtai(0);
        jiuzhentongzhiService.updateById(notification);

        return sendNotification(notification);
    }

    /**
     * 生成通知编号
     */
    public String generateNotificationCode() {
        return "NT" + System.currentTimeMillis() + new Random().nextInt(1000);
    }

    /**
     * 统计通知发送情况
     * @return 统计结果
     */
    public NotificationStatistics getNotificationStatistics() {
        NotificationStatistics stats = new NotificationStatistics();

        // 统计各状态数量
        int pendingCount = jiuzhentongzhiService.selectCount(
            new com.baomidou.mybatisplus.mapper.EntityWrapper<JiuzhentongzhiEntity>()
                .eq("fasongzhuangtai", 0)
        );
        int successCount = jiuzhentongzhiService.selectCount(
            new com.baomidou.mybatisplus.mapper.EntityWrapper<JiuzhentongzhiEntity>()
                .eq("fasongzhuangtai", 1)
        );
        int failedCount = jiuzhentongzhiService.selectCount(
            new com.baomidou.mybatisplus.mapper.EntityWrapper<JiuzhentongzhiEntity>()
                .eq("fasongzhuangtai", 2)
        );

        stats.setPendingCount(pendingCount);
        stats.setSuccessCount(successCount);
        stats.setFailedCount(failedCount);
        stats.setTotalCount(pendingCount + successCount + failedCount);

        return stats;
    }

    /**
     * 通知统计内部类
     */
    public static class NotificationStatistics {
        private int pendingCount;   // 待发送
        private int successCount;   // 发送成功
        private int failedCount;    // 发送失败
        private int totalCount;     // 总数

        public int getPendingCount() { return pendingCount; }
        public void setPendingCount(int pendingCount) { this.pendingCount = pendingCount; }
        public int getSuccessCount() { return successCount; }
        public void setSuccessCount(int successCount) { this.successCount = successCount; }
        public int getFailedCount() { return failedCount; }
        public void setFailedCount(int failedCount) { this.failedCount = failedCount; }
        public int getTotalCount() { return totalCount; }
        public void setTotalCount(int totalCount) { this.totalCount = totalCount; }
    }
}
