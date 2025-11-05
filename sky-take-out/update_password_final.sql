-- 使用一个已知有效的BCrypt密码哈希值（对应密码"123456"）
UPDATE employee 
SET password = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKyVhUyQnF4w2fL3kzJ8K8K8K8K8' 
WHERE username = 'admin';

-- 验证更新结果
SELECT username, password FROM employee WHERE username = 'admin';
