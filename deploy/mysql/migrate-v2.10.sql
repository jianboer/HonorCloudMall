-- 结算巧思：重复下单雷达 / 规格后悔锁 / 到货冲突日历
USE honor_trade;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='honor_trade' AND TABLE_NAME='orders' AND COLUMN_NAME='preferred_delivery_date');
SET @sql := IF(@col=0,'ALTER TABLE orders ADD COLUMN preferred_delivery_date DATE DEFAULT NULL','SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='honor_trade' AND TABLE_NAME='order_items' AND COLUMN_NAME='spec_swapped');
SET @sql := IF(@col=0,'ALTER TABLE order_items ADD COLUMN spec_swapped TINYINT NOT NULL DEFAULT 0','SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;
