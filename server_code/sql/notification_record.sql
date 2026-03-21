-- 通知记录表
DROP TABLE IF EXISTS `notification_record`;
CREATE TABLE `notification_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `notification_type` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '通知类型',
  `related_id` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '关联ID',
  `recipient` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '接收人',
  `phone` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '手机号',
  `content` longtext COLLATE utf8mb4_unicode_ci COMMENT '通知内容',
  `status` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT 'pending' COMMENT '状态：pending待发送, success成功, failed失败, failed_final最终失败',
  `retry_count` int(11) DEFAULT 0 COMMENT '重试次数',
  `max_retry_count` int(11) DEFAULT 3 COMMENT '最大重试次数',
  `send_time` datetime DEFAULT NULL COMMENT '发送时间',
  `last_retry_time` datetime DEFAULT NULL COMMENT '最后重试时间',
  `error_message` longtext COLLATE utf8mb4_unicode_ci COMMENT '错误信息',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知记录';
