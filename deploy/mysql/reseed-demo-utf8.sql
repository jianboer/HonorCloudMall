-- 若曾在 Windows 下用错误字符集导入导致中文乱码，执行本脚本修复演示数据（UTF-8 保存本文件）
SET NAMES utf8mb4 COLLATE utf8mb4_unicode_ci;

USE honor_product;

UPDATE categories SET name = '数码' WHERE id = 1;
UPDATE categories SET name = '生活' WHERE id = 2;
UPDATE categories SET name = '手机' WHERE id = 3;
UPDATE categories SET name = '平板' WHERE id = 4;
UPDATE categories SET name = '家居' WHERE id = 5;
UPDATE categories SET name = '厨具' WHERE id = 6;

UPDATE brands SET name = '荣耀' WHERE id = 1;
UPDATE brands SET name = '日用百选' WHERE id = 2;
UPDATE brands SET name = '声动科技' WHERE id = 3;

UPDATE shops SET name = '荣耀官方旗舰店', intro = '官方授权数码与生活好物' WHERE id = 1;

UPDATE products SET
  name = '荣耀平板',
  subtitle = '11 英寸 2.5K 护眼屏 · 学习办公'
WHERE id = 1;
UPDATE products SET name = '保温杯', subtitle = '316 不锈钢 · 24h 保温' WHERE id = 2;
UPDATE products SET name = '荣耀 Magic 手机', subtitle = '旗舰影像 · 100W 快充' WHERE id = 3;
UPDATE products SET name = '荣耀 Buds 无线耳机', subtitle = '主动降噪 · 36h 续航' WHERE id = 4;
UPDATE products SET name = '人体工学办公椅', subtitle = '透气网面 · 腰托可调节' WHERE id = 5;
UPDATE products SET name = '全棉四件套', subtitle = '60 支长绒棉 · 简约纯色' WHERE id = 6;
UPDATE products SET name = '荣耀蓝牙键盘', subtitle = '超薄静音 · 多设备切换' WHERE id = 7;
UPDATE products SET name = '智能电饭煲', subtitle = '4L 容量 · APP 预约' WHERE id = 8;