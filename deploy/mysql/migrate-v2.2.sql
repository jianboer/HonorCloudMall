-- 导购 Agent：用户画像与可持久化 Skill
USE honor_search;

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