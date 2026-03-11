USE singer_db;
SET NAMES utf8mb4;

-- 创建歌曲表（包含音频特征）
CREATE TABLE IF NOT EXISTS `track` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,

    -- 基本信息
    track_name VARCHAR(255) NOT NULL,
    artist_name VARCHAR(255) NOT NULL,
    genre VARCHAR(100),
    popularity INT DEFAULT 0,
    duration_ms INT,
    cover_url VARCHAR(255),

    -- 音频特征（来自 Spotify）
    tempo FLOAT COMMENT '节奏（BPM）',
    energy FLOAT COMMENT '能量（0-1）',
    danceability FLOAT COMMENT '可舞性（0-1）',
    valence FLOAT COMMENT '情绪（0-1，悲伤到快乐）',
    acousticness FLOAT COMMENT '原声程度（0-1）',
    instrumentalness FLOAT COMMENT '器乐程度（0-1）',
    liveness FLOAT COMMENT '现场感（0-1）',
    speechiness FLOAT COMMENT '语音程度（0-1）',
    loudness FLOAT COMMENT '响度（dB）',
    track_key INT COMMENT '调性（0-11）',
    mode INT COMMENT '模式（0=Minor, 1=Major）',
    time_signature INT COMMENT '拍号',

    -- 时间戳
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    -- 索引
    INDEX idx_artist (artist_name),
    INDEX idx_genre (genre),
    INDEX idx_popularity (popularity),
    INDEX idx_tempo (tempo),
    INDEX idx_energy (energy),
    INDEX idx_danceability (danceability),
    INDEX idx_valence (valence)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='歌曲表（包含音频特征）';

-- 创建用户听歌历史表
CREATE TABLE IF NOT EXISTS `user_listening_history` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    track_id BIGINT NOT NULL,
    play_count INT DEFAULT 1,
    rating INT COMMENT '用户评分（1-5）',
    last_played DATETIME,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_user (user_id),
    INDEX idx_track (track_id),
    INDEX idx_last_played (last_played),
    UNIQUE KEY uk_user_track (user_id, track_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户听歌历史';

-- 创建用户音乐偏好表
CREATE TABLE IF NOT EXISTS `user_music_preference` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL UNIQUE,

    -- 用户偏好的音频特征（平均值）
    avg_tempo FLOAT,
    avg_energy FLOAT,
    avg_danceability FLOAT,
    avg_valence FLOAT,
    avg_acousticness FLOAT,
    avg_instrumentalness FLOAT,
    avg_liveness FLOAT,
    avg_speechiness FLOAT,
    avg_loudness FLOAT,

    -- 偏好的流派（JSON）
    favorite_genres TEXT,

    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户音乐偏好';

-- 初始化音乐推荐实验数据
INSERT INTO `track`
(`id`, `track_name`, `artist_name`, `genre`, `popularity`, `duration_ms`, `cover_url`, `tempo`, `energy`, `danceability`, `valence`, `acousticness`, `instrumentalness`, `liveness`, `speechiness`, `loudness`, `track_key`, `mode`, `time_signature`)
VALUES
(1, '晴天', '周杰伦', '流行', 97, 269000, '/avatar/jay.jpg', 92, 0.42, 0.55, 0.51, 0.63, 0.00, 0.12, 0.04, -7.2, 0, 1, 4),
(2, '稻香', '周杰伦', '流行', 99, 223000, '/avatar/jay.jpg', 108, 0.76, 0.73, 0.82, 0.28, 0.00, 0.10, 0.05, -5.6, 5, 1, 4),
(3, '江南', '林俊杰', '流行', 95, 257000, '/avatar/jj.jpg', 126, 0.78, 0.71, 0.66, 0.21, 0.00, 0.11, 0.05, -5.3, 2, 1, 4),
(4, '修炼爱情', '林俊杰', '流行', 94, 290000, '/avatar/jj.jpg', 84, 0.47, 0.49, 0.42, 0.58, 0.00, 0.08, 0.04, -7.8, 9, 1, 4),
(5, '海阔天空', 'Beyond乐队', '摇滚', 96, 326000, '/avatar/beyond.jpg', 134, 0.86, 0.62, 0.71, 0.10, 0.00, 0.18, 0.06, -4.8, 7, 1, 4),
(6, 'Love Story', 'Taylor Swift', '流行', 93, 236000, '/avatar/taylor.jpg', 119, 0.64, 0.68, 0.79, 0.18, 0.00, 0.13, 0.04, -5.9, 3, 1, 4),
(7, 'Shake It Off', 'Taylor Swift', '流行', 98, 219000, '/avatar/taylor.jpg', 160, 0.91, 0.82, 0.89, 0.08, 0.00, 0.15, 0.07, -4.3, 10, 1, 4),
(8, '十年', '陈奕迅', '流行', 92, 204000, '/avatar/eason.jpg', 78, 0.34, 0.40, 0.28, 0.72, 0.00, 0.09, 0.03, -8.6, 1, 1, 4),
(9, '演员', '薛之谦', '流行', 97, 261000, '/avatar/joker.jpg', 76, 0.31, 0.37, 0.22, 0.76, 0.00, 0.09, 0.04, -9.2, 11, 0, 4),
(10, '光年之外', '邓紫棋', '流行', 98, 235000, '/avatar/gem.jpg', 128, 0.83, 0.74, 0.78, 0.16, 0.00, 0.14, 0.05, -4.9, 6, 1, 4),
(11, '李白', '李荣浩', '流行', 93, 282000, '/avatar/ronghao.jpg', 132, 0.79, 0.77, 0.74, 0.18, 0.00, 0.12, 0.06, -5.4, 8, 1, 4),
(12, '倔强', '五月天', '摇滚', 94, 291000, '/avatar/mayday.jpg', 138, 0.88, 0.67, 0.76, 0.11, 0.00, 0.19, 0.07, -4.6, 9, 1, 4),
(13, '齐天', '华晨宇', '流行', 91, 263000, '/avatar/huachenyu.jpg', 145, 0.92, 0.64, 0.58, 0.09, 0.00, 0.21, 0.08, -4.1, 4, 0, 4),
(14, '消愁', '毛不易', '民谣', 96, 260000, '/avatar/maobuyi.jpg', 70, 0.18, 0.32, 0.24, 0.88, 0.00, 0.08, 0.05, -12.5, 2, 1, 4),
(15, '传奇', '李健', '民谣', 89, 252000, '/avatar/lijian.jpg', 68, 0.15, 0.28, 0.21, 0.91, 0.00, 0.07, 0.03, -13.3, 0, 1, 4),
(16, '有何不可', '许嵩', '流行', 90, 240000, '/avatar/xusong.jpg', 102, 0.54, 0.58, 0.63, 0.49, 0.00, 0.10, 0.04, -6.8, 7, 1, 4),
(17, '大鱼', '周深', '流行', 95, 312000, '/avatar/zhoushen.jpg', 72, 0.23, 0.35, 0.31, 0.84, 0.02, 0.09, 0.04, -11.1, 5, 1, 4),
(18, 'Beautiful Love', '蔡健雅', '流行', 88, 250000, '/avatar/tanya.jpg', 74, 0.27, 0.38, 0.36, 0.81, 0.01, 0.09, 0.04, -10.4, 3, 1, 4)
ON DUPLICATE KEY UPDATE
`track_name` = VALUES(`track_name`),
`artist_name` = VALUES(`artist_name`),
`genre` = VALUES(`genre`),
`popularity` = VALUES(`popularity`),
`duration_ms` = VALUES(`duration_ms`),
`cover_url` = VALUES(`cover_url`),
`tempo` = VALUES(`tempo`),
`energy` = VALUES(`energy`),
`danceability` = VALUES(`danceability`),
`valence` = VALUES(`valence`),
`acousticness` = VALUES(`acousticness`),
`instrumentalness` = VALUES(`instrumentalness`),
`liveness` = VALUES(`liveness`),
`speechiness` = VALUES(`speechiness`),
`loudness` = VALUES(`loudness`),
`track_key` = VALUES(`track_key`),
`mode` = VALUES(`mode`),
`time_signature` = VALUES(`time_signature`);
