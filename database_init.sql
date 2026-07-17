-- 攀枝花学院智慧公寓数据库初始化脚本
-- 数据库: smart_dormitory

-- 禁用外键检查（避免删除表时的外键约束问题）
SET FOREIGN_KEY_CHECKS = 0;

-- 创建数据库
CREATE DATABASE IF NOT EXISTS smart_dormitory DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE smart_dormitory;

-- 1. 用户表 (users)
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
  `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
  `username` VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名(学号/工号)',
  `password` VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
  `name` VARCHAR(50) NOT NULL COMMENT '真实姓名',
  `phone` VARCHAR(20) NOT NULL COMMENT '手机号',
  `id_card` VARCHAR(20) NOT NULL COMMENT '身份证号',
  `role` ENUM('STUDENT', 'REPAIR', 'ADMIN') NOT NULL COMMENT '角色',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
  `dormitory_no` VARCHAR(50) DEFAULT NULL COMMENT '宿舍号',
  `department` VARCHAR(100) DEFAULT NULL COMMENT '所属部门(维修人员)',
  `status` TINYINT DEFAULT 1 COMMENT '状态(0-禁用,1-正常)',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX `idx_username` (`username`),
  INDEX `idx_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 报修单表 (repair_orders)
DROP TABLE IF EXISTS `repair_orders`;
CREATE TABLE `repair_orders` (
  `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '报修单ID',
  `student_id` INT NOT NULL COMMENT '学生ID',
  `student_name` VARCHAR(50) NOT NULL COMMENT '学生姓名',
  `dormitory_no` VARCHAR(50) NOT NULL COMMENT '宿舍号',
  `contact_phone` VARCHAR(20) NOT NULL COMMENT '联系电话',
  `category` ENUM('ELECTRICITY', 'WATER', 'FURNITURE', 'DOOR_WINDOW', 'NETWORK', 'OTHER') NOT NULL COMMENT '报修类别',
  `description` TEXT NOT NULL COMMENT '问题描述',
  `images` TEXT DEFAULT NULL COMMENT '图片URL列表(逗号分隔)',
  `status` ENUM('PENDING', 'ASSIGNED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING' COMMENT '状态',
  `assigned_repairman_id` INT DEFAULT NULL COMMENT '指派的维修人员ID',
  `assigned_repairman_name` VARCHAR(50) DEFAULT NULL COMMENT '维修人员姓名',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `complete_time` DATETIME DEFAULT NULL COMMENT '完成时间',
  `rating` TINYINT DEFAULT NULL COMMENT '评分(1-5)',
  `feedback` TEXT DEFAULT NULL COMMENT '评价反馈',
  `cancel_reason` TEXT DEFAULT NULL COMMENT '取消原因',
  INDEX `idx_student_id` (`student_id`),
  INDEX `idx_status` (`status`),
  INDEX `idx_repairman_id` (`assigned_repairman_id`),
  INDEX `idx_create_time` (`create_time`),
  FOREIGN KEY (`student_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`assigned_repairman_id`) REFERENCES `users`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报修单表';

-- 3. 门禁日志表 (access_logs)
DROP TABLE IF EXISTS `access_logs`;
CREATE TABLE `access_logs` (
  `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
  `user_id` INT NOT NULL COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `dormitory_no` VARCHAR(50) NOT NULL COMMENT '宿舍号',
  `access_type` ENUM('QR_CODE', 'PASSWORD', 'CARD') NOT NULL COMMENT '开门方式',
  `access_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '开门时间',
  `access_result` ENUM('SUCCESS', 'FAILED') NOT NULL COMMENT '结果',
  `door_device_id` VARCHAR(50) DEFAULT NULL COMMENT '门禁设备ID',
  `visitor_name` VARCHAR(50) DEFAULT NULL COMMENT '访客姓名',
  `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
  `device_info` VARCHAR(255) DEFAULT NULL COMMENT '设备信息',
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_access_time` (`access_time`),
  INDEX `idx_door_device_id` (`door_device_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门禁日志表';

-- 4. 系统配置表 (system_config)
DROP TABLE IF EXISTS `system_config`;
CREATE TABLE `system_config` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `config_key` VARCHAR(100) UNIQUE NOT NULL COMMENT '配置键',
  `config_value` TEXT NOT NULL COMMENT '配置值',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '描述',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 5. 违章日志表 (violation_log)
DROP TABLE IF EXISTS `violation_log`;
CREATE TABLE `violation_log` (
  `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '违章ID',
  `student_id` INT NOT NULL COMMENT '学生ID',
  `dormitory_no` VARCHAR(50) NOT NULL COMMENT '宿舍号',
  `violation_type` ENUM('HIGH_POWER', 'SMOKING', 'NOISE', 'PET', 'OTHER') NOT NULL COMMENT '违章类型',
  `description` TEXT NOT NULL COMMENT '违章描述',
  `power_value` DECIMAL(10,2) DEFAULT NULL COMMENT '功率值(W)',
  `threshold` DECIMAL(10,2) DEFAULT NULL COMMENT '阈值(W)',
  `status` ENUM('PENDING', 'CONFIRMED', 'FALSE_ALARM') DEFAULT 'PENDING' COMMENT '状态',
  `handler_id` INT DEFAULT NULL COMMENT '处理人ID',
  `handle_time` DATETIME DEFAULT NULL COMMENT '处理时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX `idx_student_id` (`student_id`),
  INDEX `idx_status` (`status`),
  INDEX `idx_create_time` (`create_time`),
  FOREIGN KEY (`student_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`handler_id`) REFERENCES `users`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='违章日志表';

-- 6. 水电账单表 (bills)
DROP TABLE IF EXISTS `bills`;
CREATE TABLE `bills` (
  `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '账单ID',
  `student_id` INT NOT NULL COMMENT '学生ID',
  `dormitory_no` VARCHAR(50) NOT NULL COMMENT '宿舍号',
  `period` VARCHAR(7) NOT NULL COMMENT '账期 YYYY-MM',
  `water_usage` DECIMAL(10,2) DEFAULT 0 COMMENT '用水量(吨)',
  `elec_usage` DECIMAL(10,2) DEFAULT 0 COMMENT '用电量(度)',
  `public_share_water` DECIMAL(10,2) DEFAULT 0 COMMENT '公摊水费',
  `public_share_elec` DECIMAL(10,2) DEFAULT 0 COMMENT '公摊电费',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT '总金额',
  `pay_status` TINYINT DEFAULT 0 COMMENT '0-待缴,1-已缴,2-逾期',
  `due_date` DATE NOT NULL COMMENT '截止日期',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `pay_time` DATETIME DEFAULT NULL COMMENT '缴费时间',
  INDEX `idx_student_id` (`student_id`),
  INDEX `idx_period` (`period`),
  INDEX `idx_pay_status` (`pay_status`),
  INDEX `idx_due_date` (`due_date`),
  FOREIGN KEY (`student_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='水电账单表';

-- 7. 缴费记录表 (payment_records)
DROP TABLE IF EXISTS `payment_records`;
CREATE TABLE `payment_records` (
  `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '缴费记录ID',
  `bill_id` INT NOT NULL COMMENT '账单ID',
  `student_id` INT NOT NULL COMMENT '学生ID',
  `amount` DECIMAL(10,2) NOT NULL COMMENT '缴费金额',
  `pay_method` ENUM('WECHAT', 'ALIPAY', 'CARD') NOT NULL COMMENT '支付方式',
  `transaction_no` VARCHAR(100) DEFAULT NULL COMMENT '交易流水号',
  `pay_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '缴费时间',
  `status` TINYINT DEFAULT 1 COMMENT '状态(0-失败,1-成功)',
  INDEX `idx_bill_id` (`bill_id`),
  INDEX `idx_student_id` (`student_id`),
  INDEX `idx_pay_time` (`pay_time`),
  FOREIGN KEY (`bill_id`) REFERENCES `bills`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`student_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='缴费记录表';

-- 8. 信用积分主表 (credit_scores)
DROP TABLE IF EXISTS `credit_scores`;
CREATE TABLE `credit_scores` (
  `student_id` INT PRIMARY KEY COMMENT '学生ID',
  `score` INT DEFAULT 100 COMMENT '当前积分',
  `level` VARCHAR(20) DEFAULT 'A' COMMENT '等级(A/B/C/D)',
  `limit_status` TINYINT DEFAULT 0 COMMENT '0-正常,1-受限',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX `idx_score` (`score`),
  FOREIGN KEY (`student_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='信用积分主表';

-- 9. 积分变更日志 (credit_log)
DROP TABLE IF EXISTS `credit_log`;
CREATE TABLE `credit_log` (
  `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
  `student_id` INT NOT NULL COMMENT '学生ID',
  `change_type` ENUM('VIOLATION', 'REWARD', 'PAYMENT', 'REPAIR', 'OTHER') NOT NULL COMMENT '变更类型',
  `change_value` INT NOT NULL COMMENT '变更值(正数增加,负数减少)',
  `before_score` INT NOT NULL COMMENT '变更前积分',
  `after_score` INT NOT NULL COMMENT '变更后积分',
  `reason` TEXT DEFAULT NULL COMMENT '变更原因',
  `operator_id` INT DEFAULT NULL COMMENT '操作人ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX `idx_student_id` (`student_id`),
  INDEX `idx_create_time` (`create_time`),
  FOREIGN KEY (`student_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分变更日志';

-- 10. 公告表 (announcements)
DROP TABLE IF EXISTS `announcements`;
CREATE TABLE `announcements` (
  `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '公告ID',
  `title` VARCHAR(200) NOT NULL COMMENT '标题',
  `content` TEXT NOT NULL COMMENT '内容',
  `range_type` TINYINT DEFAULT 1 COMMENT '1-全校,2-楼栋,3-年级',
  `building_ids` VARCHAR(500) DEFAULT NULL COMMENT '楼栋ID列表(逗号分隔)',
  `publisher` VARCHAR(50) NOT NULL COMMENT '发布人',
  `status` TINYINT DEFAULT 0 COMMENT '0-草稿,1-已发布,2-下架',
  `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `total_count` INT DEFAULT 0 COMMENT '总人数',
  `read_count` INT DEFAULT 0 COMMENT '已读人数',
  INDEX `idx_status` (`status`),
  INDEX `idx_publish_time` (`publish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- 11. 公告阅读记录 (announcement_reads)
DROP TABLE IF EXISTS `announcement_reads`;
CREATE TABLE `announcement_reads` (
  `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '阅读记录ID',
  `announcement_id` INT NOT NULL COMMENT '公告ID',
  `student_id` INT NOT NULL COMMENT '学生ID',
  `read_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '阅读时间',
  UNIQUE KEY `uk_announcement_student` (`announcement_id`, `student_id`),
  INDEX `idx_student_id` (`student_id`),
  FOREIGN KEY (`announcement_id`) REFERENCES `announcements`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`student_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告阅读记录';

-- 12. 设备台账表 (devices)
DROP TABLE IF EXISTS `devices`;
CREATE TABLE `devices` (
  `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '设备ID',
  `device_id` VARCHAR(50) UNIQUE NOT NULL COMMENT '设备编号',
  `device_name` VARCHAR(100) NOT NULL COMMENT '设备名称',
  `device_type` ENUM('METER', 'DOOR', 'SENSOR', 'GATEWAY') NOT NULL COMMENT '设备类型',
  `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
  `location` VARCHAR(200) DEFAULT NULL COMMENT '安装位置',
  `status` TINYINT DEFAULT 0 COMMENT '0-离线,1-在线',
  `last_active_time` DATETIME DEFAULT NULL COMMENT '最后活跃时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX `idx_device_id` (`device_id`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备台账表';

-- 13. 设备遥测数据 (device_telemetry)
DROP TABLE IF EXISTS `device_telemetry`;
CREATE TABLE `device_telemetry` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '遥测ID',
  `device_id` VARCHAR(50) NOT NULL COMMENT '设备编号',
  `metric_name` VARCHAR(50) NOT NULL COMMENT '指标名称',
  `metric_value` DECIMAL(15,4) NOT NULL COMMENT '指标值',
  `unit` VARCHAR(20) DEFAULT NULL COMMENT '单位',
  `timestamp` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '时间戳',
  INDEX `idx_device_id` (`device_id`),
  INDEX `idx_timestamp` (`timestamp`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备遥测数据';

-- 14. 指令下发记录 (device_command_log)
DROP TABLE IF EXISTS `device_command_log`;
CREATE TABLE `device_command_log` (
  `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '指令ID',
  `device_id` VARCHAR(50) NOT NULL COMMENT '设备编号',
  `command_type` VARCHAR(50) NOT NULL COMMENT '指令类型',
  `command_params` TEXT DEFAULT NULL COMMENT '指令参数(JSON)',
  `status` ENUM('PENDING', 'SUCCESS', 'FAILED') DEFAULT 'PENDING' COMMENT '状态',
  `result_message` TEXT DEFAULT NULL COMMENT '结果消息',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `execute_time` DATETIME DEFAULT NULL COMMENT '执行时间',
  INDEX `idx_device_id` (`device_id`),
  INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='指令下发记录';

-- 15. 访客预约表 (visitor_appointments)
DROP TABLE IF EXISTS `visitor_appointments`;
CREATE TABLE `visitor_appointments` (
  `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '预约ID',
  `student_id` INT NOT NULL COMMENT '学生ID',
  `student_name` VARCHAR(50) NOT NULL COMMENT '学生姓名',
  `dormitory_no` VARCHAR(50) NOT NULL COMMENT '宿舍号',
  `visitor_name` VARCHAR(50) NOT NULL COMMENT '访客姓名',
  `visitor_id_card` VARCHAR(100) NOT NULL COMMENT '访客身份证号(AES加密)',
  `visitor_phone` VARCHAR(20) DEFAULT NULL COMMENT '访客电话',
  `visit_start_time` DATETIME NOT NULL COMMENT '到访开始时间',
  `visit_end_time` DATETIME NOT NULL COMMENT '到访结束时间',
  `qrcode_token` VARCHAR(255) UNIQUE NOT NULL COMMENT '二维码Token(带签名)',
  `status` ENUM('PENDING', 'APPROVED', 'REJECTED', 'EXPIRED', 'USED') DEFAULT 'PENDING' COMMENT '状态',
  `approval_remark` TEXT DEFAULT NULL COMMENT '审批备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX `idx_student_id` (`student_id`),
  INDEX `idx_status` (`status`),
  INDEX `idx_qrcode_token` (`qrcode_token`),
  INDEX `idx_visit_time` (`visit_start_time`, `visit_end_time`),
  FOREIGN KEY (`student_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='访客预约表';

-- 16. 审计日志表 (audit_logs)
DROP TABLE IF EXISTS `audit_logs`;
CREATE TABLE `audit_logs` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
  `user_id` INT DEFAULT NULL COMMENT '用户ID',
  `username` VARCHAR(50) DEFAULT NULL COMMENT '用户名',
  `operation` VARCHAR(100) NOT NULL COMMENT '操作类型',
  `module` VARCHAR(50) NOT NULL COMMENT '模块名称',
  `method` VARCHAR(10) DEFAULT NULL COMMENT 'HTTP方法',
  `url` VARCHAR(500) NOT NULL COMMENT '请求URL',
  `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
  `user_agent` VARCHAR(500) DEFAULT NULL COMMENT '用户代理',
  `request_params` TEXT DEFAULT NULL COMMENT '请求参数',
  `response_status` INT DEFAULT NULL COMMENT '响应状态码',
  `execution_time` INT DEFAULT NULL COMMENT '执行时间(ms)',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_username` (`username`),
  INDEX `idx_operation` (`operation`),
  INDEX `idx_module` (`module`),
  INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审计日志表';

-- 删除重复的 ALTER TABLE 语句（字段已在表创建时包含）

-- 插入初始数据

-- 恢复外键检查
SET FOREIGN_KEY_CHECKS = 1;

-- 默认管理员账号 (密码: admin123, BCrypt加密后)
INSERT INTO `users` (`username`, `password`, `name`, `phone`, `id_card`, `role`, `status`) 
VALUES ('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '系统管理员', '13800000000', '510402200001010001', 'ADMIN', 1);

-- 测试学生账号 (密码: student123, BCrypt加密后)
INSERT INTO `users` (`username`, `password`, `name`, `phone`, `id_card`, `role`, `dormitory_no`, `status`) 
VALUES ('20210001', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '张三', '13800138000', '510402200101010001', 'STUDENT', 'A栋-301', 1);

INSERT INTO `users` (`username`, `password`, `name`, `phone`, `id_card`, `role`, `dormitory_no`, `status`) 
VALUES ('20210002', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '李四', '13800138001', '510402200101010002', 'STUDENT', 'A栋-302', 1);

-- 测试维修人员账号 (密码: repair123, BCrypt加密后)
INSERT INTO `users` (`username`, `password`, `name`, `phone`, `id_card`, `role`, `department`, `status`) 
VALUES ('repair001', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '王师傅', '13900139000', '510402199001010001', 'REPAIR', '后勤维修部', 1);

INSERT INTO `users` (`username`, `password`, `name`, `phone`, `id_card`, `role`, `department`, `status`) 
VALUES ('repair002', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '李师傅', '13900139001', '51040219900101010002', 'REPAIR', '后勤维修部', 1);

-- 测试宿管账号 (密码: dorm123, BCrypt加密后)
INSERT INTO `users` (`username`, `password`, `name`, `phone`, `id_card`, `role`, `department`, `status`) 
VALUES ('dorm001', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '张宿管', '13700137000', '510402198501010001', 'ADMIN', '学生公寓管理部', 1);

-- 系统配置初始数据
INSERT INTO `system_config` (`config_key`, `config_value`, `description`) VALUES
('jwt_access_expire', '7200', 'JWT Access Token过期时间(秒)'),
('jwt_refresh_expire', '604800', 'JWT Refresh Token过期时间(秒)'),
('login_max_attempts', '5', '登录最大尝试次数'),
('login_lock_duration', '600', '登录锁定时间(秒)'),
('nonce_expire', '300', 'Nonce有效期(秒)'),
('qrcode_expire_seconds', '300', '二维码过期时间(秒)'),
('max_upload_size', '5242880', '最大上传文件大小(字节)'),
('allowed_image_types', 'jpg,jpeg,png,gif', '允许的图片类型'),
('violation_power_threshold', '1000', '违章功率阈值(W)'),
('credit_low_threshold', '60', '信用积分低分阈值'),
('bill_overdue_days', '7', '账单逾期天数');

-- 初始化信用积分
INSERT INTO `credit_scores` (`student_id`, `score`, `level`, `limit_status`) VALUES
(1, 100, 'A', 0),
(2, 100, 'A', 0);

-- 插入测试设备数据
INSERT INTO `devices` (`device_id`, `device_name`, `device_type`, `ip_address`, `location`, `status`) VALUES
('METER-A301', 'A栋301水电表', 'METER', '192.168.1.101', 'A栋-301', 1),
('METER-A302', 'A栋302水电表', 'METER', '192.168.1.102', 'A栋-302', 1),
('DOOR-A-BUILDING', 'A栋大门门禁', 'DOOR', '192.168.1.201', 'A栋入口', 1),
('SENSOR-A301', 'A栋301烟雾传感器', 'SENSOR', '192.168.1.301', 'A栋-301', 1);
