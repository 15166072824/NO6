-- 通知记录表 - 用于记录通知发送状态和重试机制
-- 就诊通知功能优化添加

-- 通知记录表
CREATE TABLE `tongzhijilu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `yuyuebianhao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '预约编号',
  `tongzhibianhao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '通知编号',
  `yishengzhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '医生账号',
  `zhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户账号',
  `shouji` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户手机',
  `tongzhileixing` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '通知类型(预约成功/就诊提醒/就诊前1小时)',
  `tongzhineirong` text COLLATE utf8mb4_unicode_ci COMMENT '通知内容',
  `fasongshijian` datetime DEFAULT NULL COMMENT '发送时间',
  `jieshouzhuangtai` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT '待发送' COMMENT '接收状态(待发送/发送成功/发送失败)',
  `shibaiyuanyin` text COLLATE utf8mb4_unicode_ci COMMENT '失败原因',
  `chongshicishu` int(11) DEFAULT '0' COMMENT '重试次数',
  `zuizhongzhuangtai` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT '处理中' COMMENT '最终状态(处理中/成功/失败)',
  `chulibeizhu` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '处理备注',
  PRIMARY KEY (`id`),
  KEY `yuyuebianhao` (`yuyuebianhao`),
  KEY `zhanghao` (`zhanghao`),
  KEY `jieshouzhuangtai` (`jieshouzhuangtai`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知记录表';

-- 在就诊通知表中添加接收状态字段
ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN `jieshouzhuangtai` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT '未读' COMMENT '接收状态(未读/已读)' AFTER `tongzhibeizhu`,
ADD COLUMN `yonghuid` bigint(20) DEFAULT NULL COMMENT '关联用户ID' AFTER `jieshouzhuangtai`,
ADD COLUMN `yuyueid` bigint(20) DEFAULT NULL COMMENT '关联预约ID' AFTER `yonghuid`;

-- 在医生预约表中添加通知状态字段
ALTER TABLE `yishengyuyue` 
ADD COLUMN `tongzhizhuangtai` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT '未通知' COMMENT '通知状态(未通知/已通知)' AFTER `shhf`;
