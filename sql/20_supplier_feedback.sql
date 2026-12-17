-- 20 资源方闭环增强：素材归属、审核反馈、计划撤回与统一预算口径（幂等）
USE platform_db;

-- 1. 素材归属：NULL 表示公共素材，非 NULL 只允许归属资源方使用
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='material' AND column_name='supplier_id');
SET @s=IF(@c=0,'ALTER TABLE material ADD COLUMN supplier_id BIGINT NULL COMMENT ''归属资源方member_id，NULL为公共素材''', 'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;
ALTER TABLE material ADD INDEX idx_material_supplier (supplier_id);

-- 2. 审核反馈：驳回原因；created_at 作为提交时间，reviewed_at 已存在
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='plan_audit' AND column_name='reject_reason');
SET @s=IF(@c=0,'ALTER TABLE plan_audit ADD COLUMN reject_reason VARCHAR(255) NULL COMMENT ''驳回原因''', 'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

-- 3. 状态说明：WITHDRAWN 为资源方主动撤回的 PENDING 计划
UPDATE plan_audit SET budget_limit=budget WHERE budget_limit=0 AND budget>0;

SELECT id,title,supplier_id FROM material ORDER BY id;
SELECT id,title,status,reject_reason FROM plan_audit ORDER BY id DESC LIMIT 10;
