-- 更新菜单配置，添加通知发送记录管理
-- 请在执行前备份数据库

-- 获取当前菜单配置
-- 注意：这里需要手动在后台管理系统中添加菜单，或者通过以下方式更新

-- 方式1：直接更新menu表（需要根据实际情况调整）
-- 先查看当前菜单配置
-- SELECT * FROM menu WHERE id = 1;

-- 方式2：添加新的菜单项到系统管理下
-- 由于菜单是JSON格式存储，建议通过后台管理系统界面进行添加

-- 以下是添加通知发送记录管理菜单的SQL示例（仅供参考）
-- 实际使用时请根据当前菜单JSON结构进行调整

-- 插入按钮权限到syslog表（可选）
INSERT INTO `syslog` (`id`, `addtime`, `username`, `operation`, `method`, `params`, `time`, `ip`) 
VALUES 
(NULL, NOW(), 'admin', '添加通知发送记录管理菜单', 'com.cl.controller.MenuController', '{"menu":"通知发送记录管理"}', 0, '127.0.0.1');

-- 注意：菜单配置建议通过后台管理系统的"菜单管理"功能进行添加
-- 菜单路径：系统管理 -> 菜单管理
-- 添加以下菜单项：
-- 
-- 父菜单：就诊通知管理（或系统管理）
-- 子菜单：
--   - 菜单名称：通知发送记录
--   - 表名：tongzhisongjilu
--   - 按钮：查看、删除、重试、处理
--   - 图标：cuIcon-notice
--   - 前端路径：/tongzhisongjilu/list
