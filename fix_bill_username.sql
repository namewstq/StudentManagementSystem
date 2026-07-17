-- 修复 bills 表：添加 username 字段，改用学号关联查询
USE smart_dormitory;

-- 1. 添加 username 字段
ALTER TABLE bills 
ADD COLUMN username VARCHAR(50) DEFAULT NULL COMMENT '学生学号' AFTER student_id;

-- 2. 创建索引
CREATE INDEX idx_username ON bills(username);

-- 3. 从 users 表同步 username 到 bills 表
UPDATE bills b
INNER JOIN users u ON b.student_id = u.id
SET b.username = u.username
WHERE b.username IS NULL;

-- 4. 设置 NOT NULL 约束（数据同步完成后）
ALTER TABLE bills 
MODIFY COLUMN username VARCHAR(50) NOT NULL COMMENT '学生学号';

-- 5. 验证数据
SELECT b.id, b.student_id, b.username, u.username as user_username, b.dormitory_no
FROM bills b
LEFT JOIN users u ON b.student_id = u.id
LIMIT 20;
