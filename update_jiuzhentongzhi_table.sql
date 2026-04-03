-- 更新就诊通知表结构，添加通知状态、重试次数等字段
-- 执行前请先备份数据库

ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN `tongzhizhuangtai` INT(11) DEFAULT 0 COMMENT '通知状态：0-待发送，1-已发送，2-发送失败' AFTER `tongzhibeizhu`,
ADD COLUMN `chongshicishu` INT(11) DEFAULT 0 COMMENT '重试次数' AFTER `tongzhizhuangtai`,
ADD COLUMN `fasongjieguo` VARCHAR(200) DEFAULT NULL COMMENT '发送结果' AFTER `chongshicishu`,
ADD COLUMN `zuihoufasongshijian` DATETIME DEFAULT NULL COMMENT '最后发送时间' AFTER `fasongjieguo`;

