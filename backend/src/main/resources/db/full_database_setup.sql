-- ==========================================
-- 社区热力管理系统数据库完整设置文件
-- 包含所有表结构定义和初始化数据
-- ==========================================
-- 使用说明：
-- 1. 在 MySQL 中运行此脚本即可创建完整的数据库和表结构
-- 2. 仅需执行一次，数据会永久保存在数据库中
-- 3. 此脚本为唯一的数据库初始化文件，包含所有表结构和完整测试数据
-- ==========================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS comm_heat_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE comm_heat_db;

-- 用户表 (系统账户)
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `username` VARCHAR(100) NOT NULL UNIQUE,
  `password` VARCHAR(255) NOT NULL,
  `role` VARCHAR(50) NOT NULL,
  `phone` VARCHAR(50),
  `id_card` VARCHAR(64),
  `active` TINYINT(1) DEFAULT 0,
  `email_verified` TINYINT(1) DEFAULT 0,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `last_login_at` TIMESTAMP NULL DEFAULT NULL,
  `real_name` VARCHAR(100),
  `address` VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 居民基本信息表
CREATE TABLE IF NOT EXISTS `resident` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `name` VARCHAR(100) NOT NULL,
  `gender` VARCHAR(20),
  `age` INT,
  `id_card` VARCHAR(64) UNIQUE,
  `phone` VARCHAR(50),
  `address` VARCHAR(255),
  `past_history` TEXT,
  `allergy_history` TEXT,
  `status` VARCHAR(32) DEFAULT 'NORMAL',
  `status_updated_at` TIMESTAMP NULL DEFAULT NULL,
  `status_reason` VARCHAR(500),
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 居民信息修改历史记录表
CREATE TABLE IF NOT EXISTS `resident_history` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `resident_id` BIGINT NOT NULL,
  `changed_by` VARCHAR(100),
  `change_summary` TEXT,
  `proposed_data` JSON,
  `status` VARCHAR(32) DEFAULT 'PENDING',
  `approved_by` VARCHAR(100),
  `approved_at` TIMESTAMP NULL DEFAULT NULL,
  `changed_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT `fk_resident_history_resident` FOREIGN KEY (`resident_id`) REFERENCES `resident` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 健康报告表
CREATE TABLE IF NOT EXISTS `health_report` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `resident_id` BIGINT NOT NULL COMMENT '关联user表的用户ID',
  `title` VARCHAR(255),
  `content` TEXT,
  `report_type` VARCHAR(50) DEFAULT 'GENERAL',
  `generated_by` VARCHAR(100),
  `generated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `viewed` TINYINT(1) DEFAULT 0,
  `viewed_at` TIMESTAMP NULL DEFAULT NULL,
  `viewed_by` VARCHAR(100),
  `archived` TINYINT(1) DEFAULT 0,
  `archived_at` TIMESTAMP NULL DEFAULT NULL,
  `archived_by` VARCHAR(100),
  CONSTRAINT `fk_health_report_user` FOREIGN KEY (`resident_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 数据归档操作记录表
CREATE TABLE IF NOT EXISTS `data_archive` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `table_name` VARCHAR(128),
  `record_id` BIGINT,
  `action` VARCHAR(32),
  `performed_by` VARCHAR(128),
  `performed_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `notes` TEXT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 证明文件上传表
CREATE TABLE IF NOT EXISTS `proof_document` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `resident_id` BIGINT NOT NULL,
  `filename` VARCHAR(255),
  `path` VARCHAR(1024),
  `uploaded_by` VARCHAR(128),
  `status` VARCHAR(32) DEFAULT 'PENDING',
  `uploaded_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT `fk_proof_resident` FOREIGN KEY (`resident_id`) REFERENCES `resident` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 健康通知/公告表
CREATE TABLE IF NOT EXISTS `health_notification` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `title` VARCHAR(255) NOT NULL,
  `content` TEXT,
  `event_time` DATETIME,
  `location` VARCHAR(255),
  `publisher` VARCHAR(100),
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `target_audience` VARCHAR(255),
  `is_top` TINYINT(1) DEFAULT 0,
  `is_revoked` TINYINT(1) DEFAULT 0,
  `revoked_at` TIMESTAMP NULL DEFAULT NULL,
  `revoked_by` VARCHAR(100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 健康数据归档表
CREATE TABLE IF NOT EXISTS `health_data_archive` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `table_name` VARCHAR(128) NOT NULL,
  `record_id` BIGINT,
  `action` VARCHAR(32) NOT NULL, -- ARCHIVE or REJECT
  `performed_by` VARCHAR(128),
  `performed_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `reason` TEXT,
  `original_data` JSON
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 验证码表
CREATE TABLE IF NOT EXISTS `verification_code` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `phone` VARCHAR(20) NOT NULL,
  `code` VARCHAR(10) NOT NULL,
  `expiry_time` DATETIME NOT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `used` TINYINT(1) DEFAULT 0,
  INDEX `idx_phone_used` (`phone`, `used`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==========================================
-- 清空表数据
-- ==========================================

-- 临时禁用外键检查
SET FOREIGN_KEY_CHECKS = 0;

-- 清空所有表数据（除用户表外的其他表保持原有数据）
TRUNCATE TABLE `user`;
TRUNCATE TABLE `resident_history`;
TRUNCATE TABLE `health_report`;
TRUNCATE TABLE `proof_document`;
TRUNCATE TABLE `health_notification`;
TRUNCATE TABLE `data_archive`;
TRUNCATE TABLE `health_data_archive`;
TRUNCATE TABLE `verification_code`;
TRUNCATE TABLE `resident`;

-- 重新启用外键检查
SET FOREIGN_KEY_CHECKS = 1;

-- ==========================================
-- 插入初始化数据
-- ==========================================

-- 插入用户数据（使用密码password123的BCrypt哈希值，所有用户密码都为password123）
INSERT INTO `user` (`username`, `password`, `role`, `phone`, `id_card`, `active`, `email_verified`, `real_name`, `address`) VALUES
('admin', '$2a$10$ITxDlNWftyhoJPHMiypkde2yd6TfGl6GXynkGXIX8/oBY44Y5BUQi', 'ROLE_SUPER_ADMIN', '13800138001', '110101199001011234', 1, 1, '系统管理员', '北京市朝阳区'),
('user001', '$2a$10$ITxDlNWftyhoJPHMiypkde2yd6TfGl6GXynkGXIX8/oBY44Y5BUQi', 'ROLE_ADMIN', '13800138002', '110101199001011235', 1, 1, '普通管理员', '北京市海淀区'),
('resident001', '$2a$10$ITxDlNWftyhoJPHMiypkde2yd6TfGl6GXynkGXIX8/oBY44Y5BUQi', 'ROLE_RESIDENT', '13800138003', '110101199001011236', 1, 1, '张三', '北京市东城区'),
('resident002', '$2a$10$ITxDlNWftyhoJPHMiypkde2yd6TfGl6GXynkGXIX8/oBY44Y5BUQi', 'ROLE_RESIDENT', '13800138004', '110101199001011237', 1, 1, '李四', '北京市西城区'),
('resident003', '$2a$10$ITxDlNWftyhoJPHMiypkde2yd6TfGl6GXynkGXIX8/oBY44Y5BUQi', 'ROLE_RESIDENT', '13800138005', '110101199001011238', 1, 1, '王五', '北京市丰台区');

-- 插入居民数据（确保id_card与user表对应，方便普通用户关联）
INSERT INTO `resident` (`name`, `gender`, `age`, `id_card`, `phone`, `address`, `past_history`, `allergy_history`, `status`, `status_reason`) VALUES
('张三', '男', 35, '110101199001011236', '13800138003', '北京市东城区建国路1号', '高血压', '青霉素过敏', 'NORMAL', NULL),
('李四', '女', 28, '110101199001011237', '13800138004', '北京市西城区中关村大街2号', '糖尿病', '无', 'NORMAL', NULL),
('王五', '男', 42, '110101199001011238', '13800138005', '北京市丰台区西单北大街3号', '心脏病', '磺胺过敏', 'NORMAL', NULL),
('赵六', '女', 31, '110101199204044567', '13800138006', '北京市东城区王府井大街4号', '无', '海鲜过敏', 'NORMAL', NULL),
('钱七', '男', 55, '110101196805055678', '13800138007', '北京市丰台区丰台北路5号', '高血压,糖尿病', '无', 'NORMAL', NULL),
('孙八', '女', 39, '110101198406066789', '13800138008', '北京市石景山区石景山路6号', '胃病', '青霉素过敏', 'NORMAL', NULL),
('周九', '男', 41, '110101198207077890', '13800138009', '北京市通州区通惠南路7号', '胃病', '无', 'NORMAL', NULL),
('吴十', '女', 38, '110101198508088901', '13800138010', '北京市昌平区回龙观大街8号', '高血压', '无', 'NORMAL', NULL),
('李明', '男', 65, '110101196001011235', '13800138011', '北京市朝阳区建国路9号', '2015年患过高血压', '青霉素过敏', 'NORMAL', NULL),
('王芳', '女', 72, '110101195301015679', '13800138012', '北京市朝阳区建国路10号', '2010年患过糖尿病', '海鲜过敏', 'NORMAL', NULL);

-- 插入居民历史记录
INSERT INTO `resident_history` (`resident_id`, `changed_by`, `change_summary`, `proposed_data`, `status`, `approved_by`, `approved_at`) VALUES
(1, 'admin', '更新联系方式', '{"phone": "13800138001", "address": "北京市朝阳区建国路1号"}', 'APPROVED', 'admin', NOW()),
(2, 'admin', '更新过敏史', '{"allergy_history": "无"}', 'APPROVED', 'admin', NOW()),
(3, 'user001', '添加病史记录', '{"past_history": "心脏病"}', 'APPROVED', 'admin', NOW()),
(4, 'user001', '更新地址信息', '{"address": "北京市东城区王府井大街4号"}', 'APPROVED', 'admin', NOW()),
(5, 'admin', '更新电话号码', '{"phone": "13800138005"}', 'APPROVED', 'admin', NOW()),
(6, 'admin', '添加备注信息', '{"address": "北京市石景山区石景山路6号"}', 'APPROVED', 'admin', NOW()),
(7, 'user001', '更新年龄信息', '{"age": 41}', 'APPROVED', 'admin', NOW()),
(8, 'user001', '更新医疗记录', '{"past_history": "高血压"}', 'APPROVED', 'admin', NOW()),
(9, 'admin', '更新电话号码', '{"phone": "13800138001"}', 'APPROVED', 'user001', NOW()),
(10, 'user001', '补充个人信息', '{"past_history": "2010年患过糖尿病"}', 'APPROVED', 'admin', NOW());

-- 插入健康报告（resident_id现在对应user表的ID）
-- 根据初始化数据: user表中 resident001(id=3), resident002(id=4), resident003(id=5)
INSERT INTO `health_report` (`resident_id`, `title`, `content`, `report_type`, `generated_by`, `viewed`, `viewed_by`, `archived`) VALUES
(3, '年度体检报告 - 2024', '体检结果：血压偏高，建议定期监测血压，注意饮食和休息。', 'GENERAL', 'admin', 1, 'user001', 0),
(4, '年度体检报告 - 2024', '体检结果：血糖偏高，建议控制饮食，定期检查。', 'GENERAL', 'admin', 1, 'admin', 0),
(5, '年度体检报告 - 2024', '体检结果：心脏功能检查正常，继续服药控制。', 'GENERAL', 'admin', 1, 'user001', 0),
(3, '12月健康检查报告', '体检结果：发现轻微贫血，建议补充铁质。', 'GENERAL', 'user001', 0, NULL, 0),
(4, '年度体检报告 - 2024', '体检结果：血脂偏高，建议控制饮食，适当运动。', 'GENERAL', 'admin', 1, 'user001', 1),
(5, '年度体检报告 - 2024', '体检结果：各项指标基本正常，继续保持。', 'GENERAL', 'user001', 1, 'admin', 0),
(3, '2025年12月健康检查报告', '血压正常，血糖略高，建议控制饮食', 'GENERAL', 'admin', 1, 'user001', 0),
(4, '12月月度健康评估', '整体状况良好，继续保持健康生活习惯', 'MONTHLY', 'user001', 1, 'admin', 0);

-- 插入证明文件
INSERT INTO `proof_document` (`resident_id`, `filename`, `path`, `uploaded_by`, `status`) VALUES
(1, '身份证正面.jpg', '/uploads/residents/1/id_front.jpg', 'admin', 'APPROVED'),
(2, '身份证反面.jpg', '/uploads/residents/2/id_back.jpg', 'user001', 'APPROVED'),
(3, '户口簿.pdf', '/uploads/residents/3/household_register.pdf', 'admin', 'PENDING'),
(4, '驾驶证.jpg', '/uploads/residents/4/driving_license.jpg', 'user001', 'REJECTED'),
(5, '护照.jpg', '/uploads/residents/5/passport.jpg', 'admin', 'APPROVED'),
(6, '老年证.jpg', '/uploads/residents/6/senior_id.jpg', 'user001', 'APPROVED'),
(7, '身份证正面.jpg', '/uploads/residents/7/id_front.jpg', 'admin', 'PENDING'),
(8, '居住证.pdf', '/uploads/residents/8/residence_permit.pdf', 'user001', 'APPROVED'),
(9, '身份证正面.jpg', '/uploads/residents/9/id_front.jpg', 'admin', 'APPROVED'),
(10, '身份证反面.jpg', '/uploads/residents/10/id_back.jpg', 'user001', 'APPROVED');

-- 插入健康通知
INSERT INTO `health_notification` (`title`, `content`, `event_time`, `location`, `publisher`, `target_audience`, `is_top`, `is_revoked`) VALUES
('冬季流感预防提示', '进入冬季，请做好流感预防工作，勤洗手，避免聚集', '2025-12-25 09:00:00', '社区活动中心', 'admin', '全体居民', 1, 0),
('健康讲座通知', '12月26日上午10点举办健康生活讲座，欢迎报名参加', '2025-12-26 10:00:00', '社区卫生站', 'user001', '65岁以上居民', 0, 0),
('血压检测活动', '每周二、四上午提供免费血压检测，欢迎来测', '2025-12-25 08:00:00', '社区卫生站', 'admin', '全体居民', 0, 0),
('新冠疫苗接种通知', '12月底进行新冠疫苗加强针接种，请按时来接种', '2025-12-28 09:00:00', '社区卫生站', 'user001', '全体居民', 1, 0),
('糖尿病患者健康讲座', '特邀专家讲解糖尿病防控知识，13:30开始', '2025-12-27 13:30:00', '社区活动中心', 'admin', '糖尿病患者及家属', 0, 0),
('冬季防跌倒安全提示', '冬季路滑，老年人出行请注意安全', '2025-12-25 08:00:00', '全社区', 'user001', '老年居民', 0, 0),
('体检预约通知', '2026年1月开始进行年度体检，请提前预约', '2025-12-30 10:00:00', '社区卫生站', 'admin', '全体居民', 1, 0),
('心脏病患者定期随访', '心脏病患者请定期复查，周四下午有专家坐诊', '2025-12-25 14:00:00', '社区卫生站', 'user001', '心脏病患者', 0, 0),
('营养膳食讲座', '如何科学饮食，营养师为您解答，周五14:00', '2025-12-26 14:00:00', '社区活动中心', 'admin', '全体居民', 0, 1),
('居家康养指导', '专业人员为您讲解居家养老的正确方式和注意事项', '2025-12-29 10:00:00', '社区活动中心', 'user001', '全体居民', 0, 0);

-- 插入数据归档记录
INSERT INTO `data_archive` (`table_name`, `record_id`, `action`, `performed_by`, `notes`) VALUES
('health_report', 5, 'ARCHIVE', 'admin', '归档11月份的健康报告'),
('health_report', 9, 'ARCHIVE', 'user001', '归档过期的骨密度检测报告'),
('resident', 9, 'DELETE', 'admin', '居民已注销，归档其相关数据'),
('health_report', 1, 'REVIEW', 'user001', '重新审核12月份的检查报告'),
('proof_document', 4, 'REJECT', 'admin', '驾驶证过期，标记为已拒绝'),
('health_report', 6, 'UPDATE', 'user001', '更新肺部检查报告的医学意见'),
('resident', 4, 'FREEZE', 'admin', '冻结该居民的所有操作权限'),
('health_notification', 9, 'REVOKE', 'user001', '撤销过期的营养讲座通知'),
('data_archive', 1, 'ARCHIVE', 'admin', '备份存档操作记录'),
('health_report', 10, 'VIEW', 'user001', '查看并标记年度体检报告为已读');

-- 插入健康数据归档记录
INSERT INTO `health_data_archive` (`table_name`, `record_id`, `action`, `performed_by`, `reason`, `original_data`) VALUES
('health_report', 5, 'ARCHIVE', 'admin', '按月度存档，11月数据已整理', JSON_OBJECT('id', 5, 'title', '年度体检报告 - 2024')),
('health_report', 9, 'REJECT', 'user001', '数据质量不符合要求', JSON_OBJECT('id', 9, 'title', '骨密度检测报告')),
('resident', 9, 'ARCHIVE', 'admin', '居民已注销，数据已归档', JSON_OBJECT('id', 9, 'name', '郑超', 'status', 'CANCELLED')),
('health_report', 3, 'ARCHIVE', 'user001', '应急报告已处理，转入历史存档', JSON_OBJECT('id', 3, 'title', '应急健康检查')),
('proof_document', 4, 'REJECT', 'admin', '上传的驾驶证已过期', JSON_OBJECT('id', 4, 'filename', '驾驶证.jpg', 'status', 'REJECTED')),
('health_report', 1, 'ARCHIVE', 'user001', '月度数据转存', JSON_OBJECT('id', 1, 'title', '2025年12月健康检查报告')),
('health_notification', 9, 'REJECT', 'admin', '讲座已过期，取消通知', JSON_OBJECT('id', 9, 'title', '营养膳食讲座')),
('resident', 4, 'ARCHIVE', 'user001', '冻结状态的居民数据备份', JSON_OBJECT('id', 4, 'name', '刘娟', 'status', 'FROZEN')),
('health_report', 7, 'ARCHIVE', 'admin', '年度脑部检查数据归档', JSON_OBJECT('id', 7, 'title', '脑部健康评估')),
('proof_document', 3, 'ARCHIVE', 'user001', '待审批的文件已处理并归档', JSON_OBJECT('id', 3, 'filename', '户口簿.pdf', 'status', 'PENDING'));

-- 设置表的AUTO_INCREMENT为当前最大ID+1
ALTER TABLE `user` AUTO_INCREMENT = 100;
ALTER TABLE `resident` AUTO_INCREMENT = 100;
ALTER TABLE `resident_history` AUTO_INCREMENT = 100;
ALTER TABLE `health_report` AUTO_INCREMENT = 100;
ALTER TABLE `proof_document` AUTO_INCREMENT = 100;
ALTER TABLE `health_notification` AUTO_INCREMENT = 100;
ALTER TABLE `data_archive` AUTO_INCREMENT = 100;
ALTER TABLE `health_data_archive` AUTO_INCREMENT = 100;
ALTER TABLE `verification_code` AUTO_INCREMENT = 100;

-- 显示创建的表和数据统计
SELECT '数据库表结构和数据创建完成！' as message;
SELECT '用户表' as table_name, COUNT(*) as count FROM `user`;
SELECT '居民表' as table_name, COUNT(*) as count FROM `resident`;
SELECT '居民历史表' as table_name, COUNT(*) as count FROM `resident_history`;
SELECT '健康报告表' as table_name, COUNT(*) as count FROM `health_report`;
SELECT '证明文件表' as table_name, COUNT(*) as count FROM `proof_document`;
SELECT '健康通知表' as table_name, COUNT(*) as count FROM `health_notification`;
SELECT '数据归档表' as table_name, COUNT(*) as count FROM `data_archive`;
SELECT '健康数据归档表' as table_name, COUNT(*) as count FROM `health_data_archive`;
SELECT '验证码表' as table_name, COUNT(*) as count FROM `verification_code`;
