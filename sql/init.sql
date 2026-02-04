-- 创建数据库
CREATE DATABASE IF NOT EXISTS singer_db CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE singer_db;

SET NAMES utf8mb4;

-- 1. 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（加密）',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `avatar` VARCHAR(255) DEFAULT '/avatar/default.jpg' COMMENT '头像URL',
    `role` VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色：USER/ADMIN',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1正常 0禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_email` (`email`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 歌手表
CREATE TABLE IF NOT EXISTS `singer` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '歌手ID',
    `name` VARCHAR(100) NOT NULL COMMENT '歌手名称',
    `avatar` VARCHAR(255) DEFAULT '/avatar/singer_default.jpg' COMMENT '头像URL',
    `photo` VARCHAR(255) DEFAULT NULL COMMENT '歌手图片',
    `genre` VARCHAR(50) DEFAULT NULL COMMENT '流派',
    `country` VARCHAR(50) DEFAULT NULL COMMENT '国家/地区',
    `description` TEXT DEFAULT NULL COMMENT '简介',
    `birth_date` DATE DEFAULT NULL COMMENT '出生日期',
    `view_count` INT NOT NULL DEFAULT 0 COMMENT '浏览量',
    `favorite_count` INT NOT NULL DEFAULT 0 COMMENT '收藏数',
    `avg_rating` DECIMAL(3,2) NOT NULL DEFAULT 0.00 COMMENT '平均评分',
    `netease_url` VARCHAR(255) DEFAULT NULL COMMENT '网易云音乐链接',
    `netease_id` VARCHAR(50) DEFAULT NULL COMMENT '网易云歌手ID',
    `albums` TEXT DEFAULT NULL COMMENT '专辑信息（JSON）',
    `songs` TEXT DEFAULT NULL COMMENT '热门歌曲（JSON）',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1正常 0删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_genre` (`genre`),
    INDEX `idx_avg_rating` (`avg_rating`),
    INDEX `idx_favorite_count` (`favorite_count`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='歌手表';

-- 3. 评价表
CREATE TABLE IF NOT EXISTS `review` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评价ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `singer_id` BIGINT NOT NULL COMMENT '歌手ID',
    `rating` INT NOT NULL COMMENT '评分1-5',
    `content` TEXT DEFAULT NULL COMMENT '评论内容',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1正常 0删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_singer` (`user_id`, `singer_id`),
    INDEX `idx_singer_id` (`singer_id`),
    INDEX `idx_user_id` (`user_id`),
    CONSTRAINT `fk_review_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_review_singer` FOREIGN KEY (`singer_id`) REFERENCES `singer` (`id`) ON DELETE CASCADE,
    CONSTRAINT `chk_rating` CHECK (`rating` BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

-- 4. 收藏表
CREATE TABLE IF NOT EXISTS `favorite` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `singer_id` BIGINT NOT NULL COMMENT '歌手ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_singer` (`user_id`, `singer_id`),
    INDEX `idx_singer_id` (`singer_id`),
    INDEX `idx_user_id` (`user_id`),
    CONSTRAINT `fk_favorite_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_favorite_singer` FOREIGN KEY (`singer_id`) REFERENCES `singer` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- 插入初始管理员账户
-- 密码：admin123 （BCrypt加密后）
INSERT INTO `user` (`username`, `password`, `email`, `role`, `avatar`) 
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z2EHCLBKaJ8iYKhY3KZWkXLW', 'admin@singer.com', 'ADMIN', '/avatar/admin.jpg');

-- 插入测试用户
-- 密码：123456 （BCrypt加密后）
INSERT INTO `user` (`username`, `password`, `email`, `role`) 
VALUES 
('user1', '$2a$10$eACCYoNRVGpSH.Dlf/iI/uoO2Xk7hYd6b9vUJl/FsQN8gB8FbBkZS', 'user1@test.com', 'USER'),
('user2', '$2a$10$eACCYoNRVGpSH.Dlf/iI/uoO2Xk7hYd6b9vUJl/FsQN8gB8FbBkZS', 'user2@test.com', 'USER');

COMMIT;
