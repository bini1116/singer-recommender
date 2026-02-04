USE singer_db;

-- 添加歌手表缺失的字段（如果不存在则添加）
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = 'singer_db' AND TABLE_NAME = 'singer' AND COLUMN_NAME = 'photo');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE singer ADD COLUMN photo VARCHAR(500) DEFAULT NULL AFTER avatar', 'SELECT "photo已存在"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = 'singer_db' AND TABLE_NAME = 'singer' AND COLUMN_NAME = 'netease_url');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE singer ADD COLUMN netease_url VARCHAR(500) DEFAULT NULL', 'SELECT "netease_url已存在"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = 'singer_db' AND TABLE_NAME = 'singer' AND COLUMN_NAME = 'netease_id');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE singer ADD COLUMN netease_id VARCHAR(50) DEFAULT NULL', 'SELECT "netease_id已存在"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = 'singer_db' AND TABLE_NAME = 'singer' AND COLUMN_NAME = 'albums');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE singer ADD COLUMN albums TEXT DEFAULT NULL', 'SELECT "albums已存在"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = 'singer_db' AND TABLE_NAME = 'singer' AND COLUMN_NAME = 'songs');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE singer ADD COLUMN songs TEXT DEFAULT NULL', 'SELECT "songs已存在"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 修复avatar路径（.jpg -> .svg）
UPDATE user SET avatar = '/avatar/admin.svg' WHERE username = 'admin';
UPDATE user SET avatar = '/avatar/default.svg' WHERE username != 'admin' AND (avatar IS NULL OR avatar LIKE '%default%');

-- 更新歌手数据
UPDATE singer SET 
    photo = '/uploads/singers/周杰伦.svg',
    netease_url = 'https://music.163.com/#/artist?id=6452',
    netease_id = '6452',
    albums = '[{"name":"周杰伦的床边故事","year":2016},{"name":"哎呦不错哦","year":2014}]',
    songs = '[{"name":"告白气球","album":"周杰伦的床边故事"},{"name":"等你下课","album":"周杰伦的床边故事"}]'
WHERE name = '周杰伦';

UPDATE singer SET 
    photo = '/uploads/singers/李荣浩.svg',
    netease_url = 'https://music.163.com/#/artist?id=5771',
    netease_id = '5771',
    albums = '[{"name":"耳朵","year":2020},{"name":"有理想","year":2016}]',
    songs = '[{"name":"麻雀","album":"耳朵"},{"name":"年少有为","album":"耳朵"}]'
WHERE name = '李荣浩';

UPDATE singer SET 
    photo = '/uploads/singers/张学友.svg',
    netease_url = 'https://music.163.com/#/artist?id=2116',
    netease_id = '2116',
    albums = '[{"name":"吻别","year":1993},{"name":"祝福","year":1995}]',
    songs = '[{"name":"吻别","album":"吻别"},{"name":"一路上有你","album":"祝福"}]'
WHERE name = '张学友';

