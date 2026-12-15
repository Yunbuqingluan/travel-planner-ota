-- 修复：取消订单后记录不可见（09 迁移，幂等执行）
-- 原实现用 CANCELLED-{id}-{openid} 改写 openid 来释放唯一索引，导致订单列表按原 openid 查不到。
-- 新方案：openid 永不改写；只有 SUCCESS 订单参与唯一约束，CANCELLED 记录可保留且可重新预订。
USE ota_db;

-- 1. 删除旧唯一索引（若已执行过迁移则忽略）
SET @idx_exists = (
  SELECT COUNT(*) FROM information_schema.statistics
  WHERE table_schema = 'ota_db' AND table_name = 'orders' AND index_name = 'uk_openid_product'
);
SET @sql = IF(@idx_exists > 0, 'ALTER TABLE orders DROP INDEX uk_openid_product', 'DO 0');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2. 历史数据回滚：把被改写的 openid 还原成原值（须在旧唯一索引删除后执行）
UPDATE orders
SET openid = SUBSTRING(openid, LOCATE('-', openid, LOCATE('-', openid) + 1) + 1)
WHERE openid LIKE 'CANCELLED-%';

-- 3. 新增生成列：仅 SUCCESS 参与唯一，CANCELLED 写 NULL 不受约束
SET @col_exists = (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = 'ota_db' AND table_name = 'orders' AND column_name = 'active_key'
);
SET @sql = IF(@col_exists = 0,
  'ALTER TABLE orders ADD COLUMN active_key VARCHAR(140) GENERATED ALWAYS AS (IF(status=''SUCCESS'', CONCAT(openid, ''#'', product_id), NULL)) STORED',
  'DO 0');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx2_exists = (
  SELECT COUNT(*) FROM information_schema.statistics
  WHERE table_schema = 'ota_db' AND table_name = 'orders' AND index_name = 'uk_active_order'
);
SET @sql = IF(@idx2_exists = 0, 'ALTER TABLE orders ADD UNIQUE KEY uk_active_order (active_key)', 'DO 0');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT id, openid, product_id, status, active_key FROM orders ORDER BY id DESC LIMIT 10;
