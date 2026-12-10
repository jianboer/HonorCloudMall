USE honor_product;

SET @col := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = 'honor_product' AND TABLE_NAME = 'brands' AND COLUMN_NAME = 'shop_id');
SET @sql := IF(@col = 0,
  'ALTER TABLE brands ADD COLUMN shop_id BIGINT DEFAULT NULL',
  'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;