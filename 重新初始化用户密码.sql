-- 重新初始化用户密码
-- 使用在线BCrypt工具生成的标准哈希值

USE singer_db;

-- 删除现有用户
DELETE FROM user WHERE username IN ('admin', 'user1', 'user2');

-- 重新插入用户（使用正确的BCrypt哈希）
-- admin / admin123
-- 使用Spring Security BCryptPasswordEncoder默认强度10生成
INSERT INTO user (username, password, email, role, avatar, status) 
VALUES ('admin', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'admin@singer.com', 'ADMIN', '/avatar/admin.jpg', 1);

-- user1 / user123
INSERT INTO user (username, password, email, role, avatar, status) 
VALUES ('user1', '$2a$10$GRLdNijSQMUvl/au9ofL.eDDDVGATJeNmpNu2fRFERlR0zRbM6OwG', 'user1@test.com', 'USER', '/avatar/default.jpg', 1);

-- user2 / user123
INSERT INTO user (username, password, email, role, avatar, status) 
VALUES ('user2', '$2a$10$GRLdNijSQMUvl/au9ofL.eDDDVGATJeNmpNu2fRFERlR0zRbM6OwG', 'user2@test.com', 'USER', '/avatar/default.jpg', 1);

-- 验证插入结果
SELECT id, username, role, LEFT(password, 30) as password_hash FROM user;

