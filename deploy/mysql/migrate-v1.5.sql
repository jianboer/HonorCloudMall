-- inventory 乐观锁字段（旧库若缺 version 会导致扣库存失败）
USE honor_inventory;

SET @col := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = 'honor_inventory' AND TABLE_NAME = 'sku_stock' AND COLUMN_NAME = 'version');
SET @sql := IF(@col = 0,
  'ALTER TABLE sku_stock ADD COLUMN version INT NOT NULL DEFAULT 0 AFTER locked',
  'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE sku_stock SET version = 0 WHERE version IS NULL;