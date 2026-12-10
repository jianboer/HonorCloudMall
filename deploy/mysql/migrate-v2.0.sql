-- 对标 mall / mall-swarm：优选专区、限时购；对标 mall4cloud：平台退货地址配置
USE honor_product;

CREATE TABLE IF NOT EXISTS preference_areas (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(64) NOT NULL,
  subtitle VARCHAR(128) DEFAULT '',
  image_url VARCHAR(512) DEFAULT '',
  sort_order INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS preference_area_products (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  area_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  sort_order INT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_area_product (area_id, product_id),
  KEY idx_area (area_id)
);

INSERT INTO preference_areas (id, name, subtitle, image_url, sort_order, status)
SELECT 1, '数码优选', '旗舰影音 · 学习办公', 'https://placehold.co/400x200/2563eb/ffffff?text=Digital', 1, 1
WHERE NOT EXISTS (SELECT 1 FROM preference_areas WHERE id = 1);

INSERT INTO preference_area_products (area_id, product_id, sort_order)
SELECT 1, p.id, p.id FROM products p WHERE p.id IN (1, 3, 4) AND p.status = 1
  AND NOT EXISTS (SELECT 1 FROM preference_area_products r WHERE r.area_id = 1 AND r.product_id = p.id)
LIMIT 3;

USE honor_promotion;

CREATE TABLE IF NOT EXISTS flash_promotions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(64) NOT NULL,
  start_time DATETIME NOT NULL,
  end_time DATETIME NOT NULL,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS flash_promotion_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  promotion_id BIGINT NOT NULL,
  sku_id BIGINT NOT NULL,
  product_id BIGINT DEFAULT NULL,
  flash_price DECIMAL(12,2) NOT NULL,
  stock_limit INT NOT NULL DEFAULT 100,
  sold_count INT NOT NULL DEFAULT 0,
  KEY idx_promo (promotion_id)
);

USE honor_trade;

CREATE TABLE IF NOT EXISTS platform_settings (
  setting_key VARCHAR(64) PRIMARY KEY,
  setting_value VARCHAR(512) NOT NULL,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

INSERT INTO platform_settings (setting_key, setting_value)
SELECT 'return_address', '江苏省南京市栖霞区某某科技园 荣耀商城售后中心（收） 400-888-6688'
WHERE NOT EXISTS (SELECT 1 FROM platform_settings WHERE setting_key = 'return_address');

INSERT INTO platform_settings (setting_key, setting_value)
SELECT 'order_auto_confirm_days', '7'
WHERE NOT EXISTS (SELECT 1 FROM platform_settings WHERE setting_key = 'order_auto_confirm_days');