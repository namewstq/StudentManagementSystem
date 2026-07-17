-- ============================================
-- 修复 access_logs 表数据：通过宿舍号正确匹配 user_id
-- ============================================
USE smart_dormitory;

-- 1. 更新所有不匹配的 user_id 和 username
-- 逻辑：access_logs.dormitory_no = users.dormitory_no 且 users.role = 'STUDENT'
UPDATE access_logs al
INNER JOIN users u ON al.dormitory_no = u.dormitory_no AND u.role = 'STUDENT'
SET al.user_id = u.id,
    al.username = u.username
WHERE al.user_id != u.id OR al.username != u.username;

-- 2. 验证修复结果
SELECT '=== 修复后验证 ===' AS info;
SELECT 
    u.id AS user_id,
    u.username AS user_username,
    u.name AS user_name,
    u.dormitory_no AS user_dorm,
    al.id AS log_id,
    al.user_id AS log_user_id,
    al.username AS log_username,
    al.dormitory_no AS log_dorm,
    al.access_time,
    CASE 
        WHEN al.id IS NULL THEN '️ 该学生没有门禁记录'
        WHEN al.user_id = u.id AND al.username = u.username THEN '✅ 数据匹配'
        ELSE ' 仍有问题！'
    END AS match_status
FROM users u
LEFT JOIN access_logs al ON u.id = al.user_id
WHERE u.role = 'STUDENT'
ORDER BY u.id, al.access_time DESC
LIMIT 50;

SELECT '✅ 门禁记录数据修复完成！' AS result;
