-- v1.6 扩展：审计、售后轨迹、积分商城、短信 Mock
USE honor_identity;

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

USE honor_aftersale;

CREATE TABLE IF NOT EXISTS after_sale_status_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  request_id BIGINT NOT NULL,
  status VARCHAR(32) NOT NULL,
  note VARCHAR(256) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_asl_request (request_id)
);

USE honor_promotion;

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
SELECT '100积分兑10元券', 'HONOR10', 100, 500
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM points_redeem_items WHERE coupon_code = 'HONOR10' LIMIT 1);