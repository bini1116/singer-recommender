-- 检查用户密码
USE singer_db;

SELECT 
    id,
    username,
    role,
    LENGTH(password) as password_length,
    SUBSTRING(password, 1, 30) as password_prefix,
    status
FROM user
WHERE username IN ('admin', 'user1', 'user2')
ORDER BY id;

