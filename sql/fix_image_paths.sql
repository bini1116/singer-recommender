-- 修复图片路径问题 - 使用默认图片
USE singer_db;

-- 方案1：所有歌手使用默认图片
UPDATE `singer` SET 
    `avatar` = '/avatar/default.svg',
    `photo` = '/avatar/default.svg';

-- 查看结果
SELECT id, name, avatar, photo FROM `singer` LIMIT 5;

COMMIT;

