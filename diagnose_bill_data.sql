-- ============================================
-- 数据库诊断脚本：检查 bills 数据匹配问题
-- ============================================
USE smart_dormitory;

-- 1. 查看所有学生用户
SELECT '=== 所有学生用户 ===' AS info;
SELECT id, username, name, dormitory_no, role 
FROM users 
WHERE role = 'STUDENT'
ORDER BY id;

-- 2. 查看所有账单
SELECT '=== 所有账单 ===' AS info;
SELECT b.id, b.student_id, b.username, b.dormitory_no, b.period, b.total_amount
FROM bills b
ORDER BY b.student_id;

-- 3. 检查数据匹配情况
SELECT '=== 数据匹配检查 ===' AS info;
SELECT 
    u.id AS user_id,
    u.username AS user_username,
    u.name AS user_name,
    u.dormitory_no AS user_dorm,
    b.id AS bill_id,
    b.student_id AS bill_student_id,
    b.username AS bill_username,
    b.dormitory_no AS bill_dorm,
    CASE 
        WHEN b.id IS NULL THEN '⚠️ 该学生没有账单'
        WHEN b.student_id = u.id THEN '✅ 数据匹配'
        ELSE '❌ 数据不匹配！'
    END AS match_status
FROM users u
LEFT JOIN bills b ON u.id = b.student_id
WHERE u.role = 'STUDENT'
ORDER BY u.id;

-- 4. 找出不匹配的账单
SELECT '=== 不匹配的账单（student_id 与 users.id 不一致）===' AS info;
SELECT 
    b.id AS bill_id,
    b.student_id AS bill_student_id,
    b.dormitory_no AS bill_dormitory,
    u.id AS correct_user_id,
    u.username AS correct_username,
    u.name AS correct_name,
    u.dormitory_no AS correct_dormitory
FROM bills b
INNER JOIN users u ON b.dormitory_no = u.dormitory_no AND u.role = 'STUDENT'
WHERE b.student_id != u.id;
