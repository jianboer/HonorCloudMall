-- search-service 独立库（对标 mall-search / ES 索引层，本实现为 MySQL 倒排替代）

CREATE DATABASE IF NOT EXISTS honor_search DEFAULT CHARACTER SET utf8mb4;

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