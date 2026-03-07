-- 更新菜单配置，添加通知记录管理
-- 先查询现有菜单配置
-- 需要在后台管理界面手动添加以下菜单配置：

/*
在管理员后台的菜单管理中，添加以下配置：

{
  "backMenu": [
    ... 其他菜单 ...,
    {
      "child": [
        {
          "allButtons": ["查看", "删除", "重试"],
          "appFrontIcon": "cuIcon-notice",
          "buttons": ["查看", "删除", "重试"],
          "classname": "tongzhijilu",
          "menu": "通知记录",
          "menuJump": "列表",
          "tableName": "tongzhijilu"
        }
      ],
      "fontClass": "icon-notice",
      "menu": "通知管理",
      "unicode": "&#xe6a8;"
    }
  ]
}

或者在数据库中直接执行以下更新（请根据实际情况修改）：
*/

-- 获取当前菜单配置
SELECT menujson FROM menu WHERE id = 1;

-- 注意：以下SQL仅供参考，实际使用时需要根据现有菜单结构进行调整
-- 建议通过后台管理界面手动添加菜单
