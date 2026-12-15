-- 17 会员与画像可管理（幂等，16 之后执行）
USE platform_db;

-- 1. 账号启用状态（停用后无法登录；默认 ACTIVE）
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='account' AND column_name='status');
SET @sql=IF(@c=0, 'ALTER TABLE account ADD COLUMN status VARCHAR(10) NOT NULL DEFAULT ''ACTIVE'' COMMENT ''ACTIVE/DISABLED''', 'DO 0');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2. 画像维护审计字段
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='user_profile' AND column_name='updated_by');
SET @sql=IF(@c=0, 'ALTER TABLE user_profile ADD COLUMN updated_by VARCHAR(64) DEFAULT NULL COMMENT ''最后维护人''', 'DO 0');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='user_profile' AND column_name='remark');
SET @sql=IF(@c=0, 'ALTER TABLE user_profile ADD COLUMN remark VARCHAR(255) DEFAULT NULL COMMENT ''维护备注''', 'DO 0');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT COUNT(*) total_accounts, SUM(status='ACTIVE') active_accounts FROM account;
