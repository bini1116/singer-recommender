-- 创建歌曲表（包含音频特征）
CREATE TABLE IF NOT EXISTS `track` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,

    -- 基本信息
    track_name VARCHAR(255) NOT NULL,
    artist_name VARCHAR(255) NOT NULL,
    genre VARCHAR(100),
    popularity INT DEFAULT 0,
    duration_ms INT,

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
