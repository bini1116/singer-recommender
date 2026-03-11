-- 测试数据脚本
USE singer_db;

SET NAMES utf8mb4;

-- 插入测试歌手数据（包含完整信息）
INSERT INTO `singer` (`name`, `genre`, `country`, `description`, `avatar`, `photo`, `birth_date`, `netease_url`, `netease_id`, `albums`, `songs`) VALUES
('周杰伦', '流行', '中国台湾', '周杰伦（Jay Chou），1979年1月18日出生于台湾省新北市，华语流行乐男歌手、音乐人、演员、导演、编剧，毕业于淡江中学。代表作有《晴天》《稻香》《青花瓷》等。', '/avatar/jay.jpg', '/avatar/jay.jpg', '1979-01-18', 'https://music.163.com/#/artist?id=6452', '6452', '[{"name":"叶惠美","year":"2003"},{"name":"七里香","year":"2004"},{"name":"十一月的萧邦","year":"2005"}]', '[{"name":"晴天","album":"叶惠美"},{"name":"七里香","album":"七里香"},{"name":"稻香","album":"魔杰座"},{"name":"青花瓷","album":"我很忙"}]'),

('林俊杰', '流行', '新加坡', '林俊杰（JJ Lin），1981年3月27日出生于新加坡，华语流行乐男歌手、词曲创作者、音乐制作人。代表作有《江南》《曹操》《修炼爱情》等。', '/avatar/jj.jpg', '/avatar/jj.jpg', '1981-03-27', 'https://music.163.com/#/artist?id=6460', '6460', '[{"name":"乐行者","year":"2003"},{"name":"第二天堂","year":"2004"},{"name":"曹操","year":"2006"}]', '[{"name":"江南","album":"乐行者"},{"name":"曹操","album":"曹操"},{"name":"修炼爱情","album":"因你而在"},{"name":"醉赤壁","album":"JJ陆"}]'),

('Beyond乐队', '摇滚', '中国香港', 'Beyond，中国香港殿堂级摇滚乐队，成立于1983年，由黄家驹、黄家强、黄贯中、叶世荣组成。代表作有《海阔天空》《真的爱你》《光辉岁月》等。', '/avatar/beyond.jpg', '/avatar/beyond.jpg', '1983-01-01', 'https://music.163.com/#/artist?id=11127', '11127', '[{"name":"秘密警察","year":"1988"},{"name":"真的见证","year":"1989"},{"name":"命运派对","year":"1990"}]', '[{"name":"海阔天空","album":"乐与怒"},{"name":"真的爱你","album":"Beyond IV"},{"name":"光辉岁月","album":"命运派对"},{"name":"喜欢你","album":"秘密警察"}]'),

('Taylor Swift', '流行', '美国', 'Taylor Swift，1989年12月13日出生于美国宾夕法尼亚州，美国流行音乐、乡村音乐创作女歌手、音乐制作人、演员、商人。代表作有《Love Story》《Shake It Off》等。', '/avatar/taylor.jpg', '/avatar/taylor.jpg', '1989-12-13', 'https://music.163.com/#/artist?id=36483', '36483', '[{"name":"1989","year":"2014"},{"name":"Reputation","year":"2017"},{"name":"Lover","year":"2019"}]', '[{"name":"Love Story","album":"Fearless"},{"name":"Shake It Off","album":"1989"},{"name":"Blank Space","album":"1989"},{"name":"You Belong With Me","album":"Fearless"}]'),

('陈奕迅', '流行', '中国香港', '陈奕迅（Eason Chan），1974年7月27日出生于香港，华语流行乐男歌手、演员，毕业于英国金斯顿大学。代表作有《十年》《浮夸》《K歌之王》等。', '/avatar/eason.jpg', '/avatar/eason.jpg', '1974-07-27', 'https://music.163.com/#/artist?id=2116', '2116', '[{"name":"Special Thanks To...","year":"2002"},{"name":"黑白灰","year":"2003"},{"name":"U87","year":"2005"}]', '[{"name":"十年","album":"黑白灰"},{"name":"浮夸","album":"U87"},{"name":"K歌之王","album":"打得火热"},{"name":"富士山下","album":"What\'s Going On"}]'),

('薛之谦', '流行', '中国大陆', '薛之谦，1983年7月17日出生于上海市，中国内地流行乐男歌手、音乐制作人、演员。代表作有《认真的雪》《演员》《丑八怪》等。', '/avatar/joker.jpg', '/avatar/joker.jpg', '1983-07-17', 'https://music.163.com/#/artist?id=5781', '5781', '[{"name":"薛之谦","year":"2006"},{"name":"几个薛之谦","year":"2008"},{"name":"意外","year":"2013"}]', '[{"name":"认真的雪","album":"薛之谦"},{"name":"演员","album":"绅士"},{"name":"丑八怪","album":"意外"},{"name":"刚刚好","album":"初学者"}]'),

('邓紫棋', '流行', '中国香港', '邓紫棋（G.E.M.），原名邓诗颖，1991年8月16日出生于上海，华语流行乐女歌手、词曲创作人。代表作有《泡沫》《光年之外》《倒数》等。', '/avatar/gem.jpg', '/avatar/gem.jpg', '1991-08-16', 'https://music.163.com/#/artist?id=8509', '8509', '[{"name":"18...","year":"2009"},{"name":"My Life Will...","year":"2011"},{"name":"Xposed","year":"2012"}]', '[{"name":"泡沫","album":"Xposed"},{"name":"光年之外","album":"单曲"},{"name":"倒数","album":"新的心跳"},{"name":"喜欢你","album":"喜欢你"}]'),

('李荣浩', '流行', '中国大陆', '李荣浩，1985年7月11日出生于安徽省蚌埠市，中国内地流行乐男歌手、音乐制作人、吉他手。代表作有《李白》《模特》《年少有为》等。', '/avatar/ronghao.jpg', '/avatar/ronghao.jpg', '1985-07-11', 'https://music.163.com/#/artist?id=4292', '4292', '[{"name":"模特","year":"2013"},{"name":"李荣浩","year":"2014"},{"name":"有理想","year":"2016"}]', '[{"name":"李白","album":"模特"},{"name":"模特","album":"模特"},{"name":"年少有为","album":"耳朵"},{"name":"麻雀","album":"有理想"}]'),

('五月天', '摇滚', '中国台湾', '五月天（Mayday），台湾摇滚乐团，由乐队团长兼吉他手怪兽、主唱阿信、吉他手石头、贝斯玛莎和鼓手冠佑组成。代表作有《倔强》《突然好想你》等。', '/avatar/mayday.jpg', '/avatar/mayday.jpg', '1997-03-29', 'https://music.163.com/#/artist?id=13193', '13193', '[{"name":"第二人生","year":"2011"},{"name":"第五张创作专辑","year":"2004"},{"name":"时光机","year":"2003"}]', '[{"name":"倔强","album":"神的孩子都在跳舞"},{"name":"突然好想你","album":"后青春期的诗"},{"name":"知足","album":"知足 Just My Pride 最真杰作选"},{"name":"温柔","album":"人生海海"}]'),

('华晨宇', '流行', '中国大陆', '华晨宇，1990年2月7日生于湖北省十堰市，中国内地男歌手，毕业于武汉音乐学院。2013年参加《快乐男声》获得年度总冠军。代表作有《齐天》《好想爱这个世界啊》等。', '/avatar/huachenyu.jpg', '/avatar/huachenyu.jpg', '1990-02-07', 'https://music.163.com/#/artist?id=861777', '861777', '[{"name":"卡西莫多的礼物","year":"2014"},{"name":"异类","year":"2015"},{"name":"H","year":"2018"}]', '[{"name":"齐天","album":"齐天"},{"name":"好想爱这个世界啊","album":"好想爱这个世界啊"},{"name":"斗牛","album":"卡西莫多的礼物"},{"name":"我管你","album":"异类"}]'),

('毛不易', '民谣', '中国大陆', '毛不易，原名王维家，1994年10月1日出生于黑龙江省齐齐哈尔市泰来县，中国内地流行乐男歌手。代表作有《消愁》《像我这样的人》《借》等。', '/avatar/maobuyi.jpg', '/avatar/maobuyi.jpg', '1994-10-01', 'https://music.163.com/#/artist?id=1050282', '1050282', '[{"name":"平凡的一天","year":"2018"},{"name":"小王","year":"2019"}]', '[{"name":"消愁","album":"巨星不易工作室 No.1"},{"name":"像我这样的人","album":"明日之子 第9期"},{"name":"借","album":"平凡的一天"},{"name":"牧马城市","album":"明日之子 第6期"}]'),

('李健', '民谣', '中国大陆', '李健，1974年9月23日生于黑龙江省哈尔滨市，中国内地男歌手、音乐制作人。代表作有《传奇》《风吹麦浪》《贝加尔湖畔》等。', '/avatar/lijian.jpg', '/avatar/lijian.jpg', '1974-09-23', 'https://music.163.com/#/artist?id=4305', '4305', '[{"name":"为你而来","year":"2007"},{"name":"想念你","year":"2011"},{"name":"李健","year":"2014"}]', '[{"name":"传奇","album":"为你而来"},{"name":"风吹麦浪","album":"拾光"},{"name":"贝加尔湖畔","album":"李健"},{"name":"向往","album":"音乐傲骨"}]'),

('许嵩', '流行', '中国大陆', '许嵩（Vae），1986年5月14日出生于安徽省合肥市，中国内地流行乐男歌手、词曲创作人、音乐制作人。代表作有《有何不可》《素颜》《雅俗共赏》等。', '/avatar/xusong.jpg', '/avatar/xusong.jpg', '1986-05-14', 'https://music.163.com/#/artist?id=5771', '5771', '[{"name":"自定义","year":"2009"},{"name":"寻雾启事","year":"2010"},{"name":"苏格拉没有底","year":"2011"}]', '[{"name":"有何不可","album":"自定义"},{"name":"素颜","album":"寻雾启事"},{"name":"雅俗共赏","album":"苏格拉没有底"},{"name":"庐州月","album":"寻雾启事"}]'),

('周深', '流行', '中国大陆', '周深，1992年9月29日出生于湖南省邵阳市，中国内地男歌手，毕业于乌克兰利沃夫国立音乐学院。代表作有《大鱼》《光亮》《达拉崩吧》等。', '/avatar/zhoushen.jpg', '/avatar/zhoushen.jpg', '1992-09-29', 'https://music.163.com/#/artist?id=1018782', '1018782', '[{"name":"深的深","year":"2017"},{"name":"C-929","year":"2020"}]', '[{"name":"大鱼","album":"大鱼"},{"name":"光亮","album":"深的深"},{"name":"达拉崩吧","album":"达拉崩吧"},{"name":"Blue","album":"翼"}]'),

('蔡健雅', '流行', '新加坡', '蔡健雅（Tanya Chua），1975年1月28日出生于新加坡，华语流行乐女歌手、词曲创作人。代表作有《红色高跟鞋》《Beautiful Love》等。', '/avatar/tanya.jpg', '/avatar/tanya.jpg', '1975-01-28', 'https://music.163.com/#/artist?id=9548', '9548', '[{"name":"Goodbye & Hello","year":"2007"},{"name":"若你碰到他","year":"2009"},{"name":"天使与魔鬼的对话","year":"2011"}]', '[{"name":"红色高跟鞋","album":"若你碰到他"},{"name":"Beautiful Love","album":"Beautiful Love"},{"name":"空白格","album":"天使与魔鬼的对话"},{"name":"陌生人","album":"陌生人"}]');

-- 插入测试评价数据
INSERT INTO `review` (`user_id`, `singer_id`, `rating`, `content`) VALUES
(2, 1, 5, '周杰伦的音乐陪伴我成长，每一首歌都很经典！'),
(3, 1, 5, '才华横溢的音乐人，作品质量很高'),
(2, 2, 4, '林俊杰的声音很有辨识度，歌曲很好听'),
(3, 3, 5, 'Beyond是我最喜欢的乐队，永远的经典！'),
(2, 4, 4, 'Taylor Swift的歌曲旋律很棒'),
(3, 5, 5, '陈奕迅的歌声很有感染力，每次听都有不同的感受');

-- 插入测试收藏数据
INSERT INTO `favorite` (`user_id`, `singer_id`) VALUES
(2, 1),
(2, 2),
(2, 3),
(2, 5),
(3, 1),
(3, 3),
(3, 4);

-- 更新歌手统计数据
UPDATE `singer` SET 
    `avg_rating` = (SELECT COALESCE(AVG(`rating`), 0) FROM `review` WHERE `singer_id` = `singer`.`id`),
    `favorite_count` = (SELECT COUNT(*) FROM `favorite` WHERE `singer_id` = `singer`.`id`),
    `view_count` = FLOOR(RAND() * 1000) + 100;

COMMIT;
