USE honor_trade;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='honor_trade' AND TABLE_NAME='orders' AND COLUMN_NAME='trade_in_quote_id');
SET @sql := IF(@col=0,'ALTER TABLE orders ADD COLUMN trade_in_quote_id BIGINT DEFAULT NULL','SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='honor_trade' AND TABLE_NAME='orders' AND COLUMN_NAME='trade_in_deduct');
SET @sql := IF(@col=0,'ALTER TABLE orders ADD COLUMN trade_in_deduct DECIMAL(12,2) NOT NULL DEFAULT 0','SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

CREATE TABLE IF NOT EXISTS trade_in_quotes (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  device_model VARCHAR(128) NOT NULL,
  condition_grade VARCHAR(32) NOT NULL,
  has_damage TINYINT NOT NULL DEFAULT 0,
  quote_amount DECIMAL(12,2) NOT NULL,
  status VARCHAR(16) NOT NULL DEFAULT 'QUOTED',
  expire_at DATETIME NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_user_status (user_id, status)
);

CREATE TABLE IF NOT EXISTS trade_in_orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  quote_id BIGINT NOT NULL,
  order_id BIGINT NOT NULL,
  order_no VARCHAR(64) NOT NULL,
  recycle_sku_id BIGINT NOT NULL,
  status VARCHAR(16) NOT NULL DEFAULT 'WAIT_RECEIVE',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_order (order_id)
);

USE honor_product;

CREATE TABLE IF NOT EXISTS device_profiles (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  order_id BIGINT NOT NULL,
  order_no VARCHAR(64) NOT NULL,
  product_id BIGINT NOT NULL,
  sku_id BIGINT NOT NULL,
  device_name VARCHAR(128) NOT NULL,
  serial_no VARCHAR(64) DEFAULT NULL,
  imei VARCHAR(32) DEFAULT NULL,
  bound_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_user (user_id)
);

CREATE TABLE IF NOT EXISTS warranty_records (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  device_profile_id BIGINT NOT NULL,
  warranty_type VARCHAR(32) NOT NULL DEFAULT 'STANDARD',
  start_date DATE NOT NULL,
  end_date DATE NOT NULL,
  extended TINYINT NOT NULL DEFAULT 0,
  repair_notes VARCHAR(512) DEFAULT NULL,
  KEY idx_device (device_profile_id)
);

CREATE TABLE IF NOT EXISTS scene_bundles (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(32) NOT NULL UNIQUE,
  title VARCHAR(64) NOT NULL,
  subtitle VARCHAR(256) DEFAULT '',
  cover_url VARCHAR(512) DEFAULT '',
  bundle_price DECIMAL(12,2) NOT NULL,
  status TINYINT NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS scene_bundle_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  bundle_id BIGINT NOT NULL,
  sku_id BIGINT NOT NULL,
  quantity INT NOT NULL DEFAULT 1,
  KEY idx_bundle (bundle_id)
);

INSERT INTO scene_bundles (code, title, subtitle, cover_url, bundle_price, status)
SELECT 'office', '办公效率套装', '手机+平板+键盘', 'https://placehold.co/600x300?text=Office', 2599.00, 1
WHERE NOT EXISTS (SELECT 1 FROM scene_bundles WHERE code='office');

INSERT INTO scene_bundle_items (bundle_id, sku_id, quantity)
SELECT b.id, 103, 1 FROM scene_bundles b WHERE b.code='office'
  AND NOT EXISTS (SELECT 1 FROM scene_bundle_items i WHERE i.bundle_id=b.id AND i.sku_id=103);
INSERT INTO scene_bundle_items (bundle_id, sku_id, quantity)
SELECT b.id, 101, 1 FROM scene_bundles b WHERE b.code='office'
  AND NOT EXISTS (SELECT 1 FROM scene_bundle_items i WHERE i.bundle_id=b.id AND i.sku_id=101);
INSERT INTO scene_bundle_items (bundle_id, sku_id, quantity)
SELECT b.id, 107, 1 FROM scene_bundles b WHERE b.code='office'
  AND NOT EXISTS (SELECT 1 FROM scene_bundle_items i WHERE i.bundle_id=b.id AND i.sku_id=107);

USE honor_identity;

CREATE TABLE IF NOT EXISTS user_growth (
  user_id BIGINT PRIMARY KEY,
  level INT NOT NULL DEFAULT 1,
  growth_value INT NOT NULL DEFAULT 0,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS user_check_ins (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  check_date DATE NOT NULL,
  growth_reward INT NOT NULL DEFAULT 5,
  UNIQUE KEY uk_user_date (user_id, check_date)
);

CREATE TABLE IF NOT EXISTS growth_tasks (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  task_code VARCHAR(32) NOT NULL UNIQUE,
  title VARCHAR(64) NOT NULL,
  description VARCHAR(256) DEFAULT '',
  growth_reward INT NOT NULL DEFAULT 10,
  points_reward INT NOT NULL DEFAULT 0,
  daily TINYINT NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS user_task_progress (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  task_id BIGINT NOT NULL,
  progress_date DATE NOT NULL,
  completed TINYINT NOT NULL DEFAULT 0,
  claimed TINYINT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_user_task_date (user_id, task_id, progress_date)
);

INSERT INTO growth_tasks (task_code, title, description, growth_reward, points_reward, daily)
SELECT 'CHECKIN', '每日签到', '打开任务中心签到', 5, 10, 1
WHERE NOT EXISTS (SELECT 1 FROM growth_tasks WHERE task_code='CHECKIN');
INSERT INTO growth_tasks (task_code, title, description, growth_reward, points_reward, daily)
SELECT 'BROWSE', '浏览3款商品', '在商城详情页逛逛', 8, 20, 1
WHERE NOT EXISTS (SELECT 1 FROM growth_tasks WHERE task_code='BROWSE');
INSERT INTO growth_tasks (task_code, title, description, growth_reward, points_reward, daily)
SELECT 'ORDER', '完成一笔订单', '支付并确认收货', 30, 100, 0
WHERE NOT EXISTS (SELECT 1 FROM growth_tasks WHERE task_code='ORDER');