-- 通知记录表
-- 用于记录所有预约相关的通知发送状态和重试信息

DROP TABLE IF EXISTS `tongzhijilu`;

CREATE TABLE `tongzhijilu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `yuyuebianhao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '预约编号',
  `tongzhileixing` int(11) DEFAULT NULL COMMENT '通知类型（1-预约成功通知 2-就诊前24小时提醒 3-就诊前1小时提醒 4-就诊当天提醒）',
  `tongzhileixingmingcheng` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '通知类型名称',
  `zhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户账号',
  `shouji` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户手机',
  `yishengzhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '医生账号',
  `jiuzhenshijian` datetime DEFAULT NULL COMMENT '就诊时间',
  `tongzhineirong` text COLLATE utf8mb4_unicode_ci COMMENT '通知内容',
  `fasongzhuangtai` int(11) DEFAULT '0' COMMENT '发送状态（0-待发送 1-发送成功 2-发送失败）',
  `fasongshijian` datetime DEFAULT NULL COMMENT '发送时间',
  `shibaiyuanyin` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '失败原因',
  `chongshicishu` int(11) DEFAULT '0' COMMENT '重试次数',
  `zuidachongshicishu` int(11) DEFAULT '3' COMMENT '最大重试次数',
  `chulizhuangtai` int(11) DEFAULT '0' COMMENT '处理状态（0-未处理 1-已处理）',
  `chulibeizhu` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '处理备注',
  `chulishijian` datetime DEFAULT NULL COMMENT '处理时间',
  PRIMARY KEY (`id`),
  KEY `idx_yuyuebianhao` (`yuyuebianhao`),
  KEY `idx_fasongzhuangtai` (`fasongzhuangtai`),
  KEY `idx_zhanghao` (`zhanghao`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知记录';

-- 添加菜单配置（管理员后台）
-- 注意：请在系统管理后台手动添加以下菜单项

/*
菜单配置说明：

1. 在管理后台的菜单管理中新增以下菜单：

父菜单：通知记录管理
- 菜单名称：通知记录管理
- 菜单路径：/tongzhijilu
- 组件路径：views/tongzhijilu/list
- 图标：icon-message
- 排序：100

子菜单1：通知记录列表
- 菜单名称：通知记录列表
- 菜单路径：/tongzhijilu/list
- 组件路径：views/tongzhijilu/list
- 权限标识：tongzhijilu:list
- 父菜单：通知记录管理

子菜单2：失败通知处理
- 菜单名称：失败通知处理
- 菜单路径：/tongzhijilu/failed
- 组件路径：views/tongzhijilu/failed
- 权限标识：tongzhijilu:failed
- 父菜单：通知记录管理

2. 按钮权限配置：
- 查看：tongzhijilu:view
- 修改：tongzhijilu:update
- 删除：tongzhijilu:delete
- 处理：tongzhijilu:chuli
- 重试：tongzhijilu:retry
*/
