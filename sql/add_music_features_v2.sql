-- 扩展歌手表结构，添加歌词和音乐特征字段
ALTER TABLE singer
ADD COLUMN lyrics TEXT COMMENT '热门歌曲歌词（JSON格式）',
ADD COLUMN music_style VARCHAR(255) COMMENT '音乐风格标签（如：抒情、摇滚、电子等）',
ADD COLUMN emotion_tags VARCHAR(255) COMMENT '情感标签（如：欢快、悲伤、励志等）',
ADD COLUMN qq_music_id VARCHAR(100) COMMENT 'QQ音乐歌手ID',
ADD COLUMN similar_artists TEXT COMMENT '相似歌手列表（JSON格式）',
ADD COLUMN top_tracks TEXT COMMENT '热门歌曲详情（JSON格式，包含歌词）';

-- 创建索引以提高查询性能
CREATE INDEX idx_music_style ON singer(music_style);
CREATE INDEX idx_emotion_tags ON singer(emotion_tags);
