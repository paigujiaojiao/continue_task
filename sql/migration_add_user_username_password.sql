-- 为小程序用户增加集成测试用账密字段（旧库执行一次）

ALTER TABLE `user`
  ADD COLUMN `username` VARCHAR(64) DEFAULT NULL COMMENT '集成测试用登录名' AFTER `openid`,
  ADD COLUMN `password_hash` VARCHAR(255) DEFAULT NULL COMMENT 'BCrypt' AFTER `username`;

CREATE UNIQUE INDEX `uk_user_username` ON `user` (`username`);

INSERT IGNORE INTO `user` (`id`, `username`, `password_hash`, `total_points`, `continuous_num`, `max_continuous_num`) VALUES
  (9001, 'integration', '$2a$10$QDi.7Tu/HBPS.UhTpTVAcuRR6qfMugXsF1mnx2LMS7KvB1d6Ai1Am', 0, 0, 0);
