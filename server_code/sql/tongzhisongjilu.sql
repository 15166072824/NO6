-- 通知发送记录表
-- 用于记录就诊通知的发送状态、接收状态以及重试机制

DROP TABLE IF EXISTS `tongzhisongjilu`;

CREATE TABLE `tongzhisongjilu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `tongzhibianhao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '通知编号',
  `yuyuebianhao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '预约编号',
  `yishengzhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '医生账号',
  `zhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户账号',
  `shouji` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '手机号',
  `tongzhileixing` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '通知类型(预约成功/就诊前1天/就诊前2小时/就诊前30分钟)',
  `tongzhineirong` text COLLATE utf8mb4_unicode_ci COMMENT '通知内容',
  `jihuafasongshijian` datetime DEFAULT NULL COMMENT '计划发送时间',
  `shijifasongshijian` datetime DEFAULT NULL COMMENT '实际发送时间',
  `fasongzhuangtai` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT '待发送' COMMENT '发送状态(待发送/发送中/发送成功/发送失败)',
  `jieshouzhuangtai` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT '未知' COMMENT '接收状态(已接收/未接收/未知)',
  `zhongcishu` int(11) DEFAULT '0' COMMENT '重试次数',
  `zuizhongshijian` datetime DEFAULT NULL COMMENT '最后重试时间',
  `cuowuxinxi` text COLLATE utf8mb4_unicode_ci COMMENT '错误信息',
  `chulizhuangtai` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT '未处理' COMMENT '处理状态(未处理/已处理/已忽略)',
  `chuliren` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '处理人',
  `chulishijian` datetime DEFAULT NULL COMMENT '处理时间',
  `chulibeizhu` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '处理备注',
  PRIMARY KEY (`id`),
  KEY `tongzhibianhao` (`tongzhibianhao`),
  KEY `yuyuebianhao` (`yuyuebianhao`),
  KEY `fasongzhuangtai` (`fasongzhuangtai`),
  KEY `chulizhuangtai` (`chulizhuangtai`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知发送记录';

-- 插入测试数据
LOCK TABLES `tongzhisongjilu` WRITE;
INSERT INTO `tongzhisongjilu` VALUES 
(1,'2025-03-27 07:44:24','1111111111','1111111111','医生账号1','账号1','13800138001','预约成功','您已成功预约医生账号1的就诊服务，就诊时间：2025-03-29 08:00:00','2025-03-27 15:44:24','2025-03-27 15:44:24','发送成功','已接收',0,NULL,'','已处理','admin','2025-03-27 15:44:24','系统自动处理'),
(2,'2025-03-27 07:44:24','1111111111','1111111111','医生账号1','账号1','13800138001','就诊前1天','温馨提醒：您明天有就诊预约，就诊时间：2025-03-29 08:00:00，请准时到达。','2025-03-28 08:00:00',NULL,'待发送','未知',0,NULL,'','未处理',NULL,NULL,''),
(3,'2025-03-27 07:44:24','1111111111','1111111111','医生账号1','账号1','13800138001','就诊前2小时','温馨提醒：您今天有就诊预约，就诊时间：2025-03-29 08:00:00，请提前到达。','2025-03-29 06:00:00',NULL,'待发送','未知',0,NULL,'','未处理',NULL,NULL,'');
UNLOCK TABLES;
