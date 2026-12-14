-- OTA 订票库（演示数据丰富版）
DROP DATABASE IF EXISTS ota_db;
CREATE DATABASE ota_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ota_db;

CREATE TABLE product (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(200) NOT NULL,
  type VARCHAR(20) NOT NULL,
  city VARCHAR(50),
  price DECIMAL(10,2) NOT NULL,
  stock INT NOT NULL DEFAULT 0,
  status VARCHAR(10) NOT NULL DEFAULT 'ON',
  supplier_id BIGINT,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  openid VARCHAR(64) NOT NULL,
  product_id BIGINT NOT NULL,
  product_title VARCHAR(200),
  amount DECIMAL(10,2),
  status VARCHAR(20) NOT NULL DEFAULT 'SUCCESS',
  booked_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_openid_product (openid, product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE behavior_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  openid VARCHAR(64) NOT NULL,
  event_type VARCHAR(30) NOT NULL,
  destination VARCHAR(50),
  ref_id BIGINT,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE distribution_plan (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(200) NOT NULL,
  supplier_id BIGINT,
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO product(title,type,city,price,stock,status,supplier_id) VALUES
('亚龙湾海景酒店3晚套餐','HOTEL','三亚',1888.00,5,'ON',1),
('三亚潜水体验单人票','TICKET','三亚',398.00,3,'ON',1),
('凤凰机场接机专车','AIRPORT','三亚',88.00,10,'ON',1),
('海棠湾亲子度假酒店','HOTEL','三亚',2680.00,2,'ON',1),
('蜈支洲岛一日游套票','TICKET','三亚',568.00,8,'ON',1),
('亚龙湾热带天堂森林公园门票','TICKET','三亚',168.00,15,'ON',1),
('成都宽窄巷子美食套餐','FOOD','成都',288.00,12,'ON',2),
('九寨沟三日纯玩跟团','TOUR','成都',1580.00,6,'ON',2),
('成都大熊猫基地亲子票','TICKET','成都',228.00,20,'ON',2),
('丽江古城精品客栈2晚','HOTEL','丽江',988.00,7,'ON',3),
('玉龙雪山索道+蓝月谷','TICKET','丽江',468.00,9,'ON',3),
('大理洱海骑行一日游','TOUR','大理',328.00,11,'ON',3);
