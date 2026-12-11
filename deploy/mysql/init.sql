-- 导入时请使用 UTF-8：mysql --default-character-set=utf8mb4 -u root -p < init.sql
SET NAMES utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS honor_identity DEFAULT CHARACTER SET utf8mb4;
CREATE DATABASE IF NOT EXISTS honor_product DEFAULT CHARACTER SET utf8mb4;
CREATE DATABASE IF NOT EXISTS honor_inventory DEFAULT CHARACTER SET utf8mb4;
CREATE DATABASE IF NOT EXISTS honor_trade DEFAULT CHARACTER SET utf8mb4;
CREATE DATABASE IF NOT EXISTS honor_promotion DEFAULT CHARACTER SET utf8mb4;
CREATE DATABASE IF NOT EXISTS honor_aftersale DEFAULT CHARACTER SET utf8mb4;
CREATE DATABASE IF NOT EXISTS honor_search DEFAULT CHARACTER SET utf8mb4;

USE honor_identity;
CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL UNIQUE,
  password_hash VARCHAR(128) NOT NULL,
  nickname VARCHAR(64) NOT NULL DEFAULT '',
  phone VARCHAR(20) DEFAULT NULL,
  role VARCHAR(16) NOT NULL DEFAULT 'BUYER',
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
-- 默认用户由 identity-service 启动时 DataInitializer 写入（密码 123456）

CREATE TABLE IF NOT EXISTS user_addresses (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  receiver_name VARCHAR(64) NOT NULL,
  receiver_phone VARCHAR(20) NOT NULL,
  province VARCHAR(32) NOT NULL DEFAULT '',
  city VARCHAR(32) NOT NULL DEFAULT '',
  district VARCHAR(32) NOT NULL DEFAULT '',
  detail VARCHAR(256) NOT NULL,
  is_default TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS user_favorites (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_product (user_id, product_id)
);

CREATE TABLE IF NOT EXISTS user_wallet (
  user_id BIGINT PRIMARY KEY,
  balance DECIMAL(12,2) NOT NULL DEFAULT 0,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS member_points (
  user_id BIGINT PRIMARY KEY,
  balance INT NOT NULL DEFAULT 0,
  tier VARCHAR(16) NOT NULL DEFAULT 'NORMAL',
  earn_rate DECIMAL(4,2) NOT NULL DEFAULT 1.00,
  tier_locked TINYINT NOT NULL DEFAULT 0,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS points_ledger (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  delta INT NOT NULL,
  reason VARCHAR(128) NOT NULL,
  ref_no VARCHAR(64) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS user_notifications (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  title VARCHAR(64) NOT NULL,
  content VARCHAR(512) NOT NULL,
  read_flag TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS birthday_contacts (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  person_name VARCHAR(64) NOT NULL,
  relation_type VARCHAR(32) NOT NULL,
  birthday_month INT NOT NULL,
  birthday_day INT NOT NULL,
  birth_year INT DEFAULT NULL,
  remind_days INT NOT NULL DEFAULT 7,
  note VARCHAR(256) DEFAULT '',
  last_remind_year INT DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_user (user_id),
  KEY idx_user_month_day (user_id, birthday_month, birthday_day)
);
CREATE TABLE IF NOT EXISTS admin_audit_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  operator_id BIGINT DEFAULT NULL,
  operator_name VARCHAR(64) DEFAULT NULL,
  action VARCHAR(64) NOT NULL,
  resource VARCHAR(128) DEFAULT NULL,
  method VARCHAR(16) NOT NULL,
  path VARCHAR(256) NOT NULL,
  detail VARCHAR(512) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_audit_created (created_at)
);
CREATE TABLE IF NOT EXISTS sys_roles (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(32) NOT NULL UNIQUE,
  name VARCHAR(64) NOT NULL
);
CREATE TABLE IF NOT EXISTS sys_menus (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  parent_id BIGINT NOT NULL DEFAULT 0,
  title VARCHAR(64) NOT NULL,
  path VARCHAR(128) DEFAULT '',
  scope VARCHAR(16) NOT NULL DEFAULT 'PLATFORM',
  sort_order INT NOT NULL DEFAULT 0
);
CREATE TABLE IF NOT EXISTS sys_role_menus (
  role_id BIGINT NOT NULL,
  menu_id BIGINT NOT NULL,
  PRIMARY KEY (role_id, menu_id)
);

USE honor_product;
CREATE TABLE IF NOT EXISTS categories (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(64) NOT NULL,
  parent_id BIGINT NOT NULL DEFAULT 0,
  sort_order INT NOT NULL DEFAULT 0
);
CREATE TABLE IF NOT EXISTS shops (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(128) NOT NULL,
  logo_url VARCHAR(512) DEFAULT '',
  owner_user_id BIGINT DEFAULT NULL,
  self_operated TINYINT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  intro VARCHAR(512) DEFAULT '',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS shop_follows (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  shop_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_shop (user_id, shop_id)
);
CREATE TABLE IF NOT EXISTS product_footprints (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  viewed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_user_viewed (user_id, viewed_at)
);
CREATE TABLE IF NOT EXISTS brands (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(64) NOT NULL,
  logo_url VARCHAR(512) DEFAULT '',
  shop_id BIGINT DEFAULT NULL
);
CREATE TABLE IF NOT EXISTS hot_keywords (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  keyword VARCHAR(64) NOT NULL,
  shop_id BIGINT NOT NULL DEFAULT 0,
  sort_order INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1
);
CREATE TABLE IF NOT EXISTS nav_entries (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(32) NOT NULL,
  icon VARCHAR(64) DEFAULT '',
  link_path VARCHAR(128) DEFAULT '',
  sort_order INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1
);
CREATE TABLE IF NOT EXISTS spec_attrs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(64) NOT NULL
);
CREATE TABLE IF NOT EXISTS spec_attr_values (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  attr_id BIGINT NOT NULL,
  value VARCHAR(64) NOT NULL
);
CREATE TABLE IF NOT EXISTS products (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  shop_id BIGINT NOT NULL DEFAULT 1,
  brand_id BIGINT DEFAULT NULL,
  category_id BIGINT NOT NULL,
  name VARCHAR(128) NOT NULL,
  subtitle VARCHAR(256) DEFAULT '',
  cover_url VARCHAR(512) DEFAULT '',
  sales_count INT NOT NULL DEFAULT 0,
  min_price DECIMAL(12,2) NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  audit_status VARCHAR(16) NOT NULL DEFAULT 'APPROVED',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS skus (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  product_id BIGINT NOT NULL,
  sku_name VARCHAR(128) NOT NULL,
  price DECIMAL(12,2) NOT NULL,
  attrs_json VARCHAR(512) DEFAULT '{}'
);
CREATE TABLE IF NOT EXISTS product_reviews (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  product_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  username VARCHAR(64) NOT NULL DEFAULT '',
  rating TINYINT NOT NULL,
  content VARCHAR(1024) NOT NULL,
  image_urls VARCHAR(1024) DEFAULT NULL,
  merchant_reply VARCHAR(512) DEFAULT NULL,
  replied_at DATETIME DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS banners (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  shop_id BIGINT NOT NULL DEFAULT 0,
  title VARCHAR(64) NOT NULL,
  image_url VARCHAR(512) NOT NULL,
  link_url VARCHAR(512) DEFAULT '',
  sort_order INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1
);
CREATE TABLE IF NOT EXISTS subjects (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(128) NOT NULL,
  subtitle VARCHAR(256) DEFAULT '',
  cover_url VARCHAR(512) DEFAULT '',
  category_label VARCHAR(64) DEFAULT '',
  sort_order INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1
);
CREATE TABLE IF NOT EXISTS subject_products (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  subject_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  UNIQUE KEY uk_subject_product (subject_id, product_id)
);
CREATE TABLE IF NOT EXISTS home_product_picks (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  product_id BIGINT NOT NULL,
  pick_type VARCHAR(16) NOT NULL,
  sort_order INT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_pick_product (pick_type, product_id)
);
CREATE TABLE IF NOT EXISTS home_brand_picks (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  brand_id BIGINT NOT NULL,
  sort_order INT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_brand_pick (brand_id)
);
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
CREATE TABLE IF NOT EXISTS brand_follows (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  brand_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_brand (user_id, brand_id)
);
INSERT INTO categories (id, parent_id, name, sort_order) VALUES
  (1, 0, '数码', 1),
  (2, 0, '生活', 2),
  (3, 1, '手机', 1),
  (4, 1, '平板', 2),
  (5, 2, '家居', 1),
  (6, 2, '厨具', 2)
ON DUPLICATE KEY UPDATE name = VALUES(name);
INSERT INTO shops (id, name, logo_url, owner_user_id, self_operated, status, intro) VALUES
  (1, '荣耀官方旗舰店', 'https://placehold.co/80x80?text=Shop', 3, 0, 1, '官方授权数码与生活好物')
ON DUPLICATE KEY UPDATE name = VALUES(name), owner_user_id = VALUES(owner_user_id), status = VALUES(status);
INSERT INTO brands (id, name, logo_url) VALUES
  (1, '荣耀', 'https://placehold.co/64?text=H'),
  (2, '日用百选', 'https://placehold.co/64?text=D'),
  (3, '声动科技', 'https://placehold.co/64?text=A')
ON DUPLICATE KEY UPDATE name = VALUES(name);
INSERT INTO products (id, category_id, shop_id, brand_id, name, subtitle, cover_url, sales_count, min_price, status, audit_status) VALUES
  (1, 4, 1, 1, '荣耀平板', '11 英寸 2.5K 护眼屏 · 学习办公', 'https://placehold.co/600x600/2563eb/ffffff?text=Tablet', 1280, 1999.00, 1, 'APPROVED'),
  (2, 6, 1, 2, '保温杯', '316 不锈钢 · 24h 保温', 'https://placehold.co/600x600/0d9488/ffffff?text=Mug', 5620, 89.00, 1, 'APPROVED'),
  (3, 3, 1, 1, '荣耀 Magic 手机', '旗舰影像 · 100W 快充', 'https://placehold.co/600x600/7c3aed/ffffff?text=Phone', 890, 3999.00, 1, 'APPROVED'),
  (4, 3, 1, 3, '荣耀 Buds 无线耳机', '主动降噪 · 36h 续航', 'https://placehold.co/600x600/ea580c/ffffff?text=Buds', 3210, 499.00, 1, 'APPROVED'),
  (5, 5, 1, 2, '人体工学办公椅', '透气网面 · 腰托可调节', 'https://placehold.co/600x600/475569/ffffff?text=Chair', 430, 699.00, 1, 'APPROVED'),
  (6, 5, 1, 2, '全棉四件套', '60 支长绒棉 · 简约纯色', 'https://placehold.co/600x600/db2777/ffffff?text=Bedding', 2100, 259.00, 1, 'APPROVED'),
  (7, 4, 1, 1, '荣耀蓝牙键盘', '超薄静音 · 多设备切换', 'https://placehold.co/600x600/2563eb/ffffff?text=Keyboard', 1560, 299.00, 1, 'APPROVED'),
  (8, 6, 1, 2, '智能电饭煲', '4L 容量 · APP 预约', 'https://placehold.co/600x600/0d9488/ffffff?text=Rice', 980, 399.00, 1, 'APPROVED')
ON DUPLICATE KEY UPDATE name = VALUES(name);
INSERT INTO skus (id, product_id, sku_name, price, attrs_json) VALUES
  (101, 1, '8G+128G 星空灰', 1999.00, '{"color":"灰"}'),
  (102, 1, '8G+256G 海洋蓝', 2299.00, '{"color":"蓝"}'),
  (201, 2, '珍珠白 500ml', 89.00, '{"color":"白"}'),
  (202, 2, '曜石黑 500ml', 99.00, '{"color":"黑"}'),
  (301, 3, '12G+256G 冰岛白', 3999.00, '{"storage":"256G"}'),
  (302, 3, '12G+512G 墨玉黑', 4499.00, '{"storage":"512G"}'),
  (401, 4, '陶瓷白', 499.00, '{}'),
  (402, 4, '钛空灰', 529.00, '{}'),
  (501, 5, '黑色 标准版', 699.00, '{}'),
  (502, 5, '灰色 脚踏款', 799.00, '{}'),
  (601, 6, '1.5m 床 · 晴空蓝', 259.00, '{}'),
  (602, 6, '1.8m 床 · 米杏色', 299.00, '{}'),
  (701, 7, '深空灰', 299.00, '{}'),
  (801, 8, '白色', 399.00, '{}')
ON DUPLICATE KEY UPDATE sku_name = VALUES(sku_name);

USE honor_inventory;
CREATE TABLE IF NOT EXISTS sku_stock (
  sku_id BIGINT PRIMARY KEY,
  available INT NOT NULL DEFAULT 0,
  locked INT NOT NULL DEFAULT 0,
  version INT NOT NULL DEFAULT 0,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
INSERT INTO sku_stock (sku_id, available) VALUES
  (101, 120), (102, 80), (201, 500), (202, 300),
  (301, 60), (302, 40), (401, 200), (402, 150),
  (501, 80), (502, 50), (601, 120), (602, 100),
  (701, 90), (801, 70)
ON DUPLICATE KEY UPDATE sku_id = VALUES(sku_id);

USE honor_promotion;
CREATE TABLE IF NOT EXISTS coupons (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(32) NOT NULL UNIQUE,
  title VARCHAR(64) NOT NULL,
  discount_amount DECIMAL(12,2) NOT NULL,
  min_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  category VARCHAR(32) NOT NULL DEFAULT '通用',
  start_time DATETIME DEFAULT NULL,
  end_time DATETIME DEFAULT NULL
);
INSERT INTO coupons (code, title, discount_amount, min_amount) VALUES
  ('HONOR10', '满100减10', 10.00, 100.00),
  ('HONOR50', '满500减50', 50.00, 500.00)
ON DUPLICATE KEY UPDATE code = VALUES(code);
CREATE TABLE IF NOT EXISTS coupon_user_claims (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  coupon_code VARCHAR(32) NOT NULL,
  claimed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  used_order_no VARCHAR(32) DEFAULT NULL,
  used_at DATETIME DEFAULT NULL,
  UNIQUE KEY uk_user_coupon (user_id, coupon_code)
);
CREATE TABLE IF NOT EXISTS points_redeem_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(64) NOT NULL,
  coupon_code VARCHAR(32) NOT NULL,
  points_cost INT NOT NULL,
  stock INT NOT NULL DEFAULT 100,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);
INSERT INTO points_redeem_items (title, coupon_code, points_cost, stock)
SELECT '100积分兑10元券', 'HONOR10', 100, 500 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM points_redeem_items WHERE coupon_code = 'HONOR10' LIMIT 1);
CREATE TABLE IF NOT EXISTS full_reduction_rules (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(64) NOT NULL,
  min_amount DECIMAL(12,2) NOT NULL,
  reduction_amount DECIMAL(12,2) NOT NULL,
  status TINYINT NOT NULL DEFAULT 1
);

USE honor_product;
CREATE TABLE IF NOT EXISTS search_history (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  keyword VARCHAR(64) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_user_time (user_id, created_at)
);

USE honor_trade;
CREATE TABLE IF NOT EXISTS cart_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  sku_id BIGINT NOT NULL,
  quantity INT NOT NULL,
  UNIQUE KEY uk_user_sku (user_id, sku_id)
);
CREATE TABLE IF NOT EXISTS orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(32) NOT NULL UNIQUE,
  user_id BIGINT NOT NULL,
  total_amount DECIMAL(12,2) NOT NULL,
  discount_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
  pay_amount DECIMAL(12,2) NOT NULL,
  coupon_code VARCHAR(32) DEFAULT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'CREATED',
  receiver_name VARCHAR(64) DEFAULT NULL,
  receiver_phone VARCHAR(20) DEFAULT NULL,
  receiver_address VARCHAR(512) DEFAULT NULL,
  remark VARCHAR(256) DEFAULT NULL,
  shipping_company VARCHAR(64) DEFAULT NULL,
  tracking_no VARCHAR(64) DEFAULT NULL,
  shipping_fee DECIMAL(12,2) NOT NULL DEFAULT 0,
  points_used INT NOT NULL DEFAULT 0,
  expire_at DATETIME DEFAULT NULL,
  invoice_title VARCHAR(128) DEFAULT NULL,
  invoice_tax_no VARCHAR(64) DEFAULT NULL,
  gift_mode TINYINT NOT NULL DEFAULT 0,
  gift_message VARCHAR(256) DEFAULT NULL,
  hide_price_on_receipt TINYINT NOT NULL DEFAULT 0,
  delivery_preference VARCHAR(16) NOT NULL DEFAULT 'NORMAL',
  late_compensation TINYINT NOT NULL DEFAULT 0,
  flex_delivery_discount DECIMAL(12,2) NOT NULL DEFAULT 0,
  preferred_delivery_date DATE DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  paid_at DATETIME DEFAULT NULL,
  shipped_at DATETIME DEFAULT NULL,
  completed_at DATETIME DEFAULT NULL
);
CREATE TABLE IF NOT EXISTS order_fulfillments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  shop_id BIGINT NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'WAIT_SHIP',
  shipping_company VARCHAR(64) DEFAULT NULL,
  tracking_no VARCHAR(64) DEFAULT NULL,
  shipped_at DATETIME DEFAULT NULL
);
CREATE TABLE IF NOT EXISTS outbox_messages (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  topic VARCHAR(64) NOT NULL,
  payload VARCHAR(1024) NOT NULL,
  status VARCHAR(16) NOT NULL DEFAULT 'PENDING',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  sent_at DATETIME DEFAULT NULL,
  retry_count INT NOT NULL DEFAULT 0,
  last_error VARCHAR(512) DEFAULT NULL
);
CREATE TABLE IF NOT EXISTS pay_post_tasks (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  task_type VARCHAR(32) NOT NULL,
  sku_id BIGINT DEFAULT NULL,
  quantity INT DEFAULT NULL,
  user_id BIGINT DEFAULT NULL,
  points_delta INT DEFAULT NULL,
  ref_no VARCHAR(64) DEFAULT NULL,
  status VARCHAR(16) NOT NULL DEFAULT 'PENDING',
  retry_count INT NOT NULL DEFAULT 0,
  last_error VARCHAR(512) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_pay_post_status (status)
);
CREATE TABLE IF NOT EXISTS order_status_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  from_status VARCHAR(20) DEFAULT NULL,
  to_status VARCHAR(20) NOT NULL,
  operator VARCHAR(64) NOT NULL DEFAULT 'system',
  note VARCHAR(256) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS order_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  sku_id BIGINT NOT NULL,
  product_name VARCHAR(128) NOT NULL,
  sku_name VARCHAR(128) NOT NULL,
  price DECIMAL(12,2) NOT NULL,
  quantity INT NOT NULL,
  shop_id BIGINT DEFAULT NULL,
  spec_swapped TINYINT NOT NULL DEFAULT 0
);
CREATE TABLE IF NOT EXISTS payment_records (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(32) NOT NULL,
  channel VARCHAR(16) NOT NULL,
  amount DECIMAL(12,2) NOT NULL,
  status VARCHAR(16) NOT NULL DEFAULT 'SUCCESS',
  paid_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS invoice_records (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  order_no VARCHAR(32) NOT NULL,
  user_id BIGINT NOT NULL,
  title VARCHAR(128) NOT NULL,
  tax_no VARCHAR(64) DEFAULT NULL,
  amount DECIMAL(12,2) NOT NULL,
  invoice_type VARCHAR(16) NOT NULL DEFAULT 'ELECTRONIC',
  status VARCHAR(16) NOT NULL DEFAULT 'PENDING',
  issued_at DATETIME DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_user_status (user_id, status)
);
CREATE TABLE IF NOT EXISTS platform_settings (
  setting_key VARCHAR(64) PRIMARY KEY,
  setting_value VARCHAR(512) NOT NULL,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

USE honor_aftersale;
CREATE TABLE IF NOT EXISTS after_sale_requests (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(32) NOT NULL,
  user_id BIGINT NOT NULL,
  reason VARCHAR(512) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  refund_amount DECIMAL(12,2) DEFAULT NULL,
  refund_type VARCHAR(16) DEFAULT 'FULL',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS after_sale_status_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  request_id BIGINT NOT NULL,
  status VARCHAR(32) NOT NULL,
  note VARCHAR(256) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_asl_request (request_id)
);

CREATE TABLE IF NOT EXISTS order_consult_threads (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  order_no VARCHAR(32) NOT NULL,
  user_id BIGINT NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'WAITING',
  subject VARCHAR(128) DEFAULT NULL,
  last_message_at DATETIME DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_order_user (order_id, user_id),
  KEY idx_status_time (status, last_message_at)
);

CREATE TABLE IF NOT EXISTS order_consult_messages (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  thread_id BIGINT NOT NULL,
  sender_role VARCHAR(16) NOT NULL,
  sender_id BIGINT NOT NULL,
  content VARCHAR(2000) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_thread_id (thread_id)
);

USE honor_promotion;
CREATE TABLE IF NOT EXISTS seckill_activities (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  sku_id BIGINT NOT NULL,
  title VARCHAR(64) NOT NULL,
  seckill_price DECIMAL(12,2) NOT NULL,
  stock_limit INT NOT NULL,
  sold_count INT NOT NULL DEFAULT 0,
  start_time DATETIME NOT NULL,
  end_time DATETIME NOT NULL,
  status TINYINT NOT NULL DEFAULT 1
);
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

USE honor_search;
CREATE TABLE IF NOT EXISTS search_products (
  product_id BIGINT PRIMARY KEY,
  name VARCHAR(128) NOT NULL,
  subtitle VARCHAR(256) DEFAULT '',
  brand_id BIGINT DEFAULT NULL,
  category_id BIGINT DEFAULT NULL,
  shop_id BIGINT DEFAULT NULL,
  min_price DECIMAL(12,2) NOT NULL DEFAULT 0,
  sales_count INT NOT NULL DEFAULT 0,
  cover_url VARCHAR(512) DEFAULT '',
  indexed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_brand (brand_id),
  KEY idx_category (category_id),
  KEY idx_sales (sales_count)
);

CREATE TABLE IF NOT EXISTS shopping_agent_profiles (
  user_id BIGINT PRIMARY KEY,
  agent_name VARCHAR(64) NOT NULL DEFAULT '荣耀导购',
  focus_summary VARCHAR(512) DEFAULT '',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS shopping_agent_skills (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  skill_code VARCHAR(32) NOT NULL,
  title VARCHAR(64) NOT NULL,
  config_json TEXT,
  enabled TINYINT NOT NULL DEFAULT 1,
  sort_order INT NOT NULL DEFAULT 0,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_skill (user_id, skill_code),
  KEY idx_user_enabled (user_id, enabled)
);

CREATE TABLE IF NOT EXISTS shopping_agent_tool_permissions (
  user_id BIGINT NOT NULL,
  tool_name VARCHAR(64) NOT NULL,
  enabled TINYINT NOT NULL DEFAULT 1,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id, tool_name)
);

CREATE TABLE IF NOT EXISTS merchant_agent_profiles (
  user_id BIGINT PRIMARY KEY,
  agent_name VARCHAR(64) NOT NULL DEFAULT '店铺助手',
  focus_summary VARCHAR(512) DEFAULT '',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS merchant_agent_skills (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  skill_code VARCHAR(32) NOT NULL,
  title VARCHAR(64) NOT NULL,
  config_json TEXT,
  enabled TINYINT NOT NULL DEFAULT 1,
  sort_order INT NOT NULL DEFAULT 0,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_skill (user_id, skill_code),
  KEY idx_user_enabled (user_id, enabled)
);

CREATE TABLE IF NOT EXISTS merchant_agent_tool_permissions (
  user_id BIGINT NOT NULL,
  tool_name VARCHAR(64) NOT NULL,
  enabled TINYINT NOT NULL DEFAULT 1,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id, tool_name)
);

CREATE TABLE IF NOT EXISTS platform_agent_profiles (
  user_id BIGINT PRIMARY KEY,
  agent_name VARCHAR(64) NOT NULL DEFAULT '平台运营助手',
  focus_summary VARCHAR(512) DEFAULT '',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS platform_agent_skills (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  skill_code VARCHAR(32) NOT NULL,
  title VARCHAR(64) NOT NULL,
  config_json TEXT,
  enabled TINYINT NOT NULL DEFAULT 1,
  sort_order INT NOT NULL DEFAULT 0,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_skill (user_id, skill_code),
  KEY idx_user_enabled (user_id, enabled)
);

CREATE TABLE IF NOT EXISTS platform_agent_tool_permissions (
  user_id BIGINT NOT NULL,
  tool_name VARCHAR(64) NOT NULL,
  enabled TINYINT NOT NULL DEFAULT 1,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id, tool_name)
);

CREATE TABLE IF NOT EXISTS interest_tag_relations (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  source_tag VARCHAR(64) NOT NULL,
  related_tag VARCHAR(64) NOT NULL,
  strength DOUBLE NOT NULL DEFAULT 1.0,
  relation_type VARCHAR(32) NOT NULL DEFAULT 'SCENE',
  UNIQUE KEY uk_src_rel (source_tag, related_tag),
  KEY idx_source (source_tag)
);

CREATE TABLE IF NOT EXISTS product_cooccurrence (
  product_id_a BIGINT NOT NULL,
  product_id_b BIGINT NOT NULL,
  hit_count INT NOT NULL DEFAULT 1,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (product_id_a, product_id_b),
  KEY idx_a (product_id_a),
  KEY idx_b (product_id_b)
);

CREATE TABLE IF NOT EXISTS user_interest_tags (
  user_id BIGINT NOT NULL,
  tag VARCHAR(64) NOT NULL,
  tag_type VARCHAR(32) NOT NULL DEFAULT 'keyword',
  score DOUBLE NOT NULL DEFAULT 0,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id, tag),
  KEY idx_user_score (user_id, score)
);

INSERT INTO interest_tag_relations (source_tag, related_tag, strength, relation_type) VALUES
  ('苹果', '榨汁机', 1.2, 'SCENE'),
  ('苹果', '水果刀', 0.9, 'SCENE'),
  ('水果', '榨汁机', 1.0, 'SCENE'),
  ('水果', '保鲜盒', 0.8, 'SCENE'),
  ('手机', '耳机', 1.2, 'ACCESSORY'),
  ('手机', '键盘', 0.7, 'ACCESSORY'),
  ('平板', '键盘', 1.1, 'ACCESSORY'),
  ('平板', '耳机', 0.8, 'ACCESSORY'),
  ('耳机', '手机', 0.9, 'ACCESSORY'),
  ('保温杯', '电饭煲', 0.7, 'SCENE'),
  ('电饭煲', '保温杯', 0.6, 'SCENE'),
  ('四件套', '办公椅', 0.5, 'SCENE'),
  ('办公椅', '键盘', 0.6, 'SCENE')
ON DUPLICATE KEY UPDATE strength = VALUES(strength), relation_type = VALUES(relation_type);