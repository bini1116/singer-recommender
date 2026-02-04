-- 使用在线占位图片服务
USE singer_db;

-- 使用 ui-avatars.com 服务生成头像（根据名字自动生成）
UPDATE `singer` SET 
    `avatar` = CONCAT('https://ui-avatars.com/api/?name=', REPLACE(`name`, ' ', '+'), '&size=200&background=random'),
    `photo` = CONCAT('https://ui-avatars.com/api/?name=', REPLACE(`name`, ' ', '+'), '&size=400&background=random')
WHERE `id` > 0;

-- 查看结果
SELECT id, name, avatar FROM `singer` LIMIT 3;

COMMIT;

