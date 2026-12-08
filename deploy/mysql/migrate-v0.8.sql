USE honor_identity;
ALTER TABLE member_points ADD COLUMN tier_locked TINYINT NOT NULL DEFAULT 0;

USE honor_trade;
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

USE honor_promotion;
ALTER TABLE coupons ADD COLUMN category VARCHAR(32) NOT NULL DEFAULT '通用';