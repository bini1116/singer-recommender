-- 添加歌手音乐相关字段
USE singer_db;

-- 给歌手表添加网易云链接和专辑/歌曲信息
ALTER TABLE singer 
ADD COLUMN netease_url VARCHAR(500) DEFAULT NULL COMMENT '网易云音乐链接',
ADD COLUMN albums TEXT DEFAULT NULL COMMENT '专辑信息(JSON格式)',
ADD COLUMN songs TEXT DEFAULT NULL COMMENT '热门歌曲(JSON格式)',
ADD COLUMN netease_id VARCHAR(50) DEFAULT NULL COMMENT '网易云歌手ID';

-- 更新一些测试数据
UPDATE singer SET 
    netease_url = 'https://music.163.com/#/artist?id=6452',
    netease_id = '6452',
    albums = '[{"name":"周杰伦的床边故事","year":2016},{"name":"哎呦，不错哦","year":2014},{"name":"十二新作","year":2012}]',
    songs = '[{"name":"告白气球","album":"周杰伦的床边故事"},{"name":"等你下课","album":"周杰伦的床边故事"},{"name":"稻香","album":"魔杰座"}]'
WHERE name = '周杰伦';

UPDATE singer SET 
    netease_url = 'https://music.163.com/#/artist?id=5771',
    netease_id = '5771',
    albums = '[{"name":"寓言","year":2021},{"name":"凡人歌","year":2018}]',
    songs = '[{"name":"起风了","album":"寓言"},{"name":"凡人歌","album":"凡人歌"}]'
WHERE name = '李荣浩';

UPDATE singer SET 
    netease_url = 'https://music.163.com/#/artist?id=2116',
    netease_id = '2116',
    albums = '[{"name":"爱的代价","year":1988},{"name":"未来的未来","year":1990}]',
    songs = '[{"name":"爱的代价","album":"爱的代价"},{"name":"你的样子","album":"想念"}]'
WHERE name = '张学友';

COMMIT;

