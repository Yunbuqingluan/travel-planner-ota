-- M3 跨站主链路扩展脚本（在 02_platform_db.sql 之后执行）
USE platform_db;

-- 行为明细：四站上报的原始行为都落在这里，画像由它聚合
CREATE TABLE IF NOT EXISTS behavior_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  openid VARCHAR(64) NOT NULL,
  site VARCHAR(20) NOT NULL,
  event_type VARCHAR(30) NOT NULL,
  destination VARCHAR(50),
  ref_id BIGINT,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  KEY idx_openid (openid),
  KEY idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 佣金表增加幂等订单号与结算依据
ALTER TABLE commission
  ADD COLUMN order_no VARCHAR(64) NULL,
  ADD COLUMN openid VARCHAR(64) NULL,
  ADD COLUMN base_amount DECIMAL(10,2) DEFAULT 0,
  ADD COLUMN rate DECIMAL(5,2) DEFAULT 0,
  ADD UNIQUE KEY uk_order_no (order_no);

-- 广告事件增加单价，billed=1 表示该次曝光/点击已计费
ALTER TABLE ad_event
  ADD COLUMN unit_price DECIMAL(10,2) DEFAULT 0.05;

-- 补充多目的地推荐素材，供画像驱动推荐
INSERT INTO recommend_content(title,destination,site,ref_id,enabled) VALUES
('成都美食地图精选','成都','guide',2,1),
('三亚潜水Vlog·水下世界','三亚','vlog',2,1),
('凤凰机场接机实录','三亚','vlog',1,1),
('海棠湾亲子度假酒店','三亚','ota',4,1);
