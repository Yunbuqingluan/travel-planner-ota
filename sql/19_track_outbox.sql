-- 19 跨站上报本地补偿队列（幂等，18 之后执行）
-- 下单成功后上报平台行为是 fire-and-forget，失败即丢；本表先落本地，再由下次请求顺带重试。
USE ota_db;
CREATE TABLE IF NOT EXISTS track_outbox (
  id BIGINT NOT NULL AUTO_INCREMENT,
  payload TEXT NOT NULL COMMENT '待上报 JSON',
  status VARCHAR(10) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/SENT/FAILED',
  retries INT NOT NULL DEFAULT 0 COMMENT '已重试次数，最多 3 次',
  last_error VARCHAR(255) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  sent_at DATETIME DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='跨站上报补偿队列';

SELECT status,COUNT(*) FROM track_outbox GROUP BY status;
