USE honor_search;

CREATE TABLE IF NOT EXISTS shopping_agent_tool_permissions (
  user_id BIGINT NOT NULL,
  tool_name VARCHAR(64) NOT NULL,
  enabled TINYINT NOT NULL DEFAULT 1,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id, tool_name)
);