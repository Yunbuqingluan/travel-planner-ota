-- 25 P1：推荐位加权/置顶/出价排序（幂等，24 之后执行）
USE platform_db;
SET NAMES utf8mb4;

SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='recommend_content' AND column_name='weight');
SET @s=IF(@c=0,'ALTER TABLE recommend_content ADD COLUMN weight INT NOT NULL DEFAULT 0 COMMENT ''人工加权，越大越靠前''', 'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='recommend_content' AND column_name='pinned');
SET @s=IF(@c=0,'ALTER TABLE recommend_content ADD COLUMN pinned INT NOT NULL DEFAULT 0 COMMENT ''置顶标记 1置顶''', 'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='recommend_content' AND column_name='bid_price');
SET @s=IF(@c=0,'ALTER TABLE recommend_content ADD COLUMN bid_price DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT ''资源方出价，竞价排序''', 'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

-- 置顶示例：亚龙湾酒店置顶、三亚Vlog加权、给潜水票出价
UPDATE recommend_content SET pinned=1 WHERE title='亚龙湾海景酒店3晚套餐';
UPDATE recommend_content SET weight=5,bid_price=0.08 WHERE title='三亚潜水Vlog·水下世界';
UPDATE recommend_content SET bid_price=0.06 WHERE title='三亚潜水体验单人票';

SELECT id,title,pinned,weight,bid_price FROM recommend_content WHERE pinned=1 OR weight>0 OR bid_price>0;
