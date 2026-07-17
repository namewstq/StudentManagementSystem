-- =====================================================
-- 修复用户ID=6(赵六)的数据隔离问题
-- 将原本属于周八(B栋-202)的账单和门禁记录迁移给赵六(A栋-304)
-- =====================================================

USE smart_dormitory;

-- 1. 修复账单数据 - 将 student_id=6 的账单更新为赵六(A栋-304)的信息
UPDATE bills 
SET dormitory_no = 'A栋-304' 
WHERE student_id = 6;

-- 2. 修复门禁日志数据 - 将 user_id=6 的门禁记录更新为赵六(A栋-304)的信息
UPDATE access_logs 
SET 
    username = '20210004',
    dormitory_no = 'A栋-304'
WHERE user_id = 6;

-- 3. 为赵六(ID=6)添加正确的门禁记录（模拟最近7天的记录）
INSERT INTO `access_logs` (`user_id`, `username`, `dormitory_no`, `access_type`, `access_time`, `access_result`, `ip_address`, `device_info`, `door_device_id`) VALUES
(6, '20210004', 'A栋-304', 'QR_CODE', '2026-05-09 07:30:15', 'SUCCESS', '192.168.1.150', 'iPhone 15', 'DOOR-A-BUILDING'),
(6, '20210004', 'A栋-304', 'QR_CODE', '2026-05-09 12:15:42', 'SUCCESS', '192.168.1.150', 'iPhone 15', 'DOOR-A-BUILDING'),
(6, '20210004', 'A栋-304', 'PASSWORD', '2026-05-08 18:45:23', 'SUCCESS', '192.168.1.150', 'iPhone 15', 'DOOR-A-BUILDING'),
(6, '20210004', 'A栋-304', 'QR_CODE', '2026-05-08 08:05:33', 'SUCCESS', '192.168.1.150', 'iPhone 15', 'DOOR-A-BUILDING'),
(6, '20210004', 'A栋-304', 'QR_CODE', '2026-05-07 22:30:18', 'SUCCESS', '192.168.1.150', 'iPhone 15', 'DOOR-A-BUILDING'),
(6, '20210004', 'A栋-304', 'CARD', '2026-05-07 07:50:11', 'SUCCESS', '192.168.1.150', '校园卡', 'DOOR-A-BUILDING'),
(6, '20210004', 'A栋-304', 'QR_CODE', '2026-05-06 21:45:37', 'SUCCESS', '192.168.1.150', 'iPhone 15', 'DOOR-A-BUILDING');

-- 4. 检查修复结果
SELECT '=== 赵六(ID=6)的账单 ===' AS info;
SELECT id, student_id, dormitory_no, period, total_amount, pay_status FROM bills WHERE student_id = 6 ORDER BY period DESC;

SELECT '=== 赵六(ID=6)的门禁记录 ===' AS info;
SELECT id, user_id, username, dormitory_no, access_type, access_time, access_result FROM access_logs WHERE user_id = 6 ORDER BY access_time DESC;

SELECT '修复完成！' AS message;
