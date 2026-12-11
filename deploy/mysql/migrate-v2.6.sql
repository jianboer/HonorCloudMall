-- 用户画像关联推荐：兴趣标签关系 + 商品共现
USE honor_search;

CREATE TABLE IF NOT EXISTS interest_tag_relations (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  source_tag VARCHAR(64) NOT NULL,
  related_tag VARCHAR(64) NOT NULL,
  strength DOUBLE NOT NULL DEFAULT 1.0,
  relation_type VARCHAR(32) NOT NULL DEFAULT 'SCENE',
  UNIQUE KEY uk_src_rel (source_tag, related_tag),
  KEY idx_source (source_tag)
);

CREATE TABLE IF NOT EXISTS product_cooccurrence (
  product_id_a BIGINT NOT NULL,
  product_id_b BIGINT NOT NULL,
  hit_count INT NOT NULL DEFAULT 1,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (product_id_a, product_id_b),
  KEY idx_a (product_id_a),
  KEY idx_b (product_id_b)
);

CREATE TABLE IF NOT EXISTS user_interest_tags (
  user_id BIGINT NOT NULL,
  tag VARCHAR(64) NOT NULL,
  tag_type VARCHAR(32) NOT NULL DEFAULT 'keyword',
  score DOUBLE NOT NULL DEFAULT 0,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id, tag),
  KEY idx_user_score (user_id, score)
);

INSERT INTO interest_tag_relations (source_tag, related_tag, strength, relation_type) VALUES
  ('苹果', '榨汁机', 1.2, 'SCENE'),
  ('苹果', '水果刀', 0.9, 'SCENE'),
  ('水果', '榨汁机', 1.0, 'SCENE'),
  ('水果', '保鲜盒', 0.8, 'SCENE'),
  ('手机', '耳机', 1.2, 'ACCESSORY'),
  ('手机', '键盘', 0.7, 'ACCESSORY'),
  ('平板', '键盘', 1.1, 'ACCESSORY'),
  ('平板', '耳机', 0.8, 'ACCESSORY'),
  ('耳机', '手机', 0.9, 'ACCESSORY'),
  ('保温杯', '电饭煲', 0.7, 'SCENE'),
  ('电饭煲', '保温杯', 0.6, 'SCENE'),
  ('四件套', '办公椅', 0.5, 'SCENE'),
  ('办公椅', '键盘', 0.6, 'SCENE')
ON DUPLICATE KEY UPDATE strength = VALUES(strength), relation_type = VALUES(relation_type);
