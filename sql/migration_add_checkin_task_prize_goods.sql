-- 任务多奖品绑定表；旧库仅存在 checkin_task.prize_goods_id 时执行本脚本同步。
-- 若表已存在可跳过 CREATE，仅执行 INSERT 部分（按需）。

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

INSERT IGNORE INTO `checkin_task_prize_goods` (`task_id`, `goods_id`, `sort_order`)
SELECT `id`, `prize_goods_id`, 0 FROM `checkin_task` WHERE `prize_goods_id` IS NOT NULL;
