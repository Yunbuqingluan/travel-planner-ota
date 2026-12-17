-- 21 计划级佣金比例 + 报表 GMV 口径（幂等）
USE platform_db;

SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='plan_audit' AND column_name='commission_rate');
SET @s=IF(@c=0,'ALTER TABLE plan_audit ADD COLUMN commission_rate DECIMAL(5,2) NOT NULL DEFAULT 10.00 COMMENT ''计划佣金比例%，默认10''', 'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

UPDATE plan_audit SET commission_rate=10.00 WHERE commission_rate IS NULL OR commission_rate<=0;

SELECT id,title,commission_rate FROM plan_audit ORDER BY id DESC LIMIT 10;
