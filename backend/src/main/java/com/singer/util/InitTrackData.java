package com.singer.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class InitTrackData implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public InitTrackData(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        createTrackTableIfNeeded();
        upsertTrackSeeds();
        log.info("音乐推荐实验数据已同步");
    }

    private void createTrackTableIfNeeded() {
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS track (
                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                    track_name VARCHAR(255) NOT NULL,
                    artist_name VARCHAR(255) NOT NULL,
                    genre VARCHAR(100),
                    popularity INT DEFAULT 0,
                    duration_ms INT,
                    cover_url VARCHAR(255),
                    tempo FLOAT,
                    energy FLOAT,
                    danceability FLOAT,
                    valence FLOAT,
                    acousticness FLOAT,
                    instrumentalness FLOAT,
                    liveness FLOAT,
                    speechiness FLOAT,
                    loudness FLOAT,
                    track_key INT,
                    mode INT,
                    time_signature INT,
                    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    INDEX idx_artist (artist_name),
                    INDEX idx_genre (genre),
                    INDEX idx_popularity (popularity),
                    INDEX idx_tempo (tempo),
                    INDEX idx_energy (energy),
                    INDEX idx_danceability (danceability),
                    INDEX idx_valence (valence)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                """);
    }

    private void upsertTrackSeeds() {
        String sql = """
                INSERT INTO track
                (id, track_name, artist_name, genre, popularity, duration_ms, cover_url, tempo, energy, danceability, valence, acousticness, instrumentalness, liveness, speechiness, loudness, track_key, mode, time_signature)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                track_name = VALUES(track_name),
                artist_name = VALUES(artist_name),
                genre = VALUES(genre),
                popularity = VALUES(popularity),
                duration_ms = VALUES(duration_ms),
                cover_url = VALUES(cover_url),
                tempo = VALUES(tempo),
                energy = VALUES(energy),
                danceability = VALUES(danceability),
                valence = VALUES(valence),
                acousticness = VALUES(acousticness),
                instrumentalness = VALUES(instrumentalness),
                liveness = VALUES(liveness),
                speechiness = VALUES(speechiness),
                loudness = VALUES(loudness),
                track_key = VALUES(track_key),
                mode = VALUES(mode),
                time_signature = VALUES(time_signature)
                """;

        for (Object[] row : buildSeeds()) {
            jdbcTemplate.update(sql, row);
        }
    }

    private List<Object[]> buildSeeds() {
        return List.of(
                new Object[]{1L, "晴天", "周杰伦", "流行", 97, 269000, "/avatar/jay.jpg", 92F, 0.42F, 0.55F, 0.51F, 0.63F, 0F, 0.12F, 0.04F, -7.2F, 0, 1, 4},
                new Object[]{2L, "稻香", "周杰伦", "流行", 99, 223000, "/avatar/jay.jpg", 108F, 0.76F, 0.73F, 0.82F, 0.28F, 0F, 0.10F, 0.05F, -5.6F, 5, 1, 4},
                new Object[]{3L, "江南", "林俊杰", "流行", 95, 257000, "/avatar/jj.jpg", 126F, 0.78F, 0.71F, 0.66F, 0.21F, 0F, 0.11F, 0.05F, -5.3F, 2, 1, 4},
                new Object[]{4L, "修炼爱情", "林俊杰", "流行", 94, 290000, "/avatar/jj.jpg", 84F, 0.47F, 0.49F, 0.42F, 0.58F, 0F, 0.08F, 0.04F, -7.8F, 9, 1, 4},
                new Object[]{5L, "海阔天空", "Beyond乐队", "摇滚", 96, 326000, "/avatar/beyond.jpg", 134F, 0.86F, 0.62F, 0.71F, 0.10F, 0F, 0.18F, 0.06F, -4.8F, 7, 1, 4},
                new Object[]{6L, "Love Story", "Taylor Swift", "流行", 93, 236000, "/avatar/taylor.jpg", 119F, 0.64F, 0.68F, 0.79F, 0.18F, 0F, 0.13F, 0.04F, -5.9F, 3, 1, 4},
                new Object[]{7L, "Shake It Off", "Taylor Swift", "流行", 98, 219000, "/avatar/taylor.jpg", 160F, 0.91F, 0.82F, 0.89F, 0.08F, 0F, 0.15F, 0.07F, -4.3F, 10, 1, 4},
                new Object[]{8L, "十年", "陈奕迅", "流行", 92, 204000, "/avatar/eason.jpg", 78F, 0.34F, 0.40F, 0.28F, 0.72F, 0F, 0.09F, 0.03F, -8.6F, 1, 1, 4},
                new Object[]{9L, "演员", "薛之谦", "流行", 97, 261000, "/avatar/joker.jpg", 76F, 0.31F, 0.37F, 0.22F, 0.76F, 0F, 0.09F, 0.04F, -9.2F, 11, 0, 4},
                new Object[]{10L, "光年之外", "邓紫棋", "流行", 98, 235000, "/avatar/gem.jpg", 128F, 0.83F, 0.74F, 0.78F, 0.16F, 0F, 0.14F, 0.05F, -4.9F, 6, 1, 4},
                new Object[]{11L, "李白", "李荣浩", "流行", 93, 282000, "/avatar/ronghao.jpg", 132F, 0.79F, 0.77F, 0.74F, 0.18F, 0F, 0.12F, 0.06F, -5.4F, 8, 1, 4},
                new Object[]{12L, "倔强", "五月天", "摇滚", 94, 291000, "/avatar/mayday.jpg", 138F, 0.88F, 0.67F, 0.76F, 0.11F, 0F, 0.19F, 0.07F, -4.6F, 9, 1, 4},
                new Object[]{13L, "齐天", "华晨宇", "流行", 91, 263000, "/avatar/huachenyu.jpg", 145F, 0.92F, 0.64F, 0.58F, 0.09F, 0F, 0.21F, 0.08F, -4.1F, 4, 0, 4},
                new Object[]{14L, "消愁", "毛不易", "民谣", 96, 260000, "/avatar/maobuyi.jpg", 70F, 0.18F, 0.32F, 0.24F, 0.88F, 0F, 0.08F, 0.05F, -12.5F, 2, 1, 4},
                new Object[]{15L, "传奇", "李健", "民谣", 89, 252000, "/avatar/lijian.jpg", 68F, 0.15F, 0.28F, 0.21F, 0.91F, 0F, 0.07F, 0.03F, -13.3F, 0, 1, 4},
                new Object[]{16L, "有何不可", "许嵩", "流行", 90, 240000, "/avatar/xusong.jpg", 102F, 0.54F, 0.58F, 0.63F, 0.49F, 0F, 0.10F, 0.04F, -6.8F, 7, 1, 4},
                new Object[]{17L, "大鱼", "周深", "流行", 95, 312000, "/avatar/zhoushen.jpg", 72F, 0.23F, 0.35F, 0.31F, 0.84F, 0.02F, 0.09F, 0.04F, -11.1F, 5, 1, 4},
                new Object[]{18L, "Beautiful Love", "蔡健雅", "流行", 88, 250000, "/avatar/tanya.jpg", 74F, 0.27F, 0.38F, 0.36F, 0.81F, 0.01F, 0.09F, 0.04F, -10.4F, 3, 1, 4}
        );
    }
}
