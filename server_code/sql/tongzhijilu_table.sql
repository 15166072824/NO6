-- 通知记录表
-- 用于记录通知发送状态、接收状态、重试次数等

DROP TABLE IF EXISTS `tongzhijilu`;

CREATE TABLE `tongzhijilu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `yuyuebianhao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '预约编号',
  `yishengzhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '医生账号',
  `zhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户账号',
  `tongzhileixing` int(11) DEFAULT NULL COMMENT '通知类型（1-预约成功通知 2-就诊前24小时提醒 3-就诊前1小时提醒 4-就诊时间变更通知）',
  `tongzhineirong` text COLLATE utf8mb4_unicode_ci COMMENT '通知内容',
  `fasongzhuangtai` int(11) DEFAULT '0' COMMENT '发送状态（0-待发送 1-发送中 2-发送成功 3-发送失败）',
  `jieshouzhuangtai` int(11) DEFAULT '0' COMMENT '接收状态（0-未接收 1-已接收 2-已读）',
  `fasongshijian` datetime DEFAULT NULL COMMENT '发送时间',
  `jieshoushijian` datetime DEFAULT NULL COMMENT '接收时间',
  `retrycount` int(11) DEFAULT '0' COMMENT '重试次数',
  `shibaiyuanyin` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '失败原因',
  `jihuajiuzhenshijian` datetime DEFAULT NULL COMMENT '计划就诊时间',
  `tixingshijian` datetime DEFAULT NULL COMMENT '提醒时间（用于定时提醒类通知）',
  `chulizhuangtai` int(11) DEFAULT '0' COMMENT '处理状态（0-未处理 1-已处理 2-已忽略）',
  `chulibeizhu` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '处理备注',
  `chulishijian` datetime DEFAULT NULL COMMENT '处理时间',
  `chuliren` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '处理人',
  PRIMARY KEY (`id`),
  KEY `idx_yuyuebianhao` (`yuyuebianhao`),
  KEY `idx_zhanghao` (`zhanghao`),
  KEY `idx_fasongzhuangtai` (`fasongzhuangtai`),
  KEY `idx_chulizhuangtai` (`chulizhuangtai`),
  KEY `idx_tixingshijian` (`tixingshijian`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知记录';

-- 添加菜单权限（管理员后台）
-- 注意：需要根据实际菜单表结构调整

-- 插入通知记录管理菜单（如果menu表存在）
-- INSERT INTO `menu` (`menujson`) VALUES 
-- ('{"name":"通知记录管理","url":"tongzhijilu","icon":"el-icon-message","children":[]}');
