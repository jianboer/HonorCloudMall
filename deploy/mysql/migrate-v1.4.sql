-- RBAC 菜单补齐 + 默认授权（已存在库升级用）
USE honor_identity;

INSERT INTO sys_menus (parent_id, title, path, scope, sort_order)
SELECT 0, '库存管理', '/inventory', 'PLATFORM', 6 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menus WHERE path = '/inventory' AND scope = 'PLATFORM');

INSERT INTO sys_menus (parent_id, title, path, scope, sort_order)
SELECT 0, '发票', '/invoices', 'PLATFORM', 8 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menus WHERE path = '/invoices' AND scope = 'PLATFORM');

INSERT INTO sys_menus (parent_id, title, path, scope, sort_order)
SELECT 0, '用户管理', '/users', 'PLATFORM', 9 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menus WHERE path = '/users' AND scope = 'PLATFORM');

INSERT INTO sys_menus (parent_id, title, path, scope, sort_order)
SELECT 0, '营销', '/promotions', 'PLATFORM', 10 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menus WHERE path = '/promotions' AND scope = 'PLATFORM');

INSERT INTO sys_menus (parent_id, title, path, scope, sort_order)
SELECT 0, '售后', '/aftersale', 'PLATFORM', 11 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menus WHERE path = '/aftersale' AND scope = 'PLATFORM');

INSERT INTO sys_menus (parent_id, title, path, scope, sort_order)
SELECT 0, 'Outbox', '/outbox', 'PLATFORM', 12 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menus WHERE path = '/outbox' AND scope = 'PLATFORM');

INSERT INTO sys_menus (parent_id, title, path, scope, sort_order)
SELECT 0, '全员通知', '/broadcast', 'PLATFORM', 13 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menus WHERE path = '/broadcast' AND scope = 'PLATFORM');

INSERT INTO sys_menus (parent_id, title, path, scope, sort_order)
SELECT 0, '操作审计', '/audit-logs', 'PLATFORM', 14 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menus WHERE path = '/audit-logs' AND scope = 'PLATFORM');

INSERT INTO sys_menus (parent_id, title, path, scope, sort_order)
SELECT 0, '店铺热搜', '/hot', 'MERCHANT', 5 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menus WHERE path = '/hot' AND scope = 'MERCHANT');

INSERT INTO sys_menus (parent_id, title, path, scope, sort_order)
SELECT 0, '评价回复', '/reviews', 'MERCHANT', 6 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_menus WHERE path = '/reviews' AND scope = 'MERCHANT');

-- 为 ADMIN 绑定全部 PLATFORM 菜单（若尚未绑定）
INSERT INTO sys_role_menus (role_id, menu_id)
SELECT r.id, m.id
FROM sys_roles r
JOIN sys_menus m ON m.scope = 'PLATFORM'
LEFT JOIN sys_role_menus rm ON rm.role_id = r.id AND rm.menu_id = m.id
WHERE r.code = 'ADMIN' AND rm.role_id IS NULL;

INSERT INTO sys_role_menus (role_id, menu_id)
SELECT r.id, m.id
FROM sys_roles r
JOIN sys_menus m ON m.scope = 'MERCHANT'
LEFT JOIN sys_role_menus rm ON rm.role_id = r.id AND rm.menu_id = m.id
WHERE r.code = 'MERCHANT' AND rm.role_id IS NULL;