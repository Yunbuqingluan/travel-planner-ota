-- 23 P0：媒体分成实时写入 + 分成比例可配置 + 变更留痕（幂等，22 之后执行）
USE platform_db;
SET NAMES utf8mb4;

-- 1. 结算配置补充：结算周期；比例沿用 MEDIA_SHARE_RATE
INSERT INTO settlement_config(config_key,config_value,remark)
SELECT 'SETTLE_CYCLE','MONTHLY','媒体分成结算周期 MONTHLY/WEEKLY/DAILY' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM settlement_config WHERE config_key='SETTLE_CYCLE');

-- 2. 配置变更留痕表
CREATE TABLE IF NOT EXISTS settlement_config_log (
  id BIGINT NOT NULL AUTO_INCREMENT,
  config_key VARCHAR(40) NOT NULL,
  old_value VARCHAR(40),
  new_value VARCHAR(40) NOT NULL,
  remark VARCHAR(200),
  updated_by VARCHAR(40),
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id), KEY idx_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分成配置变更记录';

-- 3. media_settlement 增加结算批次与结算状态，便于周期汇总/导出
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='media_settlement' AND column_name='settle_status');
SET @s=IF(@c=0,'ALTER TABLE media_settlement ADD COLUMN settle_status VARCHAR(12) NOT NULL DEFAULT ''PENDING'' COMMENT ''PENDING待结/SETTLED已结''', 'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='platform_db' AND table_name='media_settlement' AND column_name='batch_no');
SET @s=IF(@c=0,'ALTER TABLE media_settlement ADD COLUMN batch_no VARCHAR(40) NULL COMMENT ''结算批次号''', 'SELECT 1');
PREPARE st FROM @s; EXECUTE st; DEALLOCATE PREPARE st;

-- 4. 历史分成按当前配置比例重算（保持与实时口径一致）
UPDATE media_settlement s SET s.share_rate=(SELECT CAST(config_value AS DECIMAL(4,3)) FROM settlement_config WHERE config_key='MEDIA_SHARE_RATE' LIMIT 1),
  s.amount=ROUND(s.unit_price*(SELECT CAST(config_value AS DECIMAL(4,3)) FROM settlement_config WHERE config_key='MEDIA_SHARE_RATE' LIMIT 1),2);

SELECT config_key,config_value,remark FROM settlement_config;
SELECT site,COUNT(*) items,SUM(amount) amount FROM media_settlement GROUP BY site;
