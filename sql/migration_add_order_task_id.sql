ALTER TABLE `order`
  ADD COLUMN `task_id` BIGINT NULL COMMENT '中奖关联任务ID（type=1时回填）' AFTER `goods_id`,
  ADD KEY `idx_order_task_id` (`task_id`);
