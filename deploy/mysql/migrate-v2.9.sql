-- 修复场景套装中文标题乱码，并补充生日礼物向套装
USE honor_product;

UPDATE scene_bundles
SET title = '办公效率套装',
    subtitle = '手机+平板+键盘'
WHERE code = 'office';

INSERT INTO scene_bundles (code, title, subtitle, cover_url, bundle_price, status)
SELECT 'care', '康养心意礼盒', '保温杯+实用小家电心意组合', 'https://placehold.co/600x300?text=Care', 528.00, 1
WHERE NOT EXISTS (SELECT 1 FROM scene_bundles WHERE code = 'care');

INSERT INTO scene_bundles (code, title, subtitle, cover_url, bundle_price, status)
SELECT 'fruit', '鲜果礼遇组合', '水果礼盒+榨汁好物', 'https://placehold.co/600x300?text=Fruit', 527.00, 1
WHERE NOT EXISTS (SELECT 1 FROM scene_bundles WHERE code = 'fruit');

INSERT INTO scene_bundles (code, title, subtitle, cover_url, bundle_price, status)
SELECT 'digital', '数码陪伴礼盒', '耳机/平板等数码心意', 'https://placehold.co/600x300?text=Digital', 999.00, 1
WHERE NOT EXISTS (SELECT 1 FROM scene_bundles WHERE code = 'digital');
