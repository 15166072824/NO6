-- 就诊通知表结构更新脚本
-- 添加通知状态、接收状态、重试次数等字段

-- 添加新字段到jiuzhentongzhi表
ALTER TABLE `jiuzhentongzhi`
ADD COLUMN IF NOT EXISTS `tongzhileixing` int(11) NULL DEFAULT 1 COMMENT '通知类型（1-预约成功通知，2-就诊前一天提醒，3-就诊当天提醒）',
ADD COLUMN IF NOT EXISTS `fasongzhuangtai` int(11) NULL DEFAULT 0 COMMENT '发送状态（0-待发送，1-发送成功，2-发送失败）',
ADD COLUMN IF NOT EXISTS `jieshouzhuangtai` int(11) NULL DEFAULT 0 COMMENT '接收状态（0-未接收，1-已接收，2-已读）',
ADD COLUMN IF NOT EXISTS `chongshicishu` int(11) NULL DEFAULT 0 COMMENT '重试次数',
ADD COLUMN IF NOT EXISTS `shibaiyuanyin` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '失败原因',
ADD COLUMN IF NOT EXISTS `yuyueid` bigint(20) NULL DEFAULT NULL COMMENT '预约ID';

-- 创建索引以提高查询效率
CREATE INDEX IF NOT EXISTS `idx_fasongzhuangtai` ON `jiuzhentongzhi` (`fasongzhuangtai`);
CREATE INDEX IF NOT EXISTS `idx_tongzhishijian` ON `jiuzhentongzhi` (`tongzhishijian`);
CREATE INDEX IF NOT EXISTS `idx_yuyueid` ON `jiuzhentongzhi` (`yuyueid`);

-- 更新现有数据（如果有的话）
-- 将现有数据标记为预约成功通知
UPDATE `jiuzhentongzhi` SET 
    `tongzhileixing` = 1,
    `fasongzhuangtai` = 1,
    `jieshouzhuangtai` = 1,
    `chongshicishu` = 0
WHERE `tongzhileixing` IS NULL;

-- 查看更新后的表结构
DESCRIBE `jiuzhentongzhi`;
