-- 医院管理系统 - 通知系统更新SQL
-- 执行此文件以更新数据库

USE `cl515882190`;

-- 1. 创建通知发送记录表
DROP TABLE IF EXISTS `tongzhijilu`;
CREATE TABLE `tongzhijilu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `tongzhibianhao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '通知编号',
  `zhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '账号',
  `shouji` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '手机',
  `tongzhineirong` longtext COLLATE utf8mb4_unicode_ci COMMENT '通知内容',
  `songzhuangtai` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '发送状态',
  `chongshicishu` int(11) DEFAULT 0 COMMENT '重试次数',
  `zuijinchongshishijian` datetime DEFAULT NULL COMMENT '最近重试时间',
  `cuowuxinxi` longtext COLLATE utf8mb4_unicode_ci COMMENT '错误信息',
  PRIMARY KEY (`id`),
  UNIQUE KEY `tongzhibianhao` (`tongzhibianhao`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知发送记录';

-- 2. 为就诊通知表添加新字段
ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN `tongzhileixing` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '通知类型' AFTER `tongzhibeizhu`,
ADD COLUMN `songzhuangtai` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '发送状态' AFTER `tongzhileixing`,
ADD COLUMN `chongshicishu` int(11) DEFAULT 0 COMMENT '重试次数' AFTER `songzhuangtai`,
ADD COLUMN `cuowuxinxi` longtext COLLATE utf8mb4_unicode_ci COMMENT '错误信息' AFTER `chongshicishu`;

-- 执行完成
