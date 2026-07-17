-- 检查数据库中的数据匹配问题
USE smart_dormitory;

-- 1. 查看所有用户
SELECT id, username, name, dormitory_no, role FROM users WHERE role = 'STUDENT';

-- 2. 查看所有账单及其关联的用户
SELECT 
    b.id as bill_id,
    b.student_id,
    b.username as bill_username,
    b.dormitory_no as bill_dorm,
    u.id as user_id,
    u.username as user_username,
    u.name as user_name,
    u.dormitory_no as user_dorm,
    CASE 
        WHEN b.student_id = u.id THEN '✅ 匹配'
        ELSE '❌ 不匹配'
    END as match_status
FROM bills b
LEFT JOIN users u ON b.student_id = u.id
ORDER BY b.student_id;

-- 3. 检查是否有 student_id 不存在于 users 表的账单
SELECT b.* 
FROM bills b
LEFT JOIN users u ON b.student_id = u.id
WHERE u.id IS NULL;
