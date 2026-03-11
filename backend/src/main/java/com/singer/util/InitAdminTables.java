package com.singer.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class InitAdminTables implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public InitAdminTables(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS recommend_run_log (
                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                    admin_user_id BIGINT,
                    target_user_id BIGINT NOT NULL,
                    algorithm_type VARCHAR(32) NOT NULL,
                    limit_count INT DEFAULT 10,
                    candidate_count INT DEFAULT 0,
                    result_count INT DEFAULT 0,
                    status VARCHAR(32) DEFAULT 'SUCCESS',
                    message VARCHAR(255),
                    duration_ms BIGINT DEFAULT 0,
                    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                    INDEX idx_target_user (target_user_id),
                    INDEX idx_algorithm (algorithm_type),
                    INDEX idx_created_time (created_time)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                """);
        log.info("管理后台扩展表已同步");
    }
}
