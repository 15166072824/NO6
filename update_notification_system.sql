-- 就诊通知系统数据库更新脚本
-- 执行日期: 2026-03-06

-- 1. 修改jiuzhentongzhi表，增加发送状态和重试次数字段
ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN `fasongzhuangtai` VARCHAR(50) DEFAULT '待发送' COMMENT '发送状态' AFTER `tongzhibeizhu`,
ADD COLUMN `chongshicishu` INT DEFAULT 0 COMMENT '重试次数' AFTER `fasongzhuangtai`;

-- 2. 创建通知发送记录表tongzhijilu
DROP TABLE IF EXISTS `tongzhijilu`;
CREATE TABLE `tongzhijilu` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `tongzhibianhao` VARCHAR(200) DEFAULT NULL COMMENT '通知编号',
  `zhanghao` VARCHAR(200) DEFAULT NULL COMMENT '账号',
  `shouji` VARCHAR(200) DEFAULT NULL COMMENT '手机',
  `tongzhineirong` TEXT COMMENT '通知内容',
  `fasongzhuangtai` VARCHAR(50) DEFAULT '待发送' COMMENT '发送状态',
  `chongshicishu` INT DEFAULT 0 COMMENT '重试次数',
  `fasongshijian` DATETIME DEFAULT NULL COMMENT '发送时间',
  `xiayicishijian` DATETIME DEFAULT NULL COMMENT '下次重试时间',
  `cuowuxinxi` TEXT COMMENT '错误信息',
  PRIMARY KEY (`id`),
  UNIQUE INDEX `tongzhibianhao`(`tongzhibianhao`) USING BTREE,
  INDEX `idx_fasongzhuangtai`(`fasongzhuangtai`) USING BTREE,
  INDEX `idx_xiayicishijian`(`xiayicishijian`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '通知发送记录' ROW_FORMAT = Dynamic;

-- 更新现有数据的发送状态
UPDATE `jiuzhentongzhi` SET `fasongzhuangtai` = '发送成功', `chongshicishu` = 0 WHERE `fasongzhuangtai` IS NULL;
