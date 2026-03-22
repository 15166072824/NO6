-- Notification Log Table
DROP TABLE IF EXISTS `tongzhi_log`;
CREATE TABLE `tongzhi_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'Primary Key',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation Time',
  `tongzhi_id` bigint(20) DEFAULT NULL COMMENT 'Notification ID',
  `tongzhibianhao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Notification Number',
  `zhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Account',
  `shouji` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Phone',
  `status` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Status (Sending/Sent Successfully/Send Failed/Retrying)',
  `error_msg` longtext COLLATE utf8mb4_unicode_ci COMMENT 'Error Message',
  `retry_count` int(11) DEFAULT 0 COMMENT 'Retry Count',
  `send_time` datetime DEFAULT NULL COMMENT 'Send Time',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Notification Send Log';

-- Add new columns to jiuzhentongzhi table
ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN `tongzhizhuangtai` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT 'Pending' COMMENT 'Notification Status (Pending/Sending/Sent Successfully/Send Failed)' AFTER `tongzhibeizhu`,
ADD COLUMN `chongcishu` int(11) DEFAULT 0 COMMENT 'Retry Count' AFTER `tongzhizhuangtai`;
