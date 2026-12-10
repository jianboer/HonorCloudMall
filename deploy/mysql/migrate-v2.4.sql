USE honor_search;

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