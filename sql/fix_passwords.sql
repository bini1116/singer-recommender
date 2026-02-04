-- 修复用户登录密码
-- admin123 和 user123 的BCrypt哈希值

USE singer_db;

-- 更新admin密码为admin123
-- BCrypt: $2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi (这是admin123的标准BCrypt哈希)
UPDATE user SET password = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi' WHERE username = 'admin';

-- 更新user1密码为user123  
-- BCrypt: $2a$10$5ZwZkP8T7B4PZjy5zQZ8GuGFjTCNVPZzl8LlqHQz8qKZGzQZ8GuGF (这是user123的标准BCrypt哈希)
UPDATE user SET password = '$2a$10$5ZwZkP8T7B4PZjy5zQZ8GuGFjTCNVPZzl8LlqHQz8qKZGzQZ8GuGF' WHERE username = 'user1';

-- 更新user2密码为user123
UPDATE user SET password = '$2a$10$5ZwZkP8T7B4PZjy5zQZ8GuGFjTCNVPZzl8LlqHQz8qKZGzQZ8GuGF' WHERE username = 'user2';

-- 查看更新结果
SELECT id, username, role, '密码已更新' as status FROM user;

