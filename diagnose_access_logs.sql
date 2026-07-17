-- ============================================
-- 诊断 access_logs 表数据匹配问题
-- ============================================
USE smart_dormitory;

-- 1. 查看所有学生用户
SELECT '=== 所有学生用户 ===' AS info;
SELECT id, username, name, dormitory_no, role 
FROM users 
WHERE role = 'STUDENT'
ORDER BY id;

-- 2. 查看所有门禁记录
SELECT '=== 所有门禁记录 ===' AS info;
SELECT id, user_id, username, dormitory_no, access_time, access_result
FROM access_logs
ORDER BY user_id, access_time DESC
LIMIT 50;

-- 3. 检查数据匹配情况
SELECT '=== 数据匹配检查 ===' AS info;
SELECT 
    u.id AS user_id,
    u.username AS user_username,
    u.name AS user_name,
    u.dormitory_no AS user_dorm,
    al.id AS log_id,
    al.user_id AS log_user_id,
    al.username AS log_username,
    al.dormitory_no AS log_dorm,
    CASE 
        WHEN al.id IS NULL THEN '⚠️ 该学生没有门禁记录'
        WHEN al.user_id = u.id AND al.username = u.username THEN '✅ 数据匹配'
        ELSE '❌ 数据不匹配！'
    END AS match_status
FROM users u
LEFT JOIN access_logs al ON u.id = al.user_id
WHERE u.role = 'STUDENT'
ORDER BY u.id, al.access_time DESC
LIMIT 50;

-- 4. 找出不匹配的门禁记录
SELECT '=== 不匹配的门禁记录（user_id 与 users.id 不一致）===' AS info;
SELECT 
    al.id AS log_id,
    al.user_id AS log_user_id,
    al.username AS log_username,
    al.dormitory_no AS log_dormitory,
    al.access_time,
    u.id AS correct_user_id,
    u.username AS correct_username,
    u.name AS correct_name,
    u.dormitory_no AS correct_dormitory
FROM access_logs al
INNER JOIN users u ON al.dormitory_no = u.dormitory_no AND u.role = 'STUDENT'
WHERE al.user_id != u.id
ORDER BY al.id;
