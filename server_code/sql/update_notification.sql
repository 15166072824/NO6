-- 通知记录功能更新SQL
-- 执行此SQL来添加通知记录表和菜单配置

-- 1. 创建通知记录表
DROP TABLE IF EXISTS `tongzhijilu`;
CREATE TABLE `tongzhijilu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `yuyuebianhao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '预约编号',
  `yishengzhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '医生账号',
  `zhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户账号',
  `tongzhileixing` int(11) DEFAULT NULL COMMENT '通知类型（1-预约成功通知 2-就诊提醒通知 3-就诊前1天提醒 4-就诊前1小时提醒）',
  `tongzhineirong` text COLLATE utf8mb4_unicode_ci COMMENT '通知内容',
  `fasongzhuangtai` int(11) DEFAULT '0' COMMENT '发送状态（0-待发送 1-发送中 2-发送成功 3-发送失败）',
  `jieshouzhuangtai` int(11) DEFAULT '0' COMMENT '接收状态（0-未接收 1-已接收 2-已读）',
  `chongshicishu` int(11) DEFAULT '0' COMMENT '重试次数',
  `shibaiyuanyin` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '失败原因',
  `jihuafasongshijian` datetime DEFAULT NULL COMMENT '计划发送时间',
  `shijifasongshijian` datetime DEFAULT NULL COMMENT '实际发送时间',
  `jieshoushijian` datetime DEFAULT NULL COMMENT '接收时间',
  `chulibeizhu` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '处理备注',
  `chulizhuangtai` int(11) DEFAULT '0' COMMENT '处理状态（0-未处理 1-已处理）',
  PRIMARY KEY (`id`),
  KEY `yuyuebianhao` (`yuyuebianhao`),
  KEY `zhanghao` (`zhanghao`),
  KEY `fasongzhuangtai` (`fasongzhuangtai`),
  KEY `jieshouzhuangtai` (`jieshouzhuangtai`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知记录';

-- 2. 更新管理员菜单，添加通知记录管理
-- 注意：这会更新管理员菜单配置，添加通知记录管理模块
-- 请根据实际需要调整菜单配置

-- 先查看当前菜单配置
-- SELECT * FROM menu WHERE id = 1;

-- 通知记录管理菜单配置JSON片段（需要手动添加到现有菜单配置中）
-- 请将此配置添加到管理员backMenu中的合适位置：
/*
{
  "child": [{
    "allButtons": ["新增", "查看", "修改", "删除", "重试", "处理"],
    "appFrontIcon": "cuIcon-notice",
    "buttons": ["查看", "修改", "删除", "重试", "处理"],
    "classname": "tongzhijilu",
    "menu": "通知记录",
    "menuJump": "列表",
    "tableName": "tongzhijilu"
  }],
  "fontClass": "icon-common-notice",
  "menu": "通知记录管理",
  "unicode": "&#xeeba;"
}
*/

-- 3. 插入测试数据（可选）
-- INSERT INTO `tongzhijilu` VALUES 
-- (1, NOW(), 'TEST001', 'doctor001', 'user001', 1, '测试通知内容', 2, 2, 0, NULL, NOW(), NOW(), NOW(), NULL, 0);
