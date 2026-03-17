-- 就诊通知表结构修改脚本
-- 添加发送状态、重试次数、失败原因、用户接收状态等字段

ALTER TABLE `jiuzhentongzhi`
ADD COLUMN `fasongzhuangtai` int(11) DEFAULT '0' COMMENT '发送状态（0:待发送, 1:发送成功, 2:发送失败）',
ADD COLUMN `chongshicishu` int(11) DEFAULT '0' COMMENT '重试次数',
ADD COLUMN `shibaiyuanyin` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '失败原因',
ADD COLUMN `jieshouzhuangtai` int(11) DEFAULT '0' COMMENT '用户接收状态（0:未确认, 1:已接收, 2:接收失败）',
ADD COLUMN `jieshoushijian` datetime DEFAULT NULL COMMENT '用户接收时间',
ADD COLUMN `tongzhileixing` int(11) DEFAULT '1' COMMENT '通知类型（1:预约确认, 2:就诊提醒, 3:就诊前1天提醒, 4:就诊前1小时提醒）',
ADD COLUMN `yuyueid` bigint(20) DEFAULT NULL COMMENT '关联预约ID';

-- 创建通知记录索引，提高查询效率
CREATE INDEX `idx_fasongzhuangtai` ON `jiuzhentongzhi` (`fasongzhuangtai`);
CREATE INDEX `idx_zhanghao` ON `jiuzhentongzhi` (`zhanghao`);
CREATE INDEX `idx_yuyueid` ON `jiuzhentongzhi` (`yuyueid`);
CREATE INDEX `idx_tongzhileixing` ON `jiuzhentongzhi` (`tongzhileixing`);
