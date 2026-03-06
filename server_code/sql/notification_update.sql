-- 数据库更新脚本

-- 1. 修改 jiuzhentongzhi 表，添加发送状态和重试次数字段
ALTER TABLE jiuzhentongzhi 
ADD COLUMN songfazhuangtai VARCHAR(50) DEFAULT '待发送' COMMENT '发送状态',
ADD COLUMN chongshicishu INT DEFAULT 0 COMMENT '重试次数';

-- 2. 创建 tongzhijilu 表（通知发送记录表）
CREATE TABLE IF NOT EXISTS tongzhijilu (
  id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  addtime timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  tongzhibianhao varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '通知编号',
  zhanghao varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '账号',
  shouji varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '手机',
  songfangshi varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '发送方式',
  songfazhuangtai varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '发送状态',
  chongshicishu int(11) DEFAULT NULL COMMENT '重试次数',
  zuichusongfashijian datetime DEFAULT NULL COMMENT '最初发送时间',
  zuijinsongfashijian datetime DEFAULT NULL COMMENT '最近发送时间',
  songfabeizhu varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '发送备注',
  PRIMARY KEY (id)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知发送记录';
