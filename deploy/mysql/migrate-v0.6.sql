USE honor_trade;
ALTER TABLE orders ADD COLUMN invoice_title VARCHAR(128) DEFAULT NULL;
ALTER TABLE orders ADD COLUMN invoice_tax_no VARCHAR(64) DEFAULT NULL;
ALTER TABLE outbox_messages ADD COLUMN retry_count INT NOT NULL DEFAULT 0;
ALTER TABLE outbox_messages ADD COLUMN last_error VARCHAR(512) DEFAULT NULL;

USE honor_promotion;
ALTER TABLE coupon_user_claims ADD COLUMN used_order_no VARCHAR(32) DEFAULT NULL;
ALTER TABLE coupon_user_claims ADD COLUMN used_at DATETIME DEFAULT NULL;

USE honor_identity;
ALTER TABLE member_points ADD COLUMN tier VARCHAR(16) NOT NULL DEFAULT 'NORMAL';
ALTER TABLE member_points ADD COLUMN earn_rate DECIMAL(4,2) NOT NULL DEFAULT 1.00;

USE honor_product;
CREATE TABLE IF NOT EXISTS search_history (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  keyword VARCHAR(64) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_user_time (user_id, created_at)
);