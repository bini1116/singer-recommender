
-- 插入歌手数据
INSERT INTO singer (name, genre, country, birth_date, photo, description, netease_url, albums, songs, netease_id)
VALUES
('周杰伦', '流行', '中国台湾', 
        '1979-01-18', '/uploads/singers/周杰伦.svg', 
        '华语流行乐坛天王，擅长融合R&B、Hip-Hop等多种元素', 'https://music.163.com/#/artist?id=6452', '[{"name": "周杰伦精选集", "year": 2020}, {"name": "最新专辑", "year": 2022}]', '[{"name": "代表作1", "album": "周杰伦精选集"}, {"name": "代表作2", "album": "周杰伦精选集"}, {"name": "代表作3", "album": "最新专辑"}]', '6452'),('李荣浩', '流行', '中国', 
        '1985-07-11', '/uploads/singers/李荣浩.svg', 
        '创作型歌手，以简约风格著称', 'https://music.163.com/#/artist?id=5771', '[{"name": "李荣浩精选集", "year": 2020}, {"name": "最新专辑", "year": 2022}]', '[{"name": "代表作1", "album": "李荣浩精选集"}, {"name": "代表作2", "album": "李荣浩精选集"}, {"name": "代表作3", "album": "最新专辑"}]', '5771'),('张学友', '流行', '中国香港', 
        '1961-07-10', '/uploads/singers/张学友.svg', 
        '四大天王之一，被誉为歌神', 'https://music.163.com/#/artist?id=2116', '[{"name": "张学友精选集", "year": 2020}, {"name": "最新专辑", "year": 2022}]', '[{"name": "代表作1", "album": "张学友精选集"}, {"name": "代表作2", "album": "张学友精选集"}, {"name": "代表作3", "album": "最新专辑"}]', '2116'),('林俊杰', '流行', '新加坡', 
        '1981-03-27', '/uploads/singers/林俊杰.svg', 
        '华语流行乐创作歌手，音乐才子', 'https://music.163.com/#/artist?id=3684', '[{"name": "林俊杰精选集", "year": 2020}, {"name": "最新专辑", "year": 2022}]', '[{"name": "代表作1", "album": "林俊杰精选集"}, {"name": "代表作2", "album": "林俊杰精选集"}, {"name": "代表作3", "album": "最新专辑"}]', '3684'),('邓紫棋', '流行', '中国香港', 
        '1991-08-16', '/uploads/singers/邓紫棋.svg', 
        '实力派女歌手，擅长高音', 'https://music.163.com/#/artist?id=7763', '[{"name": "邓紫棋精选集", "year": 2020}, {"name": "最新专辑", "year": 2022}]', '[{"name": "代表作1", "album": "邓紫棋精选集"}, {"name": "代表作2", "album": "邓紫棋精选集"}, {"name": "代表作3", "album": "最新专辑"}]', '7763'),('薛之谦', '流行', '中国', 
        '1983-07-17', '/uploads/singers/薛之谦.svg', 
        '创作型歌手，以情歌见长', 'https://music.163.com/#/artist?id=5346', '[{"name": "薛之谦精选集", "year": 2020}, {"name": "最新专辑", "year": 2022}]', '[{"name": "代表作1", "album": "薛之谦精选集"}, {"name": "代表作2", "album": "薛之谦精选集"}, {"name": "代表作3", "album": "最新专辑"}]', '5346'),('毛不易', '民谣', '中国', 
        '1994-10-01', '/uploads/singers/毛不易.svg', 
        '实力派民谣歌手，歌词真挚动人', 'https://music.163.com/#/artist?id=12138269', '[{"name": "毛不易精选集", "year": 2020}, {"name": "最新专辑", "year": 2022}]', '[{"name": "代表作1", "album": "毛不易精选集"}, {"name": "代表作2", "album": "毛不易精选集"}, {"name": "代表作3", "album": "最新专辑"}]', '12138269'),('陈奕迅', '流行', '中国香港', 
        '1974-07-27', '/uploads/singers/陈奕迅.svg', 
        '华语乐坛天王，演唱实力超群', 'https://music.163.com/#/artist?id=2116', '[{"name": "陈奕迅精选集", "year": 2020}, {"name": "最新专辑", "year": 2022}]', '[{"name": "代表作1", "album": "陈奕迅精选集"}, {"name": "代表作2", "album": "陈奕迅精选集"}, {"name": "代表作3", "album": "最新专辑"}]', '2116'),('蔡徐坤', '流行', '中国', 
        '1998-08-02', '/uploads/singers/蔡徐坤.svg', 
        '人气偶像歌手', 'https://music.163.com/#/artist?id=1050282', '[{"name": "蔡徐坤精选集", "year": 2020}, {"name": "最新专辑", "year": 2022}]', '[{"name": "代表作1", "album": "蔡徐坤精选集"}, {"name": "代表作2", "album": "蔡徐坤精选集"}, {"name": "代表作3", "album": "最新专辑"}]', '1050282'),('华晨宇', '流行', '中国', 
        '1990-02-07', '/uploads/singers/华晨宇.svg', 
        '火星哥，音乐风格独特', 'https://music.163.com/#/artist?id=861777', '[{"name": "华晨宇精选集", "year": 2020}, {"name": "最新专辑", "year": 2022}]', '[{"name": "代表作1", "album": "华晨宇精选集"}, {"name": "代表作2", "album": "华晨宇精选集"}, {"name": "代表作3", "album": "最新专辑"}]', '861777')
ON DUPLICATE KEY UPDATE
    photo = VALUES(photo),
    description = VALUES(description),
    netease_url = VALUES(netease_url),
    albums = VALUES(albums),
    songs = VALUES(songs),
    netease_id = VALUES(netease_id);
