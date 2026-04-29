-- 初始化 SQL（MySQL 8.0）
-- 数据库：continue_task

CREATE DATABASE IF NOT EXISTS `continue_task` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `continue_task`;

-- 连接字符集（避免中文长度/乱码问题）
SET NAMES utf8mb4 COLLATE utf8mb4_general_ci;

-- 若本地曾用旧脚本建库，可能出现 goods.name 等列过短；先按外键顺序删掉依赖表再重建（开发环境可接受）
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS `gift_return_like`;
DROP TABLE IF EXISTS `gift_return_post`;
DROP TABLE IF EXISTS `order`;
DROP TABLE IF EXISTS `checkin_task_prize_goods`;
DROP TABLE IF EXISTS `goods`;
SET FOREIGN_KEY_CHECKS = 1;

-- 用户表（小程序用户，主键自增）
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `openid` VARCHAR(128) DEFAULT NULL COMMENT '小程序 openid',
  `username` VARCHAR(64) DEFAULT NULL COMMENT '集成测试用登录名（非微信登录时可用）',
  `password_hash` VARCHAR(255) DEFAULT NULL COMMENT 'BCrypt，仅当配置了账密登录时使用',
  `xhs_account` VARCHAR(128) DEFAULT NULL COMMENT '小红书账号',
  `xhs_name` VARCHAR(128) DEFAULT NULL COMMENT '小红书昵称',
  `avatar_url` VARCHAR(512) DEFAULT NULL COMMENT '头像 OSS key',
  `phone` VARCHAR(32) DEFAULT NULL,
  `address` VARCHAR(255) DEFAULT NULL,
  `total_points` INT NOT NULL DEFAULT 0 COMMENT '总积分',
  `continuous_num` INT NOT NULL DEFAULT 0 COMMENT '当前连续打卡次数',
  `max_continuous_num` INT NOT NULL DEFAULT 0 COMMENT '历史最高连续打卡次数',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_openid` (`openid`),
  UNIQUE KEY `uk_user_username` (`username`),
  KEY `idx_user_continuous_num` (`continuous_num`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 管理后台账号（与小程序用户分表存储）
CREATE TABLE IF NOT EXISTS `admin_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(64) NOT NULL COMMENT '登录名',
  `password_hash` VARCHAR(255) NOT NULL COMMENT 'BCrypt 密码',
  `enabled` TINYINT NOT NULL DEFAULT 1 COMMENT '1=启用',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_admin_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理端账号';

-- 默认管理员（密码：Admin@123，首次部署后请立即修改）
INSERT IGNORE INTO `admin_user` (`username`, `password_hash`, `enabled`) VALUES
  ('admin', '$2b$12$1xevqRki731WXA54qwfVQeSX8S/1b/3DSi66n5Zn7Tq8aGZw9NHKG', 1);

-- 小程序用户：集成测试账密（明文 Test@123；需开启 app.dev-user-password-login.enabled，调用 POST /api/mp/auth/dev/login）
INSERT IGNORE INTO `user` (`id`, `username`, `password_hash`, `total_points`, `continuous_num`, `max_continuous_num`) VALUES
  (9001, 'integration', '$2a$10$QDi.7Tu/HBPS.UhTpTVAcuRR6qfMugXsF1mnx2LMS7KvB1d6Ai1Am', 0, 0, 0);

-- 打卡任务表
CREATE TABLE IF NOT EXISTS `checkin_task` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(255) NOT NULL,
  `image` VARCHAR(512) DEFAULT NULL COMMENT '图片相对路径（OSS key）',
  `content` TEXT,
  `rules` TEXT,
  `end_time` DATETIME NOT NULL,
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '任务状态：0=关闭，1=发布',
  `points_reward` INT NOT NULL DEFAULT 0 COMMENT '审核通过后基础积分',
  `prize_goods_id` BIGINT DEFAULT NULL COMMENT '兼容：绑定礼品列表首项；抽奖未指定礼品时从绑定列表随机',
  PRIMARY KEY (`id`),
  KEY `idx_task_end_time` (`end_time`),
  KEY `idx_task_status_end_time` (`status`,`end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打卡任务表';

-- 打卡记录表
CREATE TABLE IF NOT EXISTS `checkin_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `task_id` BIGINT NOT NULL,
  `image_url` VARCHAR(512) DEFAULT NULL COMMENT '图片相对路径（OSS key）',
  `content` TEXT,
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '审核状态：0=待审核，1=通过，2=驳回',
  `reject_reason` VARCHAR(255) DEFAULT NULL,
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_record_user_task` (`user_id`,`task_id`),
  KEY `idx_record_task_status` (`task_id`,`status`),
  KEY `idx_record_user_status` (`user_id`,`status`),
  CONSTRAINT `fk_record_user` FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
  CONSTRAINT `fk_record_task` FOREIGN KEY (`task_id`) REFERENCES `checkin_task`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打卡记录表';

-- 连续奖励配置
CREATE TABLE IF NOT EXISTS `reward_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `threshold_days` INT NOT NULL COMMENT '达标天数',
  `reward_points` INT NOT NULL COMMENT '奖励积分',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_reward_threshold_days` (`threshold_days`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='连续打卡奖励配置';

-- 礼品表
CREATE TABLE IF NOT EXISTS `goods` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(255) NOT NULL,
  `image` VARCHAR(512) DEFAULT NULL COMMENT '图片相对路径（OSS key）',
  `points_price` INT NOT NULL COMMENT '兑换积分',
  `stock` INT NOT NULL DEFAULT 0 COMMENT '库存',
  `description` TEXT,
  `on_sale` TINYINT NOT NULL DEFAULT 1 COMMENT '1=上架 0=下架',
  PRIMARY KEY (`id`),
  KEY `idx_goods_stock` (`stock`),
  KEY `idx_goods_on_sale` (`on_sale`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='礼品表';

-- 礼品演示数据（须在创建 order 之前插入，且避免旧表结构导致 Data too long）
INSERT INTO `goods` (`name`, `image`, `points_price`, `stock`, `description`, `on_sale`) VALUES
  ('定制帆布袋', 'uploads/demo/goods-bag.jpg', 200, 100, '积分兑换礼品', 1),
  ('联名马克杯', 'uploads/demo/goods-cup.jpg', 300, 50, '积分兑换礼品', 1);

-- 打卡任务绑定奖品（多选）
CREATE TABLE IF NOT EXISTS `checkin_task_prize_goods` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `task_id` BIGINT NOT NULL,
  `goods_id` BIGINT NOT NULL,
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '与创建时数组顺序一致',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_goods` (`task_id`,`goods_id`),
  KEY `idx_ctpg_task` (`task_id`),
  CONSTRAINT `fk_ctpg_task` FOREIGN KEY (`task_id`) REFERENCES `checkin_task`(`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_ctpg_goods` FOREIGN KEY (`goods_id`) REFERENCES `goods`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打卡任务奖品绑定';

-- 订单表（兑换/中奖）
CREATE TABLE IF NOT EXISTS `order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `type` TINYINT NOT NULL COMMENT '订单类型：0=兑换，1=中奖',
  `goods_id` BIGINT DEFAULT NULL COMMENT '中奖时可为空',
  `task_id` BIGINT DEFAULT NULL COMMENT '中奖关联任务ID（type=1时回填）',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '订单状态：0=待填写发货地址，1=待发货，2=已发货，3=已完成',
  `tracking_number` VARCHAR(128) DEFAULT NULL COMMENT '快递单号',
  `receiver_name` VARCHAR(64) DEFAULT NULL,
  `receiver_phone` VARCHAR(32) DEFAULT NULL,
  `receiver_address` VARCHAR(255) DEFAULT NULL,
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_order_user_status` (`user_id`,`status`),
  KEY `idx_order_type_status` (`type`,`status`),
  KEY `idx_order_task_id` (`task_id`),
  KEY `idx_order_goods_id` (`goods_id`),
  CONSTRAINT `fk_order_user` FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
  CONSTRAINT `fk_order_goods` FOREIGN KEY (`goods_id`) REFERENCES `goods`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='兑换/中奖订单表';

-- 基础演示数据（可删）
INSERT INTO `reward_config` (`threshold_days`, `reward_points`) VALUES
  (3, 20),
  (7, 80),
  (10, 150)
ON DUPLICATE KEY UPDATE `reward_points` = VALUES(`reward_points`);

-- ============ 礼品返图动态 ============

-- 返图动态表：每个订单允许发布一次（允许覆盖更新）
CREATE TABLE IF NOT EXISTS `gift_return_post` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `user_id` BIGINT NOT NULL COMMENT '发布用户',
  `goods_id` BIGINT NOT NULL COMMENT '关联礼品',
  `image_url` VARCHAR(512) DEFAULT NULL COMMENT '图片相对路径（OSS key）',
  `content` TEXT COMMENT '文案',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_post_order_id` (`order_id`),
  KEY `idx_post_goods_id_create_time` (`goods_id`,`create_time`),
  KEY `idx_post_user_id_create_time` (`user_id`,`create_time`),
  CONSTRAINT `fk_post_order` FOREIGN KEY (`order_id`) REFERENCES `order`(`id`),
  CONSTRAINT `fk_post_goods` FOREIGN KEY (`goods_id`) REFERENCES `goods`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='礼品返图动态表';

-- 点赞表：同一用户对同一动态只能点赞一次
CREATE TABLE IF NOT EXISTS `gift_return_like` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `post_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_like_post_user` (`post_id`,`user_id`),
  KEY `idx_like_post_id` (`post_id`),
  KEY `idx_like_user_id` (`user_id`),
  CONSTRAINT `fk_like_post` FOREIGN KEY (`post_id`) REFERENCES `gift_return_post`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='返图动态点赞表';

