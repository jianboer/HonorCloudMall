-- 首页运营 / 专题 / 品牌关注（老库执行一次；新库见 init.sql + product-service 启动种子）

USE honor_product;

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
CREATE TABLE IF NOT EXISTS brand_follows (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  brand_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_brand (user_id, brand_id)
);