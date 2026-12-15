-- 12 账号适用范围与站点账号区分（幂等执行，01~11 之后）
-- account 表是可登录账号；member 表是跨站接口签名用的机器账号，二者不再混用。
USE platform_db;

-- 1. account 增加适用范围字段
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='account' AND column_name='site_scope');
SET @sql=IF(@c=0, 'ALTER TABLE account ADD COLUMN site_scope VARCHAR(20) NOT NULL DEFAULT ''ALL'' COMMENT ''ALL/PLATFORM/OTA/GUIDE/VLOG''', 'DO 0');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
UPDATE account SET site_scope='PLATFORM' WHERE role IN ('ADMIN','SUPPLIER');
UPDATE account SET site_scope='ALL' WHERE role='TOURIST';

-- 2. 站点管理员与站点资源方登录账号（统一密码 site123456，演示用）
INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'ota_admin','ee79308c3bcf348ed0892c158e192e76cbfab1004c16f4547f5b0b96edf2661d','SITE_ADMIN','u_ota_admin','OTA站管理员','OTA' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM account WHERE username='ota_admin');
INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'guide_admin','ee79308c3bcf348ed0892c158e192e76cbfab1004c16f4547f5b0b96edf2661d','SITE_ADMIN','u_guide_admin','攻略站管理员','GUIDE' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM account WHERE username='guide_admin');
INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'vlog_admin','ee79308c3bcf348ed0892c158e192e76cbfab1004c16f4547f5b0b96edf2661d','SITE_ADMIN','u_vlog_admin','Vlog站管理员','VLOG' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM account WHERE username='vlog_admin');
INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'ota_supplier','ee79308c3bcf348ed0892c158e192e76cbfab1004c16f4547f5b0b96edf2661d','SITE_SUPPLIER','u_ota_supplier','OTA产品供应商','OTA' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM account WHERE username='ota_supplier');
INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'guide_supplier','ee79308c3bcf348ed0892c158e192e76cbfab1004c16f4547f5b0b96edf2661d','SITE_SUPPLIER','u_guide_supplier','攻略内容合作方','GUIDE' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM account WHERE username='guide_supplier');
INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'vlog_supplier','ee79308c3bcf348ed0892c158e192e76cbfab1004c16f4547f5b0b96edf2661d','SITE_SUPPLIER','u_vlog_supplier','Vlog创作者合作方','VLOG' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM account WHERE username='vlog_supplier');

-- 3. member 表标注账号类型与所属站点（这些是接口机器账号，不能登录前台）
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='member' AND column_name='site_scope');
SET @sql=IF(@c=0, 'ALTER TABLE member ADD COLUMN site_scope VARCHAR(20) DEFAULT ''PLATFORM''', 'DO 0');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='member' AND column_name='account_type');
SET @sql=IF(@c=0, 'ALTER TABLE member ADD COLUMN account_type VARCHAR(30) DEFAULT ''SUPPLIER_CLIENT''', 'DO 0');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
UPDATE member SET account_type='SITE_CLIENT', site_scope='GUIDE' WHERE username='guide_webmaster';
UPDATE member SET account_type='SITE_CLIENT', site_scope='VLOG' WHERE username='vlog_webmaster';
UPDATE member SET account_type='SUPPLIER_CLIENT', site_scope='PLATFORM' WHERE role='SUPPLIER';

SELECT username,role,site_scope,display_name FROM account WHERE role<>'TOURIST' ORDER BY site_scope,username;
SELECT username,role,account_type,site_scope FROM member ORDER BY id;
