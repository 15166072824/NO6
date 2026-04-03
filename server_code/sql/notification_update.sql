-- 添加通知记录表
DROP TABLE IF EXISTS `tongzhijilu`;
CREATE TABLE `tongzhijilu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `jilubianhao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '记录编号',
  `tongzhiid` bigint(20) DEFAULT NULL COMMENT '通知ID',
  `tongzhibianhao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '通知编号',
  `zhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '账号',
  `shouji` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '手机',
  `tongzhileixing` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '通知类型',
  `songshizhuangtai` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '发送状态',
  `songshicishu` int(11) DEFAULT NULL COMMENT '发送次数',
  `songshishijian` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '发送时间',
  `cuowuxinxi` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '错误信息',
  `chulizhuangtai` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '处理状态',
  PRIMARY KEY (`id`),
  UNIQUE KEY `jilubianhao` (`jilubianhao`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知记录';

-- 更新就诊通知表，添加新字段
ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN `tongzhileixing` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '通知类型' AFTER `tongzhibeizhu`,
ADD COLUMN `songshizhuangtai` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '发送状态' AFTER `tongzhileixing`,
ADD COLUMN `chongshicishu` int(11) DEFAULT NULL COMMENT '重试次数' AFTER `songshizhuangtai`,
ADD COLUMN `yuyueid` bigint(20) DEFAULT NULL COMMENT '预约ID' AFTER `chongshicishu`,
ADD COLUMN `yuyuebianhao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '预约编号' AFTER `yuyueid`;
