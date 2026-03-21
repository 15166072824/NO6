-- 更新菜单，添加通知记录管理菜单
-- 注意：执行此SQL前请备份数据库

-- 管理员菜单添加通知记录管理
UPDATE `menu` SET `menujson` = REPLACE(`menujson`, 
'{"child":[{"allButtons":["新增","查看","修改","删除","回复"],"appFrontIcon":"cuIcon-keyboard","buttons":["查看","修改","删除","回复"],"classname":"messages","menu":"反馈建议","menuJump":"列表","tableName":"messages"}],"fontClass":"icon-common33","menu":"反馈建议管理","unicode":"&#xee6a;"},',
'{"child":[{"allButtons":["新增","查看","修改","删除","回复"],"appFrontIcon":"cuIcon-keyboard","buttons":["查看","修改","删除","回复"],"classname":"messages","menu":"反馈建议","menuJump":"列表","tableName":"messages"}],"fontClass":"icon-common33","menu":"反馈建议管理","unicode":"&#xee6a;"},{"child":[{"allButtons":["查看","修改","删除","重试"],"appFrontIcon":"cuIcon-notice","buttons":["查看","修改","删除","重试"],"classname":"tongzhijilu","menu":"通知记录","menuJump":"列表","tableName":"tongzhijilu"}],"fontClass":"icon-common32","menu":"通知记录管理","unicode":"&#xee69;"},'
) WHERE `id` = 1;

-- 如果没有影响到记录，说明JSON格式可能有差异，使用备用方案
-- 备用：直接在反馈建议管理后面添加通知记录管理
