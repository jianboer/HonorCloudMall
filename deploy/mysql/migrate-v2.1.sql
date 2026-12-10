-- 演示营销活动误用 product_id 作为 sku_id（真实 SKU 为 101/102 等）
USE honor_promotion;

UPDATE flash_promotion_items SET sku_id = 101, product_id = 1 WHERE sku_id = 1 AND product_id = 1;
UPDATE seckill_activities SET sku_id = 101 WHERE sku_id = 1;
UPDATE group_buy_activities SET sku_id = 101 WHERE sku_id = 1;