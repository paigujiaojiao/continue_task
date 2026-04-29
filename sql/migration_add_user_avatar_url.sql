-- 为 user 表补充头像字段（旧库执行一次）
ALTER TABLE `user`
  ADD COLUMN `avatar_url` VARCHAR(512) DEFAULT NULL COMMENT '头像 OSS key' AFTER `xhs_name`;
