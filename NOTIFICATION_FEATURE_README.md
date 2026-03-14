# 就诊通知功能优化完成说明

## 一、功能概述

本次优化实现了医院管理系统的就诊通知功能，主要包括：

1. **预约成功即时通知** - 用户预约成功后立即创建所有后续提醒
2. **分时段发送机制** - 根据就诊时间自动计算并发送不同阶段的提醒
3. **失败重试机制** - 发送失败的通知自动重试，最多 3 次
4. **系统记录与监控** - 完整记录每次通知发送状态
5. **管理员后台管理** - 可查看、处理失败的通知记录

## 二、新增文件列表

### 后端文件（Java）

1. **实体类**
   - `NotificationLogEntity.java` - 通知日志实体
   - `NotificationLogView.java` - 通知日志视图对象

2. **DAO 层**
   - `NotificationLogDao.java` - 通知日志数据访问层

3. **Service 层**
   - `NotificationLogService.java` - 通知日志服务接口
   - `NotificationLogServiceImpl.java` - 通知日志服务实现
   - `NotificationService.java` - 通知服务接口
   - `NotificationServiceImpl.java` - 通知服务实现（包含定时任务）

4. **Controller 层**
   - `NotificationLogController.java` - 通知日志控制器

5. **Mapper XML**
   - `NotificationLogDao.xml` - MyBatis 映射文件

6. **启动类修改**
   - `SpringbootSchemaApplication.java` - 添加@EnableScheduling 启用定时任务

### 前端文件（Vue）

1. **管理后台页面**
   - `manage_code/src/views/notificationlog/list.vue` - 通知日志列表页
   - `manage_code/src/views/notificationlog/formModel.vue` - 通知日志详情弹窗

### 数据库

1. **SQL 脚本**
   - 在 `cl515882190.sql` 末尾添加了 `notification_log` 表结构

## 三、核心功能说明

### 1. 预约成功触发逻辑

当用户成功预约医生后，系统会：

```java
// 在 YishengyuyueController.add() 方法中调用
notificationService.sendAppointmentSuccessNotification(
    yuyueId,           // 预约 ID
    yishengZhanghao,   // 医生账号
    yishengDianhua,    // 医生电话
    yonghuZhanghao,    // 用户账号
    yonghuShouji,      // 用户手机
    jiuzhenShijian     // 就诊时间
);
```

### 2. 通知类型与发送时间

系统会自动创建以下通知：

| 通知类型 | 接收人 | 发送时间 | 内容示例 |
|---------|--------|---------|---------|
| REMIND_24H | 患者 | 就诊前 24 小时 | 【就诊提醒】尊敬的 XXX，您明天 XX:XX 有就诊安排，医生：XXX，请准时到达。 |
| REMIND_1H | 患者 | 就诊前 1 小时 | 【就诊提醒】尊敬的 XXX，您 1 小时后 (XX:XX) 有就诊安排，医生：XXX，请提前做好准备。 |
| DOCTOR_REMIND | 医生 | 就诊前 30 分钟 | 【诊前提醒】XXX 医生，您将在 30 分钟后 (XX:XX) 为患者 XXX 看诊，请做好准备。 |

同时会在 `jiuzhentongzhi` 表中创建一条就诊通知记录。

### 3. 定时任务调度

系统在 `NotificationServiceImpl` 中实现了两个定时任务：

```java
// 每 5 分钟执行一次，检查并发送即将到期的通知
@Scheduled(cron = "0 */5 * * * ?")
public void processScheduledNotifications()

// 每小时执行一次，重试失败的通知
@Scheduled(cron = "0 0 */1 * * ?")
public void retryFailedNotifications()
```

### 4. 重试机制

- **最大重试次数**: 3 次
- **重试间隔**: 10 分钟 × (当前重试次数 + 1)
  - 第 1 次重试：10 分钟后
  - 第 2 次重试：20 分钟后
  - 第 3 次重试：30 分钟后
- **永久失败**: 超过 3 次重试后标记为永久失败，需要管理员手动处理

### 5. 发送状态管理

| sendStatus | 状态说明 | 说明 |
|-----------|---------|------|
| 0 | 待发送 | 通知已创建，等待发送 |
| 1 | 已发送 | 通知已成功发送 |
| -1 | 发送失败 | 发送失败（包括超过重试次数） |

## 四、管理员操作指南

### 查看通知日志

1. 登录管理后台
2. 进入"通知日志管理"菜单
3. 可以查看：
   - 通知 ID、通知类型
   - 接收者信息（姓名、手机、账号）
   - 通知内容
   - 发送状态、重试次数
   - 计划时间、实际发送时间
   - 失败原因

### 处理失败通知

1. 在列表中找到发送状态为"失败"的记录
2. 点击"重试"按钮
3. 系统会将该通知重新加入发送队列
4. 通知将在 5 分钟内重新尝试发送

### 筛选查询

支持按以下条件筛选：
- 通知 ID
- 通知类型（24 小时前提醒/1 小时前提醒/医生诊前提醒）
- 发送状态（待发送/已发送/失败）

## 五、数据库表结构

### notification_log 表

```sql
CREATE TABLE `notification_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `notification_id` varchar(200) NOT NULL COMMENT '通知 ID',
  `notification_type` varchar(50) NOT NULL COMMENT '通知类型',
  `recipient_account` varchar(200) DEFAULT NULL COMMENT '接收者账号',
  `recipient_phone` varchar(200) DEFAULT NULL COMMENT '接收者手机',
  `recipient_name` varchar(200) DEFAULT NULL COMMENT '接收者姓名',
  `content` longtext COMMENT '通知内容',
  `send_status` int(11) DEFAULT '0' COMMENT '发送状态 (0:待发送，1:已发送，-1:发送失败)',
  `fail_reason` longtext COMMENT '失败原因',
  `retry_count` int(11) DEFAULT '0' COMMENT '重试次数',
  `next_retry_time` datetime DEFAULT NULL COMMENT '下次重试时间',
  `scheduled_time` datetime DEFAULT NULL COMMENT '计划发送时间',
  `send_time` datetime DEFAULT NULL COMMENT '实际发送时间',
  PRIMARY KEY (`id`),
  KEY `idx_notification_id` (`notification_id`),
  KEY `idx_send_status` (`send_status`),
  KEY `idx_next_retry_time` (`next_retry_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## 六、配置说明

### 短信发送接口

当前代码中使用模拟的短信发送方法 `sendSms()`，实际使用时需要替换为真实的短信服务商 API：

```java
private boolean sendSms(String phone, String content) {
    // TODO: 替换为实际的短信发送接口
    // 例如：阿里云短信、腾讯云短信等
    System.out.println("=== 发送短信 ===");
    System.out.println("手机号：" + phone);
    System.out.println("内容：" + content);
    System.out.println("===============");
    return true; // 返回 true 表示发送成功
}
```

### 定时任务开关

如需关闭定时任务，可在 Spring Boot 配置文件中设置：

```yaml
spring:
  task:
    scheduling:
      enabled: false
```

## 七、测试建议

1. **预约成功测试**
   - 创建一个预约记录
   - 检查 `notification_log` 表是否生成 3 条通知记录
   - 检查 `jiuzhentongzhi` 表是否生成就诊通知

2. **定时任务测试**
   - 修改通知的计划时间为当前时间之前
   - 等待 5 分钟，查看控制台日志确认是否发送
   - 检查 send_status 是否更新为 1

3. **重试机制测试**
   - 将 `sendSms()` 方法改为始终返回 false
   - 观察重试次数是否正确累加
   - 验证超过 3 次后状态变为 -1

4. **手动重试测试**
   - 找到发送失败的通知
   - 点击"重试"按钮
   - 确认通知是否重新发送

## 八、注意事项

1. **时区问题**: 所有时间使用 GMT+8 时区（北京时间）
2. **事务处理**: 预约创建和通知创建在同一事务中，保证数据一致性
3. **异常处理**: 通知发送失败不影响预约主流程
4. **性能优化**: 建议在生产环境配置合适的线程池参数
5. **日志记录**: 建议在 `sendSms()` 方法中添加详细的日志记录

## 九、后续优化建议

1. **多渠道通知**: 增加邮件、APP 推送、微信公众号等通知方式
2. **模板管理**: 实现可配置的通知模板，支持自定义内容
3. **发送频率控制**: 避免同一用户在短时间内收到过多通知
4. **统计分析**: 增加通知送达率、打开率等统计功能
5. **优先级队列**: 根据通知紧急程度设置不同的发送优先级

---

**完成时间**: 2025-03-14  
**开发人员**: AI Assistant  
**版本**: v1.0
