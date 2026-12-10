-- 订单在线客服咨询（对标 Chatwoot 订单场景，原生落在 aftersale 库）
USE honor_aftersale;

CREATE TABLE IF NOT EXISTS order_consult_threads (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  order_no VARCHAR(32) NOT NULL,
  user_id BIGINT NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'WAITING',
  subject VARCHAR(128) DEFAULT NULL,
  last_message_at DATETIME DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_order_user (order_id, user_id),
  KEY idx_status_time (status, last_message_at)
);

CREATE TABLE IF NOT EXISTS order_consult_messages (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  thread_id BIGINT NOT NULL,
  sender_role VARCHAR(16) NOT NULL,
  sender_id BIGINT NOT NULL,
  content VARCHAR(2000) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_thread_id (thread_id)
);

-- 管理端菜单：订单客服
USE honor_identity;

INSERT INTO sys_menus (parent_id, title, path, scope, sort_order)
SELECT 0, '订单客服', '/consult', 'PLATFORM', 11
WHERE NOT EXISTS (SELECT 1 FROM sys_menus WHERE path = '/consult' AND scope = 'PLATFORM');

INSERT INTO sys_role_menus (role_id, menu_id)
SELECT r.id, m.id FROM sys_roles r
JOIN sys_menus m ON m.path = '/consult' AND m.scope = 'PLATFORM'
WHERE r.code = 'ADMIN'
AND NOT EXISTS (
  SELECT 1 FROM sys_role_menus rm WHERE rm.role_id = r.id AND rm.menu_id = m.id
);