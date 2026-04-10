-- 就诊通知表结构更新脚本
-- 添加通知状态、重试次数、错误信息等新字段

ALTER TABLE jiuzhentongzhi
ADD COLUMN tongzhizhuangtai VARCHAR(2) DEFAULT '0' COMMENT '通知状态(0:待发送 1:发送成功 2:发送失败 3:已接收)',
ADD COLUMN chongshicishu INT DEFAULT 0 COMMENT '重试次数',
ADD COLUMN cuowuxinxi TEXT COMMENT '错误信息',
ADD COLUMN zuihoufasongshijian DATETIME COMMENT '最后发送时间',
ADD COLUMN yuyueid BIGINT COMMENT '关联的预约ID',
ADD COLUMN tongzhileixing VARCHAR(2) COMMENT '通知类型(1:预约成功通知 2:就诊前一天提醒 3:就诊当天提醒 4:就诊后评价提醒)',
ADD COLUMN jieshouquerenshijian DATETIME COMMENT '接收确认时间';

-- 创建索引优化查询性能
CREATE INDEX idx_yuyueid ON jiuzhentongzhi(yuyueid);
CREATE INDEX idx_tongzhizhuangtai ON jiuzhentongzhi(tongzhizhuangtai);
CREATE INDEX idx_tongzhileixing ON jiuzhentongzhi(tongzhileixing);
CREATE INDEX idx_zhanghao ON jiuzhentongzhi(zhanghao);
