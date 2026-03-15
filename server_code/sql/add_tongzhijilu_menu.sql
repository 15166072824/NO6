-- 添加通知记录管理菜单到系统
-- 注意：执行前请备份数据库

-- 方法1: 直接更新菜单JSON（推荐在开发环境使用）
-- 请根据实际情况修改menu表中的JSON数据，添加通知记录管理菜单

-- 在管理员菜单中添加通知记录管理
-- 在backMenu数组中添加以下对象：
/*
{
    "child": [{
        "allButtons": ["新增", "查看", "修改", "删除", "统计", "失败列表", "重试", "批量重试", "处理"],
        "appFrontIcon": "cuIcon-message",
        "buttons": ["查看", "修改", "删除", "统计", "失败列表", "重试", "批量重试", "处理"],
        "classname": "tongzhijilu",
        "menu": "通知记录",
        "menuJump": "列表",
        "tableName": "tongzhijilu"
    }],
    "fontClass": "icon-common39",
    "menu": "通知记录管理",
    "unicode": "&#xeeba;"
}
*/

-- 方法2: 如果系统支持动态菜单配置，执行以下SQL
-- 请根据实际表结构调整

-- 插入通知记录菜单（如果menu表支持单独插入）
-- INSERT INTO `menu` (`addtime`, `menujson`) VALUES 
-- (NOW(), '{"child":[{"allButtons":["新增","查看","修改","删除","统计","失败列表","重试","批量重试","处理"],"appFrontIcon":"cuIcon-message","buttons":["查看","修改","删除","统计","失败列表","重试","批量重试","处理"],"classname":"tongzhijilu","menu":"通知记录","menuJump":"列表","tableName":"tongzhijilu"}],"fontClass":"icon-common39","menu":"通知记录管理","unicode":"&#xeeba;"}');

-- 创建通知记录表的SQL
-- 请在数据库中执行以下SQL创建通知记录表

/*
CREATE TABLE IF NOT EXISTS `tongzhijilu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `yuyuebianhao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '预约编号',
  `yishengzhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '医生账号',
  `zhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户账号',
  `tongzhileixing` int(11) DEFAULT NULL COMMENT '通知类型（1-预约成功通知 2-就诊前24小时提醒 3-就诊前1小时提醒 4-就诊时间变更通知）',
  `tongzhineirong` text COLLATE utf8mb4_unicode_ci COMMENT '通知内容',
  `fasongzhuangtai` int(11) DEFAULT '0' COMMENT '发送状态（0-待发送 1-发送中 2-发送成功 3-发送失败）',
  `jieshouzhuangtai` int(11) DEFAULT '0' COMMENT '接收状态（0-未接收 1-已接收 2-已读）',
  `fasongshijian` datetime DEFAULT NULL COMMENT '发送时间',
  `jieshoushijian` datetime DEFAULT NULL COMMENT '接收时间',
  `retrycount` int(11) DEFAULT '0' COMMENT '重试次数',
  `shibaiyuanyin` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '失败原因',
  `jihuajiuzhenshijian` datetime DEFAULT NULL COMMENT '计划就诊时间',
  `tixingshijian` datetime DEFAULT NULL COMMENT '提醒时间（用于定时提醒类通知）',
  `chulizhuangtai` int(11) DEFAULT '0' COMMENT '处理状态（0-未处理 1-已处理 2-已忽略）',
  `chulibeizhu` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '处理备注',
  `chulishijian` datetime DEFAULT NULL COMMENT '处理时间',
  `chuliren` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '处理人',
  PRIMARY KEY (`id`),
  KEY `idx_yuyuebianhao` (`yuyuebianhao`),
  KEY `idx_zhanghao` (`zhanghao`),
  KEY `idx_fasongzhuangtai` (`fasongzhuangtai`),
  KEY `idx_chulizhuangtai` (`chulizhuangtai`),
  KEY `idx_tixingshijian` (`tixingshijian`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知记录';
*/
