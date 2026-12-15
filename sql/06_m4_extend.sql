-- M4 分销与投放扩展（在 02_platform_db.sql、05_m3_extend.sql 之后执行）
USE platform_db;

-- 计划审核表升级为「分销计划」主表：补资源方、投放目的地、预算、推广码等字段
ALTER TABLE plan_audit
  ADD COLUMN supplier_id BIGINT DEFAULT 1,
  ADD COLUMN site VARCHAR(20) DEFAULT 'ota',
  ADD COLUMN destination VARCHAR(50),
  ADD COLUMN budget DECIMAL(10,2) DEFAULT 0,
  ADD COLUMN content_id BIGINT,
  ADD COLUMN promo_code VARCHAR(32),
  ADD COLUMN start_at DATETIME,
  ADD COLUMN end_at DATETIME,
  ADD UNIQUE KEY uk_promo_code (promo_code);

-- 投放活动：审核通过后由系统自动生成，资源方拿推广码去各站投放
CREATE TABLE IF NOT EXISTS ad_campaign (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  plan_id BIGINT NOT NULL,
  promo_code VARCHAR(32) NOT NULL,
  content_id BIGINT,
  site VARCHAR(20) NOT NULL,
  slot VARCHAR(50) DEFAULT '跨站推荐',
  status VARCHAR(10) NOT NULL DEFAULT 'ON',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_campaign_promo (promo_code),
  KEY idx_campaign_plan (plan_id),
  KEY idx_campaign_content (content_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 广告事件增加投放归因：哪个计划、哪个推广码、哪个活动带来的曝光/点击
ALTER TABLE ad_event
  ADD COLUMN plan_id BIGINT NULL,
  ADD COLUMN promo_code VARCHAR(32) NULL,
  ADD COLUMN campaign_id BIGINT NULL,
  ADD COLUMN site VARCHAR(20) NULL,
  ADD KEY idx_ad_plan (plan_id),
  ADD KEY idx_ad_promo (promo_code);

-- 佣金增加分销归因：订单归属哪个推广计划
ALTER TABLE commission
  ADD COLUMN plan_id BIGINT NULL,
  ADD COLUMN promo_code VARCHAR(32) NULL,
  ADD KEY idx_comm_plan (plan_id);

-- 演示数据：三条已审核的分销计划 + 对应投放活动（推广码可直接用于各站推荐点击）
INSERT INTO plan_audit(plan_id,title,status,reviewer,reviewed_at,supplier_id,site,destination,budget,content_id,promo_code) VALUES
(301,'三亚潜水项目联合推广','APPROVED','admin',NOW(),1,'ota','三亚',5000.00,1,'PROMO-SANYA-DIVE'),
(302,'成都美食攻略内容分销','APPROVED','admin',NOW(),2,'guide','成都',3000.00,6,'PROMO-CHENGDU-FOOD'),
(303,'丽江慢生活 Vlog 投放','APPROVED','admin',NOW(),3,'vlog','丽江',2000.00,9,'PROMO-LIJIANG-VLOG');

-- 注意：plan_id 统一使用 plan_audit.id（主键），与审核自动生成活动保持一致
INSERT INTO ad_campaign(plan_id,promo_code,content_id,site,slot,status) VALUES
((SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=301) t),'PROMO-SANYA-DIVE',1,'ota','首页推荐位','ON'),
((SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=301) t),'PROMO-SANYA-DIVE-G',1,'guide','攻略详情页','ON'),
((SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=302) t),'PROMO-CHENGDU-FOOD',6,'guide','攻略首页推荐','ON'),
((SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=303) t),'PROMO-LIJIANG-VLOG',9,'vlog','视频播放页','ON');
