-- ----------------------------
-- Table structure for tongzhijilu
-- 通知记录表
-- ----------------------------
DROP TABLE IF EXISTS `tongzhijilu`;
CREATE TABLE `tongzhijilu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `yuyuebianhao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '预约编号',
  `tongzhileixing` int(11) DEFAULT NULL COMMENT '通知类型（1-预约成功通知 2-就诊前一天提醒 3-就诊当天提醒 4-就诊前一小时提醒）',
  `tongzhineirong` text COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '通知内容',
  `zhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '接收账号',
  `shouji` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '接收手机',
  `fasongzhuangtai` int(11) DEFAULT 0 COMMENT '发送状态（0-待发送 1-发送成功 2-发送失败）',
  `fasongshijian` datetime DEFAULT NULL COMMENT '发送时间',
  `chongshicishu` int(11) DEFAULT 0 COMMENT '重试次数',
  `shibaiyuanyin` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '失败原因',
  `yuyueshijian` datetime DEFAULT NULL COMMENT '预约时间（用于计算提醒时间）',
  `yishengzhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '医生账号',
  `yishengxingming` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '医生姓名',
  PRIMARY KEY (`id`),
  KEY `yuyuebianhao` (`yuyuebianhao`),
  KEY `fasongzhuangtai` (`fasongzhuangtai`),
  KEY `zhanghao` (`zhanghao`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知记录';
