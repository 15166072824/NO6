-- 就诊通知表字段更新
-- 用于支持通知状态、接收状态、重试机制等功能

-- 添加用户接收状态字段（如果不存在）
ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN IF NOT EXISTS `jieshouzhuangtai` int(11) DEFAULT '0' COMMENT '用户接收状态：0-未接收，1-已接收，2-已读';

-- 添加通知类型字段（如果不存在）
ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN IF NOT EXISTS `tongzhileixing` int(11) DEFAULT NULL COMMENT '通知类型：1-预约成功通知，2-就诊前一天提醒，3-就诊当天提醒';

-- 添加预约编号字段（如果不存在）
ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN IF NOT EXISTS `yuyuebianhao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '预约编号';

-- 确保以下字段已存在（如果之前没有的话）
-- 通知状态字段
ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN IF NOT EXISTS `tongzhizhuangtai` int(11) DEFAULT '0' COMMENT '通知状态：0-待发送，1-发送成功，2-发送失败';

-- 重试次数字段
ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN IF NOT EXISTS `chongshicishu` int(11) DEFAULT '0' COMMENT '重试次数';

-- 最后发送时间字段
ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN IF NOT EXISTS `zuihousongshishijian` datetime DEFAULT NULL COMMENT '最后发送时间';

-- 失败原因字段
ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN IF NOT EXISTS `shibaiyuanyin` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '失败原因';

-- 添加索引优化查询
ALTER TABLE `jiuzhentongzhi` 
ADD INDEX IF NOT EXISTS `idx_tongzhizhuangtai` (`tongzhizhuangtai`),
ADD INDEX IF NOT EXISTS `idx_jieshouzhuangtai` (`jieshouzhuangtai`),
ADD INDEX IF NOT EXISTS `idx_tongzhileixing` (`tongzhileixing`),
ADD INDEX IF NOT EXISTS `idx_yuyuebianhao` (`yuyuebianhao`);
