-- 通知发送记录表
DROP TABLE IF EXISTS `tongzhisongjilu`;
CREATE TABLE `tongzhisongjilu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `tongzhibianhao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '通知编号',
  `yishengzhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '医生账号',
  `zhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '账号',
  `shouji` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '手机',
  `songzhizhuangtai` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '发送状态',
  `cuowuxinxi` longtext COLLATE utf8mb4_unicode_ci COMMENT '错误信息',
  `chongshicishu` int(11) DEFAULT 0 COMMENT '重试次数',
  `songshishijian` datetime DEFAULT NULL COMMENT '发送时间',
  `xiayicisongshishijian` datetime DEFAULT NULL COMMENT '下次发送时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知发送记录';

-- 更新就诊通知表，添加发送状态字段
ALTER TABLE `jiuzhentongzhi` ADD COLUMN `songzhizhuangtai` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '发送状态' AFTER `tongzhibeizhu`;
