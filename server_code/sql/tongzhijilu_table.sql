-- 通知记录表
-- 用于存储预约相关的所有通知记录，包括发送状态、接收状态、重试次数等信息

DROP TABLE IF EXISTS `tongzhijilu`;

CREATE TABLE `tongzhijilu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `yuyuebianhao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '预约编号',
  `yishengzhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '医生账号',
  `zhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户账号',
  `tongzhileixing` int(11) DEFAULT NULL COMMENT '通知类型（1：预约成功通知 2：就诊前24小时提醒 3：就诊前1小时提醒 4：就诊前15分钟提醒）',
  `tongzhineirong` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '通知内容',
  `fasongzhuangtai` int(11) DEFAULT '0' COMMENT '发送状态（0：待发送 1：发送中 2：发送成功 3：发送失败）',
  `fasongshijian` datetime DEFAULT NULL COMMENT '发送时间',
  `jieshouzhuangtai` int(11) DEFAULT '0' COMMENT '接收状态（0：未接收 1：已接收 2：已读）',
  `jieshoushijian` datetime DEFAULT NULL COMMENT '接收时间',
  `shibaiyuanyin` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '失败原因',
  `chongshicishu` int(11) DEFAULT '0' COMMENT '重试次数',
  `jihuafasongshijian` datetime DEFAULT NULL COMMENT '计划发送时间',
  PRIMARY KEY (`id`),
  KEY `yuyuebianhao` (`yuyuebianhao`),
  KEY `zhanghao` (`zhanghao`),
  KEY `fasongzhuangtai` (`fasongzhuangtai`),
  KEY `jieshouzhuangtai` (`jieshouzhuangtai`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知记录';

-- 添加菜单权限（管理员后台管理通知记录）
-- 注意：以下INSERT语句需要根据实际的menu表结构进行调整

-- 如果menu表存在，添加通知记录管理菜单
-- INSERT INTO `menu` (`id`, `addtime`, `menujson`, `menujump`, `menuname`, `parentid`) 
-- VALUES (NULL, NOW(), '[{"buttons":["新增","删除","修改","查看"],"menu":"通知记录管理","menuJump":"列表","tableName":"tongzhijilu"}]', '列表', '通知记录管理', 0);
