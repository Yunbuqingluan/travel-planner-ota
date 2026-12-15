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
  cover_url VARCHAR(300),
  depart_date VARCHAR(40),
  specs VARCHAR(200),
  refund_rule VARCHAR(300),
  include_desc TEXT,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  openid VARCHAR(64) NOT NULL,
  product_id BIGINT NOT NULL,
  product_title VARCHAR(200),
  amount DECIMAL(10,2),
  qty INT NOT NULL DEFAULT 1,
  depart_date VARCHAR(40),
  specs VARCHAR(100),
  status VARCHAR(20) NOT NULL DEFAULT 'SUCCESS',
  booked_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  active_key VARCHAR(140) GENERATED ALWAYS AS (IF(status='SUCCESS', CONCAT(openid,'#',product_id), NULL)) STORED,
  UNIQUE KEY uk_active_order (active_key)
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

INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc) VALUES
('亚龙湾海景酒店3晚套餐','HOTEL','三亚',1888.00,5,'ON',1,'/ota/images/products/01-sanya-hotel.jpg','每日可订','海景大床房/双床房','入住前3天可免费取消','含双早、机场接送、海景下午茶'),
('三亚潜水体验单人票','TICKET','三亚',398.00,3,'ON',1,'/ota/images/products/02-sanya-diving.jpg','每日 09:00-15:00','成人票/儿童票','出行前1天可退，当天不可退','含潜水装备、教练指导、水下照片'),
('凤凰机场接机专车','AIRPORT','三亚',88.00,10,'ON',1,'/ota/images/products/03-airport-transfer.jpg','全天24小时','经济型/商务型','出发前2小时可免费取消','含司机接机、行李搬运、高速通行费'),
('海棠湾亲子度假酒店','HOTEL','三亚',2680.00,2,'ON',1,'/ota/images/products/04-hotel-family.jpg','每日可订','亲子套房/主题房','入住前5天可免费取消','含亲子乐园、双早、儿童礼包'),
('蜈支洲岛一日游套票','TICKET','三亚',568.00,8,'ON',1,'/ota/images/products/05-wuzhizhou-island.jpg','每日 08:30 发团','成人票/学生票','出行前1天可退','含往返船票、岛上门票、环岛观光车'),
('亚龙湾热带天堂森林公园门票','TICKET','三亚',168.00,15,'ON',1,'/ota/images/products/06-forest-park.jpg','每日 08:00-17:30','成人票/套票','未使用可退','含门票、观光车、玻璃栈道'),
('成都宽窄巷子美食套餐','FOOD','成都',288.00,12,'ON',2,'/ota/images/products/07-chengdu-food.jpg','每日 11:00-21:00','双人餐/四人餐','用餐前2小时可取消','含招牌火锅、小吃拼盘、饮品'),
('九寨沟三日纯玩跟团','TOUR','成都',1580.00,6,'ON',2,'/ota/images/products/08-jiuzhaigou.jpg','每周二/五发团','标准团/VIP团','出发前7天可免费取消','含往返交通、住宿、门票、导游'),
('成都大熊猫基地亲子票','TICKET','成都',228.00,20,'ON',2,'/ota/images/products/09-panda.jpg','每日 07:30-18:00','成人票/儿童票','未使用可退','含门票、观光车、科普手册'),
('丽江古城精品客栈2晚','HOTEL','丽江',988.00,7,'ON',3,'/ota/images/products/10-lijiang-inn.jpg','每日可订','大床房/庭院房','入住前3天可免费取消','含双早、古城接送、手绘地图'),
('玉龙雪山索道+蓝月谷','TICKET','丽江',468.00,9,'ON',3,'/ota/images/products/11-yulong-snow.jpg','每日 07:00-16:00','大索道/云杉坪','出行前1天可退','含索道票、景区交通、氧气瓶'),
('大理洱海骑行一日游','TOUR','大理',328.00,11,'ON',3,'/ota/images/products/12-erhai-cycling.jpg','每日 09:00 集合','单人/双人','出行前1天可退','含自行车、骑行装备、路餐、领队');
