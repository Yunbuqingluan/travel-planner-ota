-- 15 媒体站长角色与曝光点击结算（幂等，14 之后执行）
-- 背景：member 表里的 guide_webmaster/vlog_webmaster 只是跨站接口签名用的机器账号，不能登录。
-- 本迁移新增可登录的 WEBMASTER 账号，并把 ad_event 的计费记录按站点归属结算给媒体站。
USE platform_db;

-- 1. 可登录的媒体站长账号（演示密码 site123456，与站点管理员同哈希）
INSERT INTO account(username,password_hash,role,openid,display_name,site_scope,member_id)
SELECT 'webmaster_guide','ee79308c3bcf348ed0892c158e192e76cbfab1004c16f4547f5b0b96edf2661d','WEBMASTER','u_webmaster_guide','攻略站流量主','GUIDE',
       (SELECT id FROM member WHERE username='guide_webmaster' LIMIT 1)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM account WHERE username='webmaster_guide');
INSERT INTO account(username,password_hash,role,openid,display_name,site_scope,member_id)
SELECT 'webmaster_vlog','ee79308c3bcf348ed0892c158e192e76cbfab1004c16f4547f5b0b96edf2661d','WEBMASTER','u_webmaster_vlog','Vlog站流量主','VLOG',
       (SELECT id FROM member WHERE username='vlog_webmaster' LIMIT 1)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM account WHERE username='webmaster_vlog');

-- 2. 媒体结算表：一条 ad_event 计费记录对应一条结算流水（唯一 event_id 防重）
CREATE TABLE IF NOT EXISTS media_settlement (
  id BIGINT NOT NULL AUTO_INCREMENT,
  site VARCHAR(20) NOT NULL COMMENT '归属媒体站 GUIDE/VLOG',
  event_id BIGINT NOT NULL COMMENT '来源 ad_event.id',
  event_type VARCHAR(20) NOT NULL,
  unit_price DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '平台向广告主收取的单价',
  share_rate DECIMAL(4,3) NOT NULL DEFAULT 0.700 COMMENT '媒体站分成比例',
  amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '应结给媒体站的金额',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_event (event_id),
  KEY idx_site (site)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='媒体站曝光点击分成结算';

-- 3. 回填历史计费记录：只结算归属媒体站(GUIDE/VLOG)且 billed=1 的事件
INSERT INTO media_settlement(site,event_id,event_type,unit_price,share_rate,amount,created_at)
SELECT UPPER(e.site), e.id, e.event_type, IFNULL(e.unit_price,0), 0.700,
       ROUND(IFNULL(e.unit_price,0)*0.700, 2), e.created_at
FROM ad_event e
WHERE e.billed=1 AND UPPER(e.site) IN ('GUIDE','VLOG')
ON DUPLICATE KEY UPDATE amount=VALUES(amount);

-- 4. 结算配置：分成比例（媒体站 70%，平台 30%）
CREATE TABLE IF NOT EXISTS settlement_config (
  config_key VARCHAR(40) NOT NULL PRIMARY KEY,
  config_value VARCHAR(40) NOT NULL,
  remark VARCHAR(100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
INSERT INTO settlement_config(config_key,config_value,remark)
SELECT 'MEDIA_SHARE_RATE','0.700','媒体站曝光点击分成比例' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM settlement_config WHERE config_key='MEDIA_SHARE_RATE');

SELECT username,role,site_scope,member_id FROM account WHERE role='WEBMASTER';
SELECT site,COUNT(*) events,SUM(amount) amount FROM media_settlement GROUP BY site;
