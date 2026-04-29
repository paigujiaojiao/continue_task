-- 一次性迁移：为在引入 on_sale 字段之前已创建的 goods 表补充列与索引。
-- 新环境请直接使用 sql/init.sql 建表，无需执行本脚本。
--
-- 执行（按你的库名/账号修改）：
--   mysql -u root -p your_database < sql/migration_add_goods_on_sale.sql
--
-- 若报错 Duplicate column name 'on_sale'，说明列已存在，可忽略本脚本。

ALTER TABLE `goods`
  ADD COLUMN `on_sale` TINYINT NOT NULL DEFAULT 1 COMMENT '1=上架 0=下架' AFTER `description`,
  ADD KEY `idx_goods_on_sale` (`on_sale`);
