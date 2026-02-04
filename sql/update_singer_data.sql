-- 更新歌手数据（图片、网易云链接、专辑、歌曲）

-- 周杰伦
UPDATE singer SET 
    photo = '/uploads/singers/周杰伦.svg',
    netease_url = 'https://music.163.com/#/artist?id=6452',
    netease_id = '6452',
    albums = '[{"name":"周杰伦的床边故事","year":2016},{"name":"哎呦不错哦","year":2014},{"name":"魔杰座","year":2008}]',
    songs = '[{"name":"告白气球","album":"周杰伦的床边故事"},{"name":"等你下课","album":"周杰伦的床边故事"},{"name":"稻香","album":"魔杰座"}]'
WHERE name = '周杰伦';

-- 李荣浩
UPDATE singer SET 
    photo = '/uploads/singers/李荣浩.svg',
    netease_url = 'https://music.163.com/#/artist?id=5771',
    netease_id = '5771',
    albums = '[{"name":"耳朵","year":2020},{"name":"有理想","year":2016},{"name":"李荣浩","year":2013}]',
    songs = '[{"name":"麻雀","album":"耳朵"},{"name":"年少有为","album":"耳朵"},{"name":"李白","album":"模特"}]'
WHERE name = '李荣浩';

-- 张学友
UPDATE singer SET 
    photo = '/uploads/singers/张学友.svg',
    netease_url = 'https://music.163.com/#/artist?id=2116',
    netease_id = '2116',
    albums = '[{"name":"吻别","year":1993},{"name":"祝福","year":1995},{"name":"忘记你我做不到","year":1996}]',
    songs = '[{"name":"吻别","album":"吻别"},{"name":"一路上有你","album":"祝福"},{"name":"她来听我的演唱会","album":"学友热"}]'
WHERE name = '张学友';

