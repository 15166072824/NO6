-- 就诊通知功能更新脚本
-- 执行日期: 2025-04-05

-- 1. 为jiuzhentongzhi表添加新字段
ALTER TABLE `jiuzhentongzhi` 
ADD COLUMN `songzhuangtai` VARCHAR(50) NULL DEFAULT '待发送' COMMENT '发送状态' AFTER `tongzhibeizhu`,
ADD COLUMN `chongshicishu` INT(11) NULL DEFAULT 0 COMMENT '重试次数' AFTER `songzhuangtai`,
ADD COLUMN `yuyuebianhao` VARCHAR(200) NULL COMMENT '预约编号' AFTER `chongshicishu`;

-- 2. 创建tongzhijilu表（通知发送记录表）
DROP TABLE IF EXISTS `tongzhijilu`;
CREATE TABLE `tongzhijilu`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `jilubianhao` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '记录编号',
  `tongzhibianhao` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '通知编号',
  `zhanghao` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '账号',
  `shouji` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '手机',
  `songfangshi` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '发送方式',
  `songzhuangtai` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '发送状态',
  `chongshicishu` int(11) NULL DEFAULT 0 COMMENT '重试次数',
  `songshijian` datetime(0) NULL DEFAULT NULL COMMENT '发送时间',
  `cuowuxinxi` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '错误信息',
  `chulizhuangtai` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '待处理' COMMENT '处理状态',
  `chuliren` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '处理人',
  `chulishijian` datetime(0) NULL DEFAULT NULL COMMENT '处理时间',
  `chulibeizhu` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '处理备注',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `jilubianhao`(`jilubianhao`) USING BTREE,
  INDEX `idx_tongzhibianhao`(`tongzhibianhao`) USING BTREE,
  INDEX `idx_songzhuangtai`(`songzhuangtai`) USING BTREE,
  INDEX `idx_chulizhuangtai`(`chulizhuangtai`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '通知发送记录' ROW_FORMAT = Dynamic;
