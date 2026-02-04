-- 为现有数据库添加缺失的字段
-- 如果数据库已经存在，运行此脚本来添加新字段
-- 使用方法：mysql -u root -p singer_db < sql/add_missing_fields.sql

USE singer_db;

-- 检查并添加 photo 字段
ALTER TABLE `singer` 
ADD COLUMN IF NOT EXISTS `photo` VARCHAR(255) DEFAULT NULL COMMENT '歌手图片' AFTER `avatar`;

-- 检查并添加网易云相关字段
ALTER TABLE `singer` 
ADD COLUMN IF NOT EXISTS `netease_url` VARCHAR(255) DEFAULT NULL COMMENT '网易云音乐链接' AFTER `avg_rating`;

ALTER TABLE `singer` 
ADD COLUMN IF NOT EXISTS `netease_id` VARCHAR(50) DEFAULT NULL COMMENT '网易云歌手ID' AFTER `netease_url`;

-- 检查并添加专辑和歌曲字段
ALTER TABLE `singer` 
ADD COLUMN IF NOT EXISTS `albums` TEXT DEFAULT NULL COMMENT '专辑信息（JSON）' AFTER `netease_id`;

ALTER TABLE `singer` 
ADD COLUMN IF NOT EXISTS `songs` TEXT DEFAULT NULL COMMENT '热门歌曲（JSON）' AFTER `albums`;

-- 为现有歌手设置默认图片（从 avatar 复制到 photo）
UPDATE `singer` SET `photo` = `avatar` WHERE `photo` IS NULL OR `photo` = '';

COMMIT;

SELECT '✅ 数据库字段更新完成！' AS message;


