-- 违章记录模拟数据插入脚本
-- 为智慧公寓系统生成测试数据

USE smart_dormitory;

-- 清空现有违章记录（可选）
-- TRUNCATE TABLE violation_log;

-- 插入违章记录模拟数据
-- violation_type: HIGH_POWER(大功率电器), SMOKING(吸烟), NOISE(噪音), PET(宠物), OTHER(其他)
-- status: PENDING(待处理), CONFIRMED(已确认), FALSE_ALARM(误报)

INSERT INTO `violation_log` (`student_id`, `dormitory_no`, `violation_type`, `description`, `power_value`, `threshold`, `status`, `handler_id`, `handle_time`, `create_time`) VALUES
-- 大功率电器违章
(2, 'A栋-301', 'HIGH_POWER', '检测到使用大功率电器，功率超过限定值', 2500.00, 2000.00, 'PENDING', NULL, NULL, DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(3, 'A栋-302', 'HIGH_POWER', '宿舍内使用电磁炉，功率超标', 3200.00, 2000.00, 'CONFIRMED', 1, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY)),
(5, 'A栋-303', 'HIGH_POWER', '违规使用电热水壶', 1800.00, 2000.00, 'FALSE_ALARM', 1, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY)),
(6, 'A栋-304', 'HIGH_POWER', '检测到多个大功率电器同时使用', 4500.00, 2000.00, 'PENDING', NULL, NULL, DATE_SUB(NOW(), INTERVAL 30 MINUTE)),
(7, 'B栋-201', 'HIGH_POWER', '使用电热毯，功率超标', 2100.00, 2000.00, 'CONFIRMED', 1, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 6 DAY)),

-- 吸烟违章
(8, 'B栋-202', 'SMOKING', '宿舍内检测到烟雾，疑似吸烟', NULL, NULL, 'PENDING', NULL, NULL, DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(9, 'B栋-203', 'SMOKING', '走廊烟雾报警器触发，确认为吸烟', NULL, NULL, 'CONFIRMED', 1, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY)),
(10, 'B栋-204', 'SMOKING', '宿舍阳台发现烟头', NULL, NULL, 'PENDING', NULL, NULL, NOW()),

-- 噪音违章
(2, 'A栋-301', 'NOISE', '深夜噪音超标，影响他人休息', NULL, NULL, 'CONFIRMED', 1, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY)),
(3, 'A栋-302', 'NOISE', '宿舍内大声喧哗，音量超标', NULL, NULL, 'PENDING', NULL, NULL, DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(5, 'A栋-303', 'NOISE', '夜间播放音乐声音过大', NULL, NULL, 'FALSE_ALARM', 1, DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY)),

-- 宠物违章
(6, 'A栋-304', 'PET', '宿舍内饲养宠物（猫）', NULL, NULL, 'CONFIRMED', 1, DATE_SUB(NOW(), INTERVAL 6 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY)),
(7, 'B栋-201', 'PET', '发现宿舍养宠物（狗）', NULL, NULL, 'PENDING', NULL, NULL, DATE_SUB(NOW(), INTERVAL 5 HOUR)),

-- 其他违章
(8, 'B栋-202', 'OTHER', '宿舍卫生检查不合格', NULL, NULL, 'CONFIRMED', 1, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY)),
(9, 'B栋-203', 'OTHER', '违规使用明火（蜡烛）', NULL, NULL, 'PENDING', NULL, NULL, DATE_SUB(NOW(), INTERVAL 8 HOUR)),
(10, 'B栋-204', 'OTHER', '宿舍内堆放易燃物品', NULL, NULL, 'CONFIRMED', 1, DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 8 DAY)),

-- 最近24小时内的违章记录（用于测试实时显示）
(2, 'A栋-301', 'HIGH_POWER', '检测到电暖器使用', 2300.00, 2000.00, 'PENDING', NULL, NULL, DATE_SUB(NOW(), INTERVAL 15 MINUTE)),
(3, 'A栋-302', 'SMOKING', '宿舍内吸烟被举报', NULL, NULL, 'PENDING', NULL, NULL, DATE_SUB(NOW(), INTERVAL 45 MINUTE)),
(5, 'A栋-303', 'NOISE', '凌晨时段大声吵闹', NULL, NULL, 'PENDING', NULL, NULL, DATE_SUB(NOW(), INTERVAL 20 MINUTE));

-- 查询插入结果
SELECT 
    v.id,
    v.student_id,
    u.username AS student_username,
    u.name AS student_name,
    v.dormitory_no,
    CASE v.violation_type
        WHEN 'HIGH_POWER' THEN '大功率电器'
        WHEN 'SMOKING' THEN '吸烟'
        WHEN 'NOISE' THEN '噪音'
        WHEN 'PET' THEN '宠物'
        WHEN 'OTHER' THEN '其他'
    END AS violation_type_name,
    v.power_value,
    v.threshold,
    CASE v.status
        WHEN 'PENDING' THEN '待处理'
        WHEN 'CONFIRMED' THEN '已确认'
        WHEN 'FALSE_ALARM' THEN '误报'
    END AS status_name,
    v.create_time
FROM violation_log v
LEFT JOIN users u ON v.student_id = u.id
ORDER BY v.create_time DESC;
