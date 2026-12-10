-- 修复商家端看不到已上线店铺：把旗舰店/无主店铺绑到 merchant1
USE honor_product;

UPDATE shops s
INNER JOIN honor_identity.users u ON u.username = 'merchant1' AND u.role = 'MERCHANT'
SET s.owner_user_id = u.id
WHERE s.name = '荣耀官方旗舰店'
   OR (s.owner_user_id IS NULL AND s.status = 1);

-- 兼容仅有 product 库、identity 同实例不可跨库时的兜底（按常见种子 ID）
UPDATE shops
SET owner_user_id = 3
WHERE owner_user_id IS NULL
  AND name = '荣耀官方旗舰店';
