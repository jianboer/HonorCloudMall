-- 商品提醒 + 拼团活动
USE honor_product;

CREATE TABLE IF NOT EXISTS user_product_alerts (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  alert_type VARCHAR(16) NOT NULL,
  baseline_price DECIMAL(12,2) DEFAULT NULL,
  target_price DECIMAL(12,2) DEFAULT NULL,
  notified TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_product_type (user_id, product_id, alert_type),
  KEY idx_alert_product (product_id, alert_type, notified)
);

USE honor_promotion;

CREATE TABLE IF NOT EXISTS group_buy_activities (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  product_id BIGINT NOT NULL,
  sku_id BIGINT NOT NULL,
  title VARCHAR(128) NOT NULL,
  group_price DECIMAL(12,2) NOT NULL,
  original_price DECIMAL(12,2) NOT NULL,
  required_members INT NOT NULL DEFAULT 2,
  hours_to_expire INT NOT NULL DEFAULT 24,
  start_time DATETIME NOT NULL,
  end_time DATETIME NOT NULL,
  status TINYINT NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS group_buy_teams (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  activity_id BIGINT NOT NULL,
  share_code VARCHAR(16) NOT NULL,
  leader_user_id BIGINT NOT NULL,
  member_count INT NOT NULL DEFAULT 1,
  status VARCHAR(16) NOT NULL DEFAULT 'OPEN',
  expire_at DATETIME NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_share_code (share_code),
  KEY idx_activity (activity_id)
);

CREATE TABLE IF NOT EXISTS group_buy_members (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  team_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  joined_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_team_user (team_id, user_id)
);