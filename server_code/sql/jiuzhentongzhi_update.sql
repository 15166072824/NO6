/*
 * 就诊通知表添加状态字段
 * 用于支持发送状态和接收状态的记录
 */

-- 添加发送状态字段
ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN `fasongzhuangtai` int(11) DEFAULT '0' COMMENT '发送状态（0-待发送 1-发送成功 2-发送失败）' AFTER `tongzhibeizhu`;

-- 添加接收状态字段
ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN `jieshouzhuangtai` int(11) DEFAULT '0' COMMENT '用户接收状态（0-未接收 1-已接收 2-已读）' AFTER `fasongzhuangtai`;

-- 添加索引优化查询
ALTER TABLE `jiuzhentongzhi` 
ADD INDEX `idx_fasongzhuangtai` (`fasongzhuangtai`),
ADD INDEX `idx_jieshouzhuangtai` (`jieshouzhuangtai`);
