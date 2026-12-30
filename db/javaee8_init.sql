-- 校园跑腿任务发布与接单系统 数据库初始化脚本（MySQL 8 / utf8mb4）
-- 与仓库 campus-errand 的 backend/sql/campus_errand.sql 表结构保持一致
CREATE DATABASE IF NOT EXISTS campus_errand DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE campus_errand;

DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `username` VARCHAR(50) NOT NULL,
    `password` VARCHAR(100) NOT NULL,
    `nickname` VARCHAR(50) DEFAULT NULL,
    `phone` VARCHAR(20) DEFAULT NULL,
    `avatar` VARCHAR(255) DEFAULT NULL,
    `role` VARCHAR(20) NOT NULL DEFAULT 'STUDENT',
    `balance` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    `frozen_balance` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    `rating` DECIMAL(3,2) NOT NULL DEFAULT 5.00,
    `rating_count` INT NOT NULL DEFAULT 0,
    `status` TINYINT NOT NULL DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`), UNIQUE KEY `uk_username` (`username`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `task`;
CREATE TABLE `task` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `publisher_id` BIGINT NOT NULL,
    `runner_id` BIGINT NOT NULL,
    `title` VARCHAR(100) NOT NULL,
    `description` VARCHAR(1000) DEFAULT NULL,
    `category` VARCHAR(20) NOT NULL DEFAULT 'OTHER',
    `reward` DECIMAL(12,2) NOT NULL,
    `pickup_address` VARCHAR(200) NOT NULL,
    `delivery_address` VARCHAR(200) NOT NULL,
    `deadline` DATETIME DEFAULT NULL,
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    `cancel_reason` VARCHAR(255) DEFAULT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `complete_time` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_publisher` (`publisher_id`), KEY `idx_runner` (`runner_id`), KEY `idx_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `errand_order`;
CREATE TABLE `errand_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `task_id` BIGINT NOT NULL,
    `publisher_id` BIGINT NOT NULL,
    `runner_id` BIGINT NOT NULL,
    `reward` DECIMAL(12,2) NOT NULL,
    `status` VARCHAR(20) NOT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `complete_time` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`), UNIQUE KEY `uk_task` (`task_id`), KEY `idx_runner` (`runner_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `settlement`;
CREATE TABLE `settlement` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `task_id` BIGINT NOT NULL,
    `order_id` BIGINT DEFAULT NULL,
    `publisher_id` BIGINT NOT NULL,
    `runner_id` BIGINT DEFAULT NULL,
    `amount` DECIMAL(12,2) NOT NULL,
    `type` VARCHAR(20) NOT NULL DEFAULT 'TASK',
    `status` VARCHAR(20) NOT NULL DEFAULT 'SUCCESS',
    `remark` VARCHAR(255) DEFAULT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_publisher` (`publisher_id`), KEY `idx_runner` (`runner_id`), KEY `idx_task` (`task_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `withdrawal`;
CREATE TABLE `withdrawal` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `amount` DECIMAL(12,2) NOT NULL,
    `fee` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    `remark` VARCHAR(255) DEFAULT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `handle_time` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`), KEY `idx_user` (`user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

DROP TABLE IF EXISTS `evaluation`;
CREATE TABLE `evaluation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `task_id` BIGINT NOT NULL,
    `evaluator_id` BIGINT NOT NULL,
    `evaluatee_id` BIGINT NOT NULL,
    `rating` INT NOT NULL,
    `speed_rating` TINYINT DEFAULT NULL,
    `service_rating` TINYINT DEFAULT NULL,
    `quality_rating` TINYINT DEFAULT NULL,
    `content` VARCHAR(500) DEFAULT NULL,
    `tags` VARCHAR(255) DEFAULT NULL,
    `anonymous` TINYINT NOT NULL DEFAULT 0,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`), UNIQUE KEY `uk_task_evaluator` (`task_id`, `evaluator_id`),
    KEY `idx_evaluatee` (`evaluatee_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- 演示账号由 InitDataListener 首次启动时写入（admin / stu001 / runner001，密码 123456）
