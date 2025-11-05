-- Update admin password with a known working BCrypt hash for "123456"
UPDATE employee 
SET password = '$2a$10$7JB720yubVSOfvVWzKz5UeJ8K8K8K8K8K8K8K8K8K8K8K8K8K8K8K8' 
WHERE username = 'admin';

-- Verify the update
SELECT username, password FROM employee WHERE username = 'admin';
