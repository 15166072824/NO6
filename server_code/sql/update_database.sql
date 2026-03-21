-- 数据库更新脚本
-- 用于添加通知系统的新表和字段

USE cl515882190;

-- 1. 为 jiuzhentongzhi 表添加新字段
ALTER TABLE jiuzhentongzhi 
ADD COLUMN tongzhileixing VARCHAR(200) COMMENT '通知类型' AFTER tongzhibeizhu,
ADD COLUMN yuyue_id BIGINT(20) COMMENT '关联预约ID' AFTER tongzhileixing;

-- 2. 创建通知发送记录表
DROP TABLE IF EXISTS tongzhi_record;
CREATE TABLE tongzhi_record (
  id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  addtime TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  tongzhi_id BIGINT(20) COMMENT '通知ID',
  tongzhibianhao VARCHAR(200) COMMENT '通知编号',
  zhanghao VARCHAR(200) COMMENT '账号',
  shouji VARCHAR(200) COMMENT '手机',
  tongzhileixing VARCHAR(200) COMMENT '通知类型',
  songzhuangtai VARCHAR(50) COMMENT '发送状态',
  shibaiyuanyin TEXT COMMENT '失败原因',
  chongshicishu INT(11) DEFAULT 0 COMMENT '重试次数',
  zuihoufasongshijian DATETIME COMMENT '最后发送时间',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知发送记录';
