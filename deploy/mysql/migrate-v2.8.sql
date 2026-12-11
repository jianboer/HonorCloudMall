-- 重要人生日日历
USE honor_identity;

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
