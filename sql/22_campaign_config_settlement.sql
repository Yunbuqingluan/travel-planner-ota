-- 22 P2：预算周期/单价/投放配置自主化 + 佣金结算状态与筛选（幂等，21 之后执行）
USE platform_db;
SET NAMES utf8mb4;

-- 1. 计划：可配置单价、预算周期、投放站点、广告位、时段；起止日期 start_at/end_at 已在 06 建好
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='plan_audit' AND column_name='unit_price');
SET @s=IF(@c=0,'ALTER TABLE plan_audit ADD COLUMN unit_price DECIMAL(10,2) NOT NULL DEFAULT 0.05 COMMENT ''每次曝光/点击单价''', 'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='plan_audit' AND column_name='budget_period');
SET @s=IF(@c=0,'ALTER TABLE plan_audit ADD COLUMN budget_period VARCHAR(10) NOT NULL DEFAULT ''TOTAL'' COMMENT ''TOTAL总预算/DAILY日预算''', 'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='plan_audit' AND column_name='media_sites');
SET @s=IF(@c=0,'ALTER TABLE plan_audit ADD COLUMN media_sites VARCHAR(60) NOT NULL DEFAULT ''OTA,GUIDE,VLOG'' COMMENT ''投放站点CSV''', 'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='plan_audit' AND column_name='ad_slot');
SET @s=IF(@c=0,'ALTER TABLE plan_audit ADD COLUMN ad_slot VARCHAR(50) NOT NULL DEFAULT ''首页推荐位'' COMMENT ''广告位''', 'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='plan_audit' AND column_name='time_window');
SET @s=IF(@c=0,'ALTER TABLE plan_audit ADD COLUMN time_window VARCHAR(40) NOT NULL DEFAULT ''ALL'' COMMENT ''投放时段 ALL/WORKDAY/WEEKEND/NIGHT''', 'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

-- 2. 投放活动继承计划的时间窗口与起止日期
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='ad_campaign' AND column_name='time_window');
SET @s=IF(@c=0,'ALTER TABLE ad_campaign ADD COLUMN time_window VARCHAR(40) DEFAULT ''ALL''', 'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='ad_campaign' AND column_name='start_at');
SET @s=IF(@c=0,'ALTER TABLE ad_campaign ADD COLUMN start_at DATETIME NULL', 'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='ad_campaign' AND column_name='end_at');
SET @s=IF(@c=0,'ALTER TABLE ad_campaign ADD COLUMN end_at DATETIME NULL', 'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='ad_campaign' AND column_name='unit_price');
SET @s=IF(@c=0,'ALTER TABLE ad_campaign ADD COLUMN unit_price DECIMAL(10,2) NOT NULL DEFAULT 0.05', 'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

-- 3. 佣金结算状态与对账凭证
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='commission' AND column_name='settle_status');
SET @s=IF(@c=0,'ALTER TABLE commission ADD COLUMN settle_status VARCHAR(12) NOT NULL DEFAULT ''PENDING'' COMMENT ''PENDING待结/SETTLED已结''', 'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='commission' AND column_name='voucher_no');
SET @s=IF(@c=0,'ALTER TABLE commission ADD COLUMN voucher_no VARCHAR(64) NULL COMMENT ''对账凭证号''', 'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='commission' AND column_name='settled_at');
SET @s=IF(@c=0,'ALTER TABLE commission ADD COLUMN settled_at DATETIME NULL', 'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;
ALTER TABLE commission ADD INDEX idx_comm_status (settle_status);

-- 4. 媒体效果回溯：广告事件补充展示位置内容(落地的文章/视频ID)与落地页
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='ad_event' AND column_name='display_content_id');
SET @s=IF(@c=0,'ALTER TABLE ad_event ADD COLUMN display_content_id BIGINT NULL COMMENT ''曝光所在文章/视频ID''', 'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='ad_event' AND column_name='landing_url');
SET @s=IF(@c=0,'ALTER TABLE ad_event ADD COLUMN landing_url VARCHAR(255) NULL COMMENT ''落地页路径''', 'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

-- 5. 历史活动补默认配置
UPDATE ad_campaign SET time_window='ALL', unit_price=0.05 WHERE time_window IS NULL OR time_window='';
UPDATE ad_event SET unit_price=0.05 WHERE unit_price IS NULL OR unit_price<=0;

-- 6. 回填历史媒体站事件的展示内容ID与落地页，效果回溯页立即可见
UPDATE ad_event e JOIN material m ON m.id=e.content_id
SET e.display_content_id=m.ref_id, e.landing_url=m.landing_url
WHERE UPPER(e.site) IN ('GUIDE','VLOG') AND e.display_content_id IS NULL AND m.ref_id>0;
UPDATE ad_event e JOIN recommend_content r ON r.id=e.content_id
SET e.display_content_id=r.ref_id
WHERE UPPER(e.site) IN ('GUIDE','VLOG') AND e.display_content_id IS NULL AND r.ref_id>0;

SELECT id,title,unit_price,budget_period,media_sites,ad_slot,time_window FROM plan_audit ORDER BY id DESC LIMIT 5;
SELECT COUNT(*) commissions, SUM(settle_status='SETTLED') settled FROM commission;
