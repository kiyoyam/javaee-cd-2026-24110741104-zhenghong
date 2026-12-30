
/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
DROP TABLE IF EXISTS `errand_order`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `errand_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `task_id` bigint NOT NULL COMMENT '任务ID',
  `publisher_id` bigint NOT NULL COMMENT '发布者ID',
  `runner_id` bigint NOT NULL COMMENT '跑腿员ID',
  `reward` decimal(12,2) NOT NULL COMMENT '订单金额',
  `status` varchar(20) NOT NULL COMMENT '状态:ACCEPTED/IN_PROGRESS/FINISHED/COMPLETED/CANCELLED',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `complete_time` datetime DEFAULT NULL COMMENT '完成时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task` (`task_id`),
  KEY `idx_runner` (`runner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='接单记录表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `evaluation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `evaluation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `task_id` bigint NOT NULL COMMENT '任务ID',
  `evaluator_id` bigint NOT NULL COMMENT '评价人ID',
  `evaluatee_id` bigint NOT NULL COMMENT '被评价人ID',
  `rating` int NOT NULL COMMENT '评分1-5',
  `speed_rating` tinyint DEFAULT NULL COMMENT '配送速度评分1-5',
  `service_rating` tinyint DEFAULT NULL COMMENT '服务态度评分1-5',
  `quality_rating` tinyint DEFAULT NULL COMMENT '完成质量评分1-5',
  `content` varchar(500) DEFAULT NULL COMMENT '评价内容',
  `tags` varchar(255) DEFAULT NULL COMMENT '快捷标签，逗号分隔',
  `anonymous` tinyint NOT NULL DEFAULT '0' COMMENT '是否匿名 1是0否',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_evaluator` (`task_id`,`evaluator_id`),
  KEY `idx_evaluatee` (`evaluatee_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='评价表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `settlement`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `settlement` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '结算ID',
  `task_id` bigint NOT NULL COMMENT '任务ID',
  `order_id` bigint DEFAULT NULL COMMENT '接单记录ID',
  `publisher_id` bigint NOT NULL COMMENT '发布者ID',
  `runner_id` bigint DEFAULT NULL COMMENT '跑腿员ID（取消退款且尚无跑腿员时可为空）',
  `amount` decimal(12,2) NOT NULL COMMENT '结算金额',
  `type` varchar(20) NOT NULL DEFAULT 'TASK' COMMENT '类型:TASK任务结算/REFUND退款',
  `status` varchar(20) NOT NULL DEFAULT 'SUCCESS' COMMENT '状态:SUCCESS',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_publisher` (`publisher_id`),
  KEY `idx_runner` (`runner_id`),
  KEY `idx_task` (`task_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='结算记录表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `task`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `task` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `publisher_id` bigint NOT NULL COMMENT '发布者ID',
  `runner_id` bigint DEFAULT NULL COMMENT '接单跑腿员ID',
  `title` varchar(100) NOT NULL COMMENT '任务标题',
  `description` varchar(1000) DEFAULT NULL COMMENT '任务描述',
  `category` varchar(20) NOT NULL DEFAULT 'OTHER' COMMENT '分类:PICKUP/DELIVERY/BUY/HELP/OTHER',
  `reward` decimal(12,2) NOT NULL COMMENT '报酬金额',
  `pickup_address` varchar(200) NOT NULL COMMENT '取件地址',
  `delivery_address` varchar(200) NOT NULL COMMENT '送达地址',
  `deadline` datetime DEFAULT NULL COMMENT '截止时间',
  `status` varchar(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态:PENDING/ACCEPTED/IN_PROGRESS/FINISHED/COMPLETED/CANCELLED',
  `cancel_reason` varchar(255) DEFAULT NULL COMMENT '取消原因',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `complete_time` datetime DEFAULT NULL COMMENT '完成时间',
  PRIMARY KEY (`id`),
  KEY `idx_publisher` (`publisher_id`),
  KEY `idx_runner` (`runner_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='任务表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '登录账号',
  `password` varchar(100) NOT NULL COMMENT 'BCrypt加密密码',
  `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像URL',
  `role` varchar(20) NOT NULL DEFAULT 'STUDENT' COMMENT '角色:STUDENT/RUNNER/ADMIN',
  `balance` decimal(12,2) NOT NULL DEFAULT '0.00' COMMENT '可用余额',
  `frozen_balance` decimal(12,2) NOT NULL DEFAULT '0.00' COMMENT '冻结余额(发布任务未结算金额)',
  `rating` decimal(3,2) NOT NULL DEFAULT '5.00' COMMENT '平均评分',
  `rating_count` int NOT NULL DEFAULT '0' COMMENT '被评次数',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态:1正常/0禁用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `withdrawal`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `withdrawal` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '提现ID',
  `user_id` bigint NOT NULL COMMENT '申请用户ID',
  `amount` decimal(12,2) NOT NULL COMMENT '提现金额',
  `fee` decimal(12,2) NOT NULL DEFAULT '0.00' COMMENT '手续费（申请金额1%，最低1元，内扣）',
  `status` varchar(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态:PENDING/APPROVED/REJECTED',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注(驳回原因等)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `handle_time` datetime DEFAULT NULL COMMENT '处理时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='提现申请表';
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
