-- 就诊通知功能升级SQL脚本
-- 添加新字段以支持通知状态追踪和重试机制

-- 1. 添加发送状态字段（0：待发送，1：发送中，2：发送成功，3：发送失败）
-- 先判断字段是否存在，不存在则添加
SET @dbname = DATABASE();
SET @tablename = 'jiuzhentongzhi';
SET @columnname = 'fasongzhuangtai';
SET @preparedStatement = (SELECT IF(
    (
        SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = @dbname
        AND TABLE_NAME = @tablename
        AND COLUMN_NAME = @columnname
    ) > 0,
    'SELECT "Column fasongzhuangtai already exists" AS message;',
    'ALTER TABLE `jiuzhentongzhi` ADD COLUMN `fasongzhuangtai` int(11) DEFAULT 0 COMMENT "发送状态（0：待发送，1：发送中，2：发送成功，3：发送失败）";'
));
PREPARE stmt FROM @preparedStatement;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2. 添加接收状态字段（0：未接收，1：已接收，2：已读）
SET @columnname = 'jieshouzhuangtai';
SET @preparedStatement = (SELECT IF(
    (
        SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = @dbname
        AND TABLE_NAME = @tablename
        AND COLUMN_NAME = @columnname
    ) > 0,
    'SELECT "Column jieshouzhuangtai already exists" AS message;',
    'ALTER TABLE `jiuzhentongzhi` ADD COLUMN `jieshouzhuangtai` int(11) DEFAULT 0 COMMENT "接收状态（0：未接收，1：已接收，2：已读）";'
));
PREPARE stmt FROM @preparedStatement;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 3. 添加失败原因字段
SET @columnname = 'shibaiyuanyin';
SET @preparedStatement = (SELECT IF(
    (
        SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = @dbname
        AND TABLE_NAME = @tablename
        AND COLUMN_NAME = @columnname
    ) > 0,
    'SELECT "Column shibaiyuanyin already exists" AS message;',
    'ALTER TABLE `jiuzhentongzhi` ADD COLUMN `shibaiyuanyin` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT "失败原因";'
));
PREPARE stmt FROM @preparedStatement;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 4. 添加重试次数字段
SET @columnname = 'chongshicishu';
SET @preparedStatement = (SELECT IF(
    (
        SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = @dbname
        AND TABLE_NAME = @tablename
        AND COLUMN_NAME = @columnname
    ) > 0,
    'SELECT "Column chongshicishu already exists" AS message;',
    'ALTER TABLE `jiuzhentongzhi` ADD COLUMN `chongshicishu` int(11) DEFAULT 0 COMMENT "重试次数";'
));
PREPARE stmt FROM @preparedStatement;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 5. 添加预约ID字段（关联医生预约）
SET @columnname = 'yuyueid';
SET @preparedStatement = (SELECT IF(
    (
        SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = @dbname
        AND TABLE_NAME = @tablename
        AND COLUMN_NAME = @columnname
    ) > 0,
    'SELECT "Column yuyueid already exists" AS message;',
    'ALTER TABLE `jiuzhentongzhi` ADD COLUMN `yuyueid` bigint(20) DEFAULT NULL COMMENT "预约id（关联医生预约）";'
));
PREPARE stmt FROM @preparedStatement;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 6. 添加通知类型字段（1：预约成功通知，2：就诊前提醒，3：就诊当天提醒）
SET @columnname = 'tongzhileixing';
SET @preparedStatement = (SELECT IF(
    (
        SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = @dbname
        AND TABLE_NAME = @tablename
        AND COLUMN_NAME = @columnname
    ) > 0,
    'SELECT "Column tongzhileixing already exists" AS message;',
    'ALTER TABLE `jiuzhentongzhi` ADD COLUMN `tongzhileixing` int(11) DEFAULT NULL COMMENT "通知类型（1：预约成功通知，2：就诊前提醒，3：就诊当天提醒）";'
));
PREPARE stmt FROM @preparedStatement;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 7. 添加索引优化查询性能
-- 判断索引是否存在，不存在则创建
SET @indexname = 'idx_fasongzhuangtai';
SET @preparedStatement = (SELECT IF(
    (
        SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
        WHERE TABLE_SCHEMA = @dbname
        AND TABLE_NAME = @tablename
        AND INDEX_NAME = @indexname
    ) > 0,
    'SELECT "Index idx_fasongzhuangtai already exists" AS message;',
    'CREATE INDEX `idx_fasongzhuangtai` ON `jiuzhentongzhi` (`fasongzhuangtai`);'
));
PREPARE stmt FROM @preparedStatement;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @indexname = 'idx_yuyueid';
SET @preparedStatement = (SELECT IF(
    (
        SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
        WHERE TABLE_SCHEMA = @dbname
        AND TABLE_NAME = @tablename
        AND INDEX_NAME = @indexname
    ) > 0,
    'SELECT "Index idx_yuyueid already exists" AS message;',
    'CREATE INDEX `idx_yuyueid` ON `jiuzhentongzhi` (`yuyueid`);'
));
PREPARE stmt FROM @preparedStatement;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @indexname = 'idx_tongzhileixing';
SET @preparedStatement = (SELECT IF(
    (
        SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
        WHERE TABLE_SCHEMA = @dbname
        AND TABLE_NAME = @tablename
        AND INDEX_NAME = @indexname
    ) > 0,
    'SELECT "Index idx_tongzhileixing already exists" AS message;',
    'CREATE INDEX `idx_tongzhileixing` ON `jiuzhentongzhi` (`tongzhileixing`);'
));
PREPARE stmt FROM @preparedStatement;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 8. 更新现有数据（将已有记录标记为发送成功）
UPDATE `jiuzhentongzhi` SET 
    `fasongzhuangtai` = 2,
    `jieshouzhuangtai` = 1,
    `chongshicishu` = 0,
    `tongzhileixing` = 1
WHERE `fasongzhuangtai` IS NULL OR `fasongzhuangtai` = 0;

-- 修改表注释
ALTER TABLE `jiuzhentongzhi` COMMENT = '就诊通知（支持状态追踪和重试机制）';
