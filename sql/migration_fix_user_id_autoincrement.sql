-- 若 `user.id` 未配置 AUTO_INCREMENT，首次注册插入会报：
-- Field 'id' doesn't have a default value
--
-- 直接 MODIFY `user.id` 时，若存在引用 `user(id)` 的外键，MySQL 会报错。
-- 需先删除外键，改列后再加回（与 init.sql 中约束名一致）。
--
-- 说明：应用侧已对 UserEntity 使用 ASSIGN_ID 时，可不执行本脚本。

SET NAMES utf8mb4;

-- 1) 删除引用 user.id 的外键（按你库中实际约束名调整；标准 init.sql 如下）
ALTER TABLE `checkin_record` DROP FOREIGN KEY `fk_record_user`;
ALTER TABLE `order` DROP FOREIGN KEY `fk_order_user`;

-- 2) 修改主键列为自增
ALTER TABLE `user`
  MODIFY COLUMN `id` BIGINT NOT NULL AUTO_INCREMENT;

-- 3) 重建外键
ALTER TABLE `checkin_record`
  ADD CONSTRAINT `fk_record_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`);

ALTER TABLE `order`
  ADD CONSTRAINT `fk_order_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`);
