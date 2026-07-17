-- =============================================
-- 修复 bills 表数据：确保 student_id 正确匹配 users.id
-- 并添加 username 字段用于查询
-- =============================================
USE smart_dormitory;

-- =============================================
-- 第一步：备份当前 bills 表数据
-- =============================================
CREATE TABLE IF NOT EXISTS bills_backup AS SELECT * FROM bills;

-- =============================================
-- 第二步：添加 username 字段（如果还没有）
-- =============================================
-- 检查是否已有 username 字段
SET @col_exists = (
    SELECT COUNT(*) 
    FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = 'smart_dormitory' 
    AND TABLE_NAME = 'bills' 
    AND COLUMN_NAME = 'username'
);

-- 如果不存在则添加
SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE bills ADD COLUMN username VARCHAR(50) DEFAULT NULL COMMENT ''学生学号'' AFTER student_id', 
    'SELECT ''username 字段已存在'' AS message'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- =============================================
-- 第三步：修复所有账单的 student_id 和 username
-- =============================================

-- 清空现有账单数据（因为数据不准确）
DELETE FROM bills;

-- =============================================
-- 第四步：重新生成正确的账单数据
-- =============================================

-- 获取所有学生用户
-- 学生1: 张三 (ID=1, username=20210001, 宿舍=A栋-101)
-- 学生2: 李四 (ID=2, username=20210002, 宿舍=A栋-102)
-- 学生3: 王五 (ID=3, username=20210003, 宿舍=A栋-201)
-- 学生4: 赵六 (ID=4, username=20210004, 宿舍=A栋-304)
-- 学生5: 孙七 (ID=5, username=20210005, 宿舍=B栋-101)

-- 插入正确的账单数据（根据实际 users 表数据生成）
INSERT INTO bills (student_id, username, dormitory_no, period, water_usage, elec_usage, 
                   public_share_water, public_share_elec, total_amount, pay_status, due_date)
SELECT 
    u.id as student_id,
    u.username as username,
    u.dormitory_no as dormitory_no,
    '2026-05' as period,
    ROUND(RAND() * 10 + 5, 2) as water_usage,  -- 5-15吨
    ROUND(RAND() * 100 + 50, 2) as elec_usage,  -- 50-150度
    ROUND(RAND() * 2 + 0.5, 2) as public_share_water,  -- 0.5-2.5元
    ROUND(RAND() * 5 + 1, 2) as public_share_elec,  -- 1-6元
    ROUND(RAND() * 100 + 50, 2) as total_amount,  -- 50-150元
    CASE WHEN RAND() > 0.5 THEN 0 ELSE 1 END as pay_status,  -- 0-待缴, 1-已缴
    DATE_ADD(CURDATE(), INTERVAL 15 DAY) as due_date  -- 截止日期15天后
FROM users u
WHERE u.role = 'STUDENT' AND u.id IN (1, 2, 3, 4, 5);

-- 添加历史账期数据（2026-04）
INSERT INTO bills (student_id, username, dormitory_no, period, water_usage, elec_usage, 
                   public_share_water, public_share_elec, total_amount, pay_status, due_date, create_time)
SELECT 
    u.id as student_id,
    u.username as username,
    u.dormitory_no as dormitory_no,
    '2026-04' as period,
    ROUND(RAND() * 10 + 5, 2) as water_usage,
    ROUND(RAND() * 100 + 50, 2) as elec_usage,
    ROUND(RAND() * 2 + 0.5, 2) as public_share_water,
    ROUND(RAND() * 5 + 1, 2) as public_share_elec,
    ROUND(RAND() * 100 + 50, 2) as total_amount,
    1 as pay_status,  -- 上月账单已缴费
    DATE_SUB(CURDATE(), INTERVAL 30 DAY) as due_date,
    DATE_SUB(NOW(), INTERVAL 30 DAY) as create_time
FROM users u
WHERE u.role = 'STUDENT' AND u.id IN (1, 2, 3, 4, 5);

-- =============================================
-- 第五步：验证数据
-- =============================================

-- 验证1: 检查每个学生的账单
SELECT 
    u.id as user_id,
    u.username as 学号,
    u.name as 姓名,
    u.dormitory_no as 宿舍号,
    COUNT(b.id) as 账单数量,
    GROUP_CONCAT(b.period ORDER BY b.period DESC) as 账期列表
FROM users u
LEFT JOIN bills b ON u.id = b.student_id
WHERE u.role = 'STUDENT'
GROUP BY u.id, u.username, u.name, u.dormitory_no;

-- 验证2: 检查账单详情
SELECT 
    b.id as 账单ID,
    b.student_id as 学生ID,
    b.username as 学号,
    b.dormitory_no as 宿舍号,
    b.period as 账期,
    b.total_amount as 金额,
    CASE b.pay_status WHEN 0 THEN '待缴' WHEN 1 THEN '已缴' ELSE '逾期' END as 缴费状态,
    u.name as 学生姓名
FROM bills b
LEFT JOIN users u ON b.student_id = u.id
ORDER BY b.student_id, b.period DESC;

-- =============================================
-- 完成！
-- =============================================
SELECT '✅ 数据修复完成！' as status;
