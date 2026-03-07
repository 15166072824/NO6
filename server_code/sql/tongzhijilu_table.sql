-- =============================================
-- 文件名: tongzhijilu_table.sql
-- 功能: 通知记录表创建脚本
-- 用途: 用于存储医生预约提醒通知的发送记录
-- 作者: 系统自动生成
-- 日期: 2025-03-27
-- =============================================

-- 删除已存在的通知记录表
DROP TABLE IF EXISTS `tongzhijilu`;

-- 创建通知记录表
CREATE TABLE `tongzhijilu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增主键',
  `addtime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间，记录添加时间',
  `jilubianhao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '记录编号，唯一标识通知记录',
  `yishengzhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '医生账号，关联的医生账号',
  `dianhua` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '电话，医生联系电话',
  `jiuzhenshijian` datetime DEFAULT NULL COMMENT '就诊时间，预约的就诊时间',
  `zhanghao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '账号，用户账号',
  `shouji` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '手机，用户手机号码',
  `tongzhineirong` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '通知内容，发送给用户的消息',
  `songzhuangtai` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '发送状态，包括：待发送、发送中、已发送、发送失败、待重试',
  `songcishu` int(11) DEFAULT 0 COMMENT '发送次数，已尝试发送的次数',
  `zuohoushijian` datetime DEFAULT NULL COMMENT '最后发送时间，最后一次尝试发送的时间',
  `cuowuxinxi` text COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '错误信息，发送失败时记录的错误详情',
  PRIMARY KEY (`id`),
  UNIQUE KEY `jilubianhao` (`jilubianhao`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知记录，用于管理医生预约通知的发送状态跟踪';

-- =============================================
-- 发送状态说明：
-- 待发送 - 等待定时任务处理
-- 发送中 - 正在发送通知
-- 已发送 - 通知发送成功
-- 发送失败 - 通知发送失败
-- 待重试 - 等待下次重试
-- =============================================
