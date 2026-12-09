-- 演示商品扩充（已有库执行一次即可；全新库以 init.sql + 应用启动种子为准）

USE honor_product;

INSERT INTO brands (name, logo_url)
SELECT '声动科技', 'https://placehold.co/64?text=A'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM brands WHERE name = '声动科技');

-- 下列商品按名称幂等插入（需已有分类/店铺种子）
-- 若仅有扁平 categories id=1,2，演示数据主要依赖 product-service 启动时 ProductDataInitializer 补全

USE honor_inventory;
-- 库存随首次查询自动初始化，无需额外 SQL