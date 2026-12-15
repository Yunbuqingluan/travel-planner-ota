-- 18 报表下钻到产品维度（幂等，17 之后执行）
USE platform_db;

-- 1. ad_event / commission 增加 product_id（内容站的 ref_id 即站点内容/产品ID）
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='ad_event' AND column_name='product_id');
SET @sql=IF(@c=0, 'ALTER TABLE ad_event ADD COLUMN product_id BIGINT DEFAULT NULL COMMENT ''归因到的站点产品/内容ID''', 'DO 0');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='commission' AND column_name='product_id');
SET @sql=IF(@c=0, 'ALTER TABLE commission ADD COLUMN product_id BIGINT DEFAULT NULL COMMENT ''订单产品ID''', 'DO 0');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2. 回填历史 ad_event 的 product_id：content_id 可能是 material.id 或 recommend_content.id
UPDATE ad_event e JOIN material m ON m.id=e.content_id SET e.product_id=m.ref_id WHERE e.product_id IS NULL AND m.ref_id>0;
UPDATE ad_event e JOIN recommend_content r ON r.id=e.content_id SET e.product_id=r.ref_id WHERE e.product_id IS NULL AND r.ref_id>0;

-- 3. 回填历史 commission 的 product_id：order_no 形如 OTA-<订单id>，取数字部分关联 ota_db.orders
UPDATE commission c JOIN ota_db.orders o ON o.id=CAST(SUBSTRING_INDEX(c.order_no,'-',-1) AS UNSIGNED)
SET c.product_id=o.product_id
WHERE c.product_id IS NULL AND c.order_no LIKE 'OTA-%';

SELECT COUNT(*) ad_events,COUNT(product_id) with_product FROM ad_event;
SELECT COUNT(*) commissions,COUNT(product_id) with_product FROM commission;
