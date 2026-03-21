-- 添加通知记录管理菜单到管理员后台
-- 这个脚本会在系统管理菜单之前添加通知记录管理菜单

-- 首先检查当前菜单数据
SELECT '当前菜单数据检查' as `info`;
SELECT LENGTH(menujson) as `menu_length` FROM menu WHERE id = 1;

-- 更新管理员菜单，在反馈建议管理之后添加通知记录管理
UPDATE menu 
SET menujson = REPLACE(
    menujson,
    '{"child":[{"allButtons":["新增","查看","修改","删除","回复"],"appFrontIcon":"cuIcon-keyboard","buttons":["查看","修改","删除","回复"],"classname":"messages","menu":"反馈建议","menuJump":"列表","tableName":"messages"}],"fontClass":"icon-common33","menu":"反馈建议管理","unicode":"&#xee6a;"},{"child":[{"allButtons":["新增","查看","修改","删除"],"appFrontIcon":"cuIcon-copy","buttons":["查看","修改"],"classname":"config"',
    '{"child":[{"allButtons":["新增","查看","修改","删除","回复"],"appFrontIcon":"cuIcon-keyboard","buttons":["查看","修改","删除","回复"],"classname":"messages","menu":"反馈建议","menuJump":"列表","tableName":"messages"}],"fontClass":"icon-common33","menu":"反馈建议管理","unicode":"&#xee6a;"},{"child":[{"allButtons":["查看","修改","删除","重试"],"appFrontIcon":"cuIcon-notice","buttons":["查看","修改","删除","重试"],"classname":"tongzhijilu","menu":"通知记录","menuJump":"列表","tableName":"tongzhijilu"}],"fontClass":"icon-common32","menu":"通知记录管理","unicode":"&#xee69;"},{"child":[{"allButtons":["新增","查看","修改","删除"],"appFrontIcon":"cuIcon-copy","buttons":["查看","修改"],"classname":"config"'
)
WHERE id = 1;

-- 验证更新结果
SELECT 
    CASE 
        WHEN menujson LIKE '%tongzhijilu%' THEN '成功：通知记录管理菜单已添加'
        ELSE '失败：通知记录管理菜单未添加，请检查JSON格式'
    END as `update_result`
FROM menu 
WHERE id = 1;

-- 显示添加的菜单信息
SELECT '通知记录管理菜单信息' as `info`;
SELECT 
    SUBSTRING_INDEX(SUBSTRING_INDEX(menujson, 'tongzhijilu', 1), '{"child":[', -1) as `context`
FROM menu 
WHERE id = 1 AND menujson LIKE '%tongzhijilu%';
