-- 更新菜单，添加通知记录管理菜单
-- 执行此SQL前请备份数据库

-- 方法1：使用JSON替换方式添加通知记录管理菜单（在反馈建议管理之后）
UPDATE `menu` 
SET `menujson` = REPLACE(
    `menujson`,
    '{"child":[{"allButtons":["新增","查看","修改","删除","回复"],"appFrontIcon":"cuIcon-keyboard","buttons":["查看","修改","删除","回复"],"classname":"messages","menu":"反馈建议","menuJump":"列表","tableName":"messages"}],"fontClass":"icon-common33","menu":"反馈建议管理","unicode":"&#xee6a;"},{"child":',
    '{"child":[{"allButtons":["新增","查看","修改","删除","回复"],"appFrontIcon":"cuIcon-keyboard","buttons":["查看","修改","删除","回复"],"classname":"messages","menu":"反馈建议","menuJump":"列表","tableName":"messages"}],"fontClass":"icon-common33","menu":"反馈建议管理","unicode":"&#xee6a;"},{"child":[{"allButtons":["查看","修改","删除","重试"],"appFrontIcon":"cuIcon-notice","buttons":["查看","修改","删除","重试"],"classname":"tongzhijilu","menu":"通知记录","menuJump":"列表","tableName":"tongzhijilu"}],"fontClass":"icon-common32","menu":"通知记录管理","unicode":"&#xee69;"},{"child":'
)
WHERE `id` = 1;

-- 验证是否更新成功
SELECT 
    CASE 
        WHEN `menujson` LIKE '%tongzhijilu%' THEN '更新成功：已添加通知记录管理菜单'
        ELSE '更新失败：未找到通知记录管理菜单，请手动检查'
    END as `result`
FROM `menu` 
WHERE `id` = 1;
