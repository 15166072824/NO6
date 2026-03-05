-- 通知记录表
CREATE TABLE `tongzhijilu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `tongzhibianhao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '通知编号',
  `yishengzhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '医生账号',
  `dianhua` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '电话',
  `jiuzhenshijian` datetime DEFAULT NULL COMMENT '就诊时间',
  `zhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '账号',
  `shouji` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '手机',
  `tongzhineirong` text COLLATE utf8mb4_unicode_ci COMMENT '通知内容',
  `tongzhileixing` int(11) DEFAULT NULL COMMENT '通知类型：1-预约成功通知，2-就诊前一天提醒，3-就诊当天提醒',
  `tongzhizhuangtai` int(11) DEFAULT '0' COMMENT '通知状态：0-待发送，1-发送成功，2-发送失败',
  `jieshouzhuangtai` int(11) DEFAULT '0' COMMENT '用户接收状态：0-未接收，1-已接收，2-已读',
  `chongshicishu` int(11) DEFAULT '0' COMMENT '重试次数',
  `zuihousongshishijian` datetime DEFAULT NULL COMMENT '最后发送时间',
  `shibaiyuanyin` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '失败原因',
  `yuyuebianhao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '预约编号',
  `yonghuid` bigint(20) DEFAULT NULL COMMENT '用户ID',
  PRIMARY KEY (`id`),
  KEY `tongzhibianhao` (`tongzhibianhao`),
  KEY `yuyuebianhao` (`yuyuebianhao`),
  KEY `tongzhizhuangtai` (`tongzhizhuangtai`),
  KEY `zhanghao` (`zhanghao`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知记录';

-- 就诊通知表添加新字段（如果还没有的话）
-- 注意：这些字段在JiuzhentongzhiEntity中已经定义，但需要确保数据库表中有这些字段

-- 检查并添加通知状态字段
ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN IF NOT EXISTS `tongzhizhuangtai` int(11) DEFAULT '0' COMMENT '通知状态：0-待发送，1-发送成功，2-发送失败';

-- 检查并添加重试次数字段
ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN IF NOT EXISTS `chongshicishu` int(11) DEFAULT '0' COMMENT '重试次数';

-- 检查并添加最后发送时间字段
ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN IF NOT EXISTS `zuihousongshishijian` datetime DEFAULT NULL COMMENT '最后发送时间';

-- 检查并添加失败原因字段
ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN IF NOT EXISTS `shibaiyuanyin` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '失败原因';
