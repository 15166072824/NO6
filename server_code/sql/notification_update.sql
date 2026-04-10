-- 就诊通知表更新
ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN `send_status` INT DEFAULT 0 COMMENT '发送状态：0-待发送、1-发送中、2-发送成功、3-发送失败' AFTER `tongzhibeizhu`,
ADD COLUMN `retry_count` INT DEFAULT 0 COMMENT '重试次数' AFTER `send_status`,
ADD COLUMN `max_retry_count` INT DEFAULT 3 COMMENT '最大重试次数' AFTER `retry_count`,
ADD COLUMN `tongzhi_type` INT COMMENT '通知类型：1-预约成功提醒、2-就诊前1天提醒、3-就诊前1小时提醒' AFTER `max_retry_count`,
ADD COLUMN `error_message` VARCHAR(500) COMMENT '错误信息' AFTER `tongzhi_type`;

-- 创建通知发送记录表
DROP TABLE IF EXISTS `tongzhisendrecord`;
CREATE TABLE `tongzhisendrecord` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `tongzhi_id` bigint(20) COMMENT '就诊通知ID',
  `tongzhibianhao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '通知编号',
  `zhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '账号',
  `shouji` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '手机',
  `send_status` INT DEFAULT NULL COMMENT '发送状态：0-待发送、1-发送中、2-发送成功、3-发送失败',
  `error_message` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '错误信息',
  `retry_count` int(11) DEFAULT NULL COMMENT '重试次数',
  `send_time` datetime DEFAULT NULL COMMENT '发送时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知发送记录表';
