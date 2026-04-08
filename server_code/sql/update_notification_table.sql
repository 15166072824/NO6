-- 更新就诊通知表结构
ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN `tongzhileixing` varchar(200) DEFAULT NULL COMMENT '通知类型' AFTER `tongzhibeizhu`,
ADD COLUMN `songzhuangtai` varchar(50) DEFAULT NULL COMMENT '发送状态' AFTER `tongzhileixing`,
ADD COLUMN `chongcishu` int(11) DEFAULT 0 COMMENT '重试次数' AFTER `songzhuangtai`,
ADD COLUMN `maxchongcishu` int(11) DEFAULT 3 COMMENT '最大重试次数' AFTER `chongcishu`,
ADD COLUMN `cuowuxinxi` varchar(500) DEFAULT NULL COMMENT '错误信息' AFTER `maxchongcishu`,
ADD COLUMN `yuyueid` bigint(20) DEFAULT NULL COMMENT '关联的预约ID' AFTER `cuowuxinxi`;
