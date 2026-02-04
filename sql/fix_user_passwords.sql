-- 修复用户密码
-- 使用正确的 BCrypt 哈希值
USE singer_db;

-- 更新 admin 用户密码（admin123）
-- BCrypt 哈希: $2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z2EHCLBKaJ8iYKhY3KZWkXLW
UPDATE `user` 
SET `password` = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z2EHCLBKaJ8iYKhY3KZWkXLW'
WHERE `username` = 'admin';

-- 更新 user1 用户密码（123456）
-- BCrypt 哈希: $2a$10$eACCYoNRVGpSH.Dlf/iI/uoO2Xk7hYd6b9vUJl/FsQN8gB8FbBkZS
UPDATE `user` 
SET `password` = '$2a$10$eACCYoNRVGpSH.Dlf/iI/uoO2Xk7hYd6b9vUJl/FsQN8gB8FbBkZS'
WHERE `username` = 'user1';

-- 更新 user2 用户密码（123456）
UPDATE `user` 
SET `password` = '$2a$10$eACCYoNRVGpSH.Dlf/iI/uoO2Xk7hYd6b9vUJl/FsQN8gB8FbBkZS'
WHERE `username` = 'user2';

-- 验证更新结果
SELECT 
    id,
    username,
    role,
    LENGTH(password) as password_length,
    SUBSTRING(password, 1, 7) as password_prefix
FROM `user`
WHERE username IN ('admin', 'user1', 'user2');

COMMIT;

