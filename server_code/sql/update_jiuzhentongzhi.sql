-- 就诊通知表结构更新脚本
-- 添加发送状态、接收状态、重试次数、失败原因、预约编号字段

USE `cl515882190`;

-- 添加新字段到就诊通知表
ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN `fasongzhuangtai` varchar(200) DEFAULT '0' COMMENT '发送状态（0：待发送，1：发送中，2：发送成功，3：发送失败）' AFTER `tongzhibeizhu`,
ADD COLUMN `jieshouzhuangtai` varchar(200) DEFAULT '0' COMMENT '接收状态（0：未接收，1：已接收，2：已读）' AFTER `fasongzhuangtai`,
ADD COLUMN `chongshicishu` int(11) DEFAULT '0' COMMENT '重试次数' AFTER `jieshouzhuangtai`,
ADD COLUMN `shibaiyuanyin` varchar(500) DEFAULT NULL COMMENT '失败原因' AFTER `chongshicishu`,
ADD COLUMN `yuyuebianhao` varchar(200) DEFAULT NULL COMMENT '预约编号（关联医生预约）' AFTER `shibaiyuanyin`;

-- 创建索引优化查询性能
CREATE INDEX `idx_fasongzhuangtai` ON `jiuzhentongzhi` (`fasongzhuangtai`);
CREATE INDEX `idx_jieshouzhuangtai` ON `jiuzhentongzhi` (`jieshouzhuangtai`);
CREATE INDEX `idx_yuyuebianhao` ON `jiuzhentongzhi` (`yuyuebianhao`);
