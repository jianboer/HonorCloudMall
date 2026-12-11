-- 结算巧思：礼盒模式 / 闲时达 / 慢必赔
USE honor_trade;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='honor_trade' AND TABLE_NAME='orders' AND COLUMN_NAME='gift_mode');
SET @sql := IF(@col=0,'ALTER TABLE orders ADD COLUMN gift_mode TINYINT NOT NULL DEFAULT 0','SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='honor_trade' AND TABLE_NAME='orders' AND COLUMN_NAME='gift_message');
SET @sql := IF(@col=0,'ALTER TABLE orders ADD COLUMN gift_message VARCHAR(256) DEFAULT NULL','SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='honor_trade' AND TABLE_NAME='orders' AND COLUMN_NAME='hide_price_on_receipt');
SET @sql := IF(@col=0,'ALTER TABLE orders ADD COLUMN hide_price_on_receipt TINYINT NOT NULL DEFAULT 0','SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='honor_trade' AND TABLE_NAME='orders' AND COLUMN_NAME='delivery_preference');
SET @sql := IF(@col=0,'ALTER TABLE orders ADD COLUMN delivery_preference VARCHAR(16) NOT NULL DEFAULT ''NORMAL''','SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='honor_trade' AND TABLE_NAME='orders' AND COLUMN_NAME='late_compensation');
SET @sql := IF(@col=0,'ALTER TABLE orders ADD COLUMN late_compensation TINYINT NOT NULL DEFAULT 0','SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='honor_trade' AND TABLE_NAME='orders' AND COLUMN_NAME='flex_delivery_discount');
SET @sql := IF(@col=0,'ALTER TABLE orders ADD COLUMN flex_delivery_discount DECIMAL(12,2) NOT NULL DEFAULT 0','SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;
