-- ============================================
-- 修复 bills 表数据：通过宿舍号正确匹配 student_id
-- ============================================
USE smart_dormitory;

-- 1. 更新所有不匹配的 student_id
-- 逻辑：bills.dormitory_no = users.dormitory_no 且 users.role = 'STUDENT'
UPDATE bills b
INNER JOIN users u ON b.dormitory_no = u.dormitory_no AND u.role = 'STUDENT'
SET b.student_id = u.id
WHERE b.student_id != u.id;

-- 2. 添加 username 字段（如果还没有）
SET @col_exists = (
    SELECT COUNT(*) 
    FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = 'smart_dormitory' 
    AND TABLE_NAME = 'bills' 
    AND COLUMN_NAME = 'username'
);

SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE bills ADD COLUMN username VARCHAR(50) DEFAULT NULL COMMENT ''学生学号'' AFTER student_id', 
    'SELECT ''username 字段已存在'' AS info'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 3. 更新 username 字段
UPDATE bills b
INNER JOIN users u ON b.student_id = u.id
SET b.username = u.username
WHERE b.username IS NULL OR b.username != u.username;

-- 4. 验证修复结果
SELECT '=== 修复后验证 ===' AS info;
SELECT 
    u.id AS user_id,
    u.username AS user_username,
    u.name AS user_name,
    u.dormitory_no AS user_dorm,
    b.id AS bill_id,
    b.student_id AS bill_student_id,
    b.username AS bill_username,
    b.dormitory_no AS bill_dorm,
    b.period AS bill_period,
    b.total_amount AS amount,
    CASE 
        WHEN b.id IS NULL THEN '⚠️ 该学生没有账单'
        WHEN b.student_id = u.id AND b.username = u.username THEN '✅ 数据匹配'
        ELSE '❌ 仍有问题！'
    END AS match_status
FROM users u
LEFT JOIN bills b ON u.id = b.student_id
WHERE u.role = 'STUDENT'
ORDER BY u.id, b.period DESC;

-- 5. 创建索引（如果还没有）
SET @idx_exists = (
    SELECT COUNT(*) 
    FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = 'smart_dormitory' 
    AND TABLE_NAME = 'bills' 
    AND INDEX_NAME = 'idx_username'
);

SET @sql = IF(@idx_exists = 0, 
    'CREATE INDEX idx_username ON bills(username)', 
    'SELECT ''idx_username 索引已存在'' AS info'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SELECT '✅ 数据修复完成！' AS result;
