
-- 更新就诊通知表，添加新字段

ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN `tongzhizhuangtai` INT(11) DEFAULT 0 COMMENT '通知状态：0-待发送，1-已发送，2-发送失败' AFTER `tongzhibeizhu`,
ADD COLUMN `fasongzhuangtai` INT(11) DEFAULT 0 COMMENT '发送状态：0-未接收，1-已接收' AFTER `tongzhizhuangtai`,
ADD COLUMN `chongshicishu` INT(11) DEFAULT 0 COMMENT '重试次数' AFTER `fasongzhuangtai`,
ADD COLUMN `zuihoufasongshijian` DATETIME DEFAULT NULL COMMENT '最后发送时间' AFTER `chongshicishu`,
ADD COLUMN `yuyueid` BIGINT(20) DEFAULT NULL COMMENT '关联预约ID' AFTER `zuihoufasongshijian`,
ADD COLUMN `tongzhileixing` INT(11) DEFAULT NULL COMMENT '通知类型：1-预约成功通知，2-就诊前1天提醒，3-就诊前2小时提醒' AFTER `yuyueid`,
ADD COLUMN `shibaiyuanyin` VARCHAR(500) DEFAULT NULL COMMENT '失败原因' AFTER `tongzhileixing`;
