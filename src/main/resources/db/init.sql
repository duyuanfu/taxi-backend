-- ============================================
-- 出租车预约系统 - 数据库初始化脚本
-- 执行此脚本可创建数据库和表结构
-- ============================================

CREATE DATABASE IF NOT EXISTS `taxi-booking`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `taxi-booking`;

-- 车辆类型表
DROP TABLE IF EXISTS `booking_order`;
DROP TABLE IF EXISTS `vehicle_type`;
DROP TABLE IF EXISTS `user`;

CREATE TABLE `vehicle_type` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(50) NOT NULL COMMENT '类型名称',
  `code` VARCHAR(30) NOT NULL COMMENT '类型编码：economy/comfort/business/luxury',
  `points_cost` INT NOT NULL DEFAULT 100 COMMENT '所需积分',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '描述',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆类型表';

-- 用户表
CREATE TABLE `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `points` INT NOT NULL DEFAULT 0 COMMENT '可用积分',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 预约订单表
CREATE TABLE `booking_order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_no` VARCHAR(32) NOT NULL COMMENT '订单编号',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `departure` VARCHAR(200) NOT NULL COMMENT '出发地',
  `destination` VARCHAR(200) NOT NULL COMMENT '目的地',
  `travel_time` DATETIME NOT NULL COMMENT '出行时间',
  `vehicle_type_id` BIGINT NOT NULL COMMENT '车辆类型ID',
  `vehicle_type_name` VARCHAR(50) NOT NULL COMMENT '车辆类型名称快照',
  `points_cost` INT NOT NULL COMMENT '消耗积分',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-待确认，1-已确认，2-已取消',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约订单表';

-- ========== 初始化数据 ==========

INSERT INTO `vehicle_type` (`name`, `code`, `points_cost`, `description`, `sort_order`) VALUES
('经济型',  'economy',  100, '经济实惠，标准轿车',       1),
('舒适型',  'comfort',  200, '宽敞舒适，腿部空间更大',   2),
('商务型',  'business', 350, '高端商务，专业出行体验',   3),
('豪华型',  'luxury',   500, '顶级豪华轿车/SUV',        4);

INSERT INTO `user` (`username`, `phone`, `points`) VALUES
('demo_user', '13800000000', 10000);
