-- 修复：添加音乐相关字段
USE singer_db;

-- 检查并添加字段
SET @dbname = 'singer_db';
SET @tablename = 'singer';

-- 添加 photo 字段
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = @dbname 
AND TABLE_NAME = @tablename 
AND COLUMN_NAME = 'photo';

SET @query = IF(@col_exists = 0, 
    'ALTER TABLE singer ADD COLUMN photo VARCHAR(500) DEFAULT NULL AFTER avatar', 
    'SELECT "photo字段已存在" AS message');
PREPARE stmt FROM @query;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加 netease_url 字段
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = @dbname 
AND TABLE_NAME = @tablename 
AND COLUMN_NAME = 'netease_url';

SET @query = IF(@col_exists = 0, 
    'ALTER TABLE singer ADD COLUMN netease_url VARCHAR(500) DEFAULT NULL', 
    'SELECT "netease_url字段已存在" AS message');
PREPARE stmt FROM @query;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加 netease_id 字段
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = @dbname 
AND TABLE_NAME = @tablename 
AND COLUMN_NAME = 'netease_id';

SET @query = IF(@col_exists = 0, 
    'ALTER TABLE singer ADD COLUMN netease_id VARCHAR(50) DEFAULT NULL', 
    'SELECT "netease_id字段已存在" AS message');
PREPARE stmt FROM @query;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加 albums 字段
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = @dbname 
AND TABLE_NAME = @tablename 
AND COLUMN_NAME = 'albums';

SET @query = IF(@col_exists = 0, 
    'ALTER TABLE singer ADD COLUMN albums TEXT DEFAULT NULL', 
    'SELECT "albums字段已存在" AS message');
PREPARE stmt FROM @query;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加 songs 字段
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = @dbname 
AND TABLE_NAME = @tablename 
AND COLUMN_NAME = 'songs';

SET @query = IF(@col_exists = 0, 
    'ALTER TABLE singer ADD COLUMN songs TEXT DEFAULT NULL', 
    'SELECT "songs字段已存在" AS message');
PREPARE stmt FROM @query;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 显示结果
SELECT '✅ 字段添加完成，现在检查结果...' AS status;
SHOW COLUMNS FROM singer WHERE Field IN ('photo', 'netease_url', 'netease_id', 'albums', 'songs');

-- 更新数据
UPDATE singer SET 
    photo = '/uploads/singers/周杰伦.svg',
    netease_url = 'https://music.163.com/#/artist?id=6452',
    netease_id = '6452'
WHERE name = '周杰伦';

UPDATE singer SET 
    photo = '/uploads/singers/李荣浩.svg',
    netease_url = 'https://music.163.com/#/artist?id=5771',
    netease_id = '5771'
WHERE name = '李荣浩';

UPDATE singer SET 
    photo = '/uploads/singers/张学友.svg',
    netease_url = 'https://music.163.com/#/artist?id=2116',
    netease_id = '2116'
WHERE name = '张学友';

SELECT '✅ 数据更新完成！' AS status;
SELECT id, name, photo, netease_url FROM singer LIMIT 3;

