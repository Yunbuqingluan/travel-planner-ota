-- 16 真实素材表 + 计划预算控制（幂等，15 之后执行）
USE platform_db;

-- 1. 素材表：替代只存一个文字 contentId 的做法
CREATE TABLE IF NOT EXISTS material (
  id BIGINT NOT NULL AUTO_INCREMENT,
  title VARCHAR(200) NOT NULL,
  cover_url VARCHAR(255),
  landing_url VARCHAR(255),
  site VARCHAR(20) NOT NULL DEFAULT 'ota',
  destination VARCHAR(50),
  ref_id BIGINT DEFAULT 0 COMMENT '对应站点内容/产品ID',
  enabled INT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_title (title),
  KEY idx_site (site)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投放素材：标题/封面/落地页/所属站点';

INSERT INTO material(title,cover_url,landing_url,site,destination,ref_id,enabled)
SELECT '亚龙湾海景酒店3晚套餐','images/products/sanya-hotel.jpg','/ota/detail.html?id=1','OTA','三亚',1,1 FROM DUAL WHERE NOT EXISTS(SELECT 1 FROM material WHERE title='亚龙湾海景酒店3晚套餐');
INSERT INTO material(title,cover_url,landing_url,site,destination,ref_id,enabled)
SELECT '北京飞三亚特价航班','images/products/flight-sanya.jpg','/ota/detail.html?id=37','OTA','三亚',37,1 FROM DUAL WHERE NOT EXISTS(SELECT 1 FROM material WHERE title='北京飞三亚特价航班');
INSERT INTO material(title,cover_url,landing_url,site,destination,ref_id,enabled)
SELECT '三亚潜水一日游','images/products/sanya-dive.jpg','/ota/detail.html?id=4','OTA','三亚',4,1 FROM DUAL WHERE NOT EXISTS(SELECT 1 FROM material WHERE title='三亚潜水一日游');
INSERT INTO material(title,cover_url,landing_url,site,destination,ref_id,enabled)
SELECT '成都熊猫基地深度游','images/products/chengdu-panda.jpg','/ota/detail.html?id=2','OTA','成都',2,1 FROM DUAL WHERE NOT EXISTS(SELECT 1 FROM material WHERE title='成都熊猫基地深度游');
INSERT INTO material(title,cover_url,landing_url,site,destination,ref_id,enabled)
SELECT '丽江古城慢旅行攻略','images/covers/guide-lijiang.jpg','/guide/detail.html?id=3','GUIDE','丽江',3,1 FROM DUAL WHERE NOT EXISTS(SELECT 1 FROM material WHERE title='丽江古城慢旅行攻略');
INSERT INTO material(title,cover_url,landing_url,site,destination,ref_id,enabled)
SELECT '三亚海边Vlog合集','images/covers/vlog-sanya.jpg','/vlog/detail.html?id=1','VLOG','三亚',1,1 FROM DUAL WHERE NOT EXISTS(SELECT 1 FROM material WHERE title='三亚海边Vlog合集');

-- 2. 计划增加预算上限与已用字段（budget 保留兼容旧数据）
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='plan_audit' AND column_name='budget_limit');
SET @sql=IF(@c=0, 'ALTER TABLE plan_audit ADD COLUMN budget_limit DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT ''预算上限''', 'DO 0');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='plan_audit' AND column_name='budget_used');
SET @sql=IF(@c=0, 'ALTER TABLE plan_audit ADD COLUMN budget_used DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT ''已消耗预算''', 'DO 0');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
UPDATE plan_audit SET budget_limit=budget WHERE budget_limit=0 AND budget>0;

-- 3. 已通过的计划：预算耗尽时自动停投（其余保持现状）
-- 说明：budget_used 由每次计费累加，到达 budget_limit 后 adBill 会把对应活动置 OFF。
UPDATE ad_campaign SET status='OFF'
WHERE status='ON' AND plan_id IN (SELECT id FROM plan_audit WHERE budget_limit>0 AND budget_used>=budget_limit);

SELECT id,title,site,destination FROM material;
SELECT id,title,budget,budget_limit,budget_used,status FROM plan_audit ORDER BY id LIMIT 12;
