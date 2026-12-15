-- 14 机票（FLIGHT）产品扩展：在 01~13 之后执行，可重复运行
-- 目标：让“搜三亚机票 + 订三亚酒店”的跨站旗舰示例可演示。
SET NAMES utf8mb4;

USE ota_db;

-- 1. 航班字段（逐列判断，兼容重复执行）
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='ota_db' AND table_name='product' AND column_name='departure_city');
SET @sql=IF(@c=0, 'ALTER TABLE product ADD COLUMN departure_city VARCHAR(50) NOT NULL DEFAULT ''''', 'DO 0');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='ota_db' AND table_name='product' AND column_name='arrival_city');
SET @sql=IF(@c=0, 'ALTER TABLE product ADD COLUMN arrival_city VARCHAR(50) NOT NULL DEFAULT ''''', 'DO 0');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='ota_db' AND table_name='product' AND column_name='flight_no');
SET @sql=IF(@c=0, 'ALTER TABLE product ADD COLUMN flight_no VARCHAR(30) NOT NULL DEFAULT ''''', 'DO 0');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='ota_db' AND table_name='product' AND column_name='depart_time');
SET @sql=IF(@c=0, 'ALTER TABLE product ADD COLUMN depart_time VARCHAR(20) NOT NULL DEFAULT ''''', 'DO 0');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @c=(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='ota_db' AND table_name='product' AND column_name='arrive_time');
SET @sql=IF(@c=0, 'ALTER TABLE product ADD COLUMN arrive_time VARCHAR(20) NOT NULL DEFAULT ''''', 'DO 0');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2. 航班数据：city 为到达城市，可与酒店/门票组合；按标题防重
INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc,departure_city,arrival_city,flight_no,depart_time,arrive_time)
SELECT '北京首都 - 三亚凤凰 · HU7291 直飞','FLIGHT','三亚',1280.00,32,'ON',1,'/ota/images/products/03-airport-transfer.jpg','每日航班','经济舱/公务舱','起飞前24小时可退改','含手提7kg、托运20kg','北京','三亚','HU7291','08:20','11:45' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) x WHERE x.title='北京首都 - 三亚凤凰 · HU7291 直飞');
INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc,departure_city,arrival_city,flight_no,depart_time,arrive_time)
SELECT '上海浦东 - 三亚凤凰 · CZ6745 直飞','FLIGHT','三亚',1080.00,28,'ON',1,'/ota/images/products/03-airport-transfer.jpg','每日航班','经济舱/公务舱','起飞前24小时可退改','含手提7kg、托运20kg','上海','三亚','CZ6745','10:15','13:30' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) x WHERE x.title='上海浦东 - 三亚凤凰 · CZ6745 直飞');
INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc,departure_city,arrival_city,flight_no,depart_time,arrive_time)
SELECT '广州白云 - 三亚凤凰 · MU5301 直飞','FLIGHT','三亚',760.00,40,'ON',1,'/ota/images/products/03-airport-transfer.jpg','每日航班','经济舱','起飞前24小时可退改','含手提7kg、托运20kg','广州','三亚','MU5301','13:40','15:10' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) x WHERE x.title='广州白云 - 三亚凤凰 · MU5301 直飞');
INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc,departure_city,arrival_city,flight_no,depart_time,arrive_time)
SELECT '杭州萧山 - 三亚凤凰 · HU7185 直飞','FLIGHT','三亚',1180.00,24,'ON',1,'/ota/images/products/03-airport-transfer.jpg','每日航班','经济舱/公务舱','起飞前24小时可退改','含手提7kg、托运20kg','杭州','三亚','HU7185','16:20','19:05' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) x WHERE x.title='杭州萧山 - 三亚凤凰 · HU7185 直飞');
INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc,departure_city,arrival_city,flight_no,depart_time,arrive_time)
SELECT '北京大兴 - 成都天府 · CA4187 直飞','FLIGHT','成都',980.00,30,'ON',2,'/ota/images/products/03-airport-transfer.jpg','每日航班','经济舱/公务舱','起飞前24小时可退改','含手提7kg、托运20kg','北京','成都','CA4187','09:00','12:15' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) x WHERE x.title='北京大兴 - 成都天府 · CA4187 直飞');
INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc,departure_city,arrival_city,flight_no,depart_time,arrive_time)
SELECT '上海虹桥 - 成都双流 · MU5401 直飞','FLIGHT','成都',890.00,26,'ON',2,'/ota/images/products/03-airport-transfer.jpg','每日航班','经济舱','起飞前24小时可退改','含手提7kg、托运20kg','上海','成都','MU5401','12:30','15:55' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) x WHERE x.title='上海虹桥 - 成都双流 · MU5401 直飞');
INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc,departure_city,arrival_city,flight_no,depart_time,arrive_time)
SELECT '广州白云 - 丽江三义 · CZ6789 直飞','FLIGHT','丽江',1120.00,22,'ON',3,'/ota/images/products/03-airport-transfer.jpg','每日航班','经济舱/公务舱','起飞前24小时可退改','含手提7kg、托运20kg','广州','丽江','CZ6789','08:50','11:40' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) x WHERE x.title='广州白云 - 丽江三义 · CZ6789 直飞');
INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc,departure_city,arrival_city,flight_no,depart_time,arrive_time)
SELECT '西安咸阳 - 丽江三义 · HO1234 直飞','FLIGHT','丽江',860.00,20,'ON',3,'/ota/images/products/03-airport-transfer.jpg','每日航班','经济舱','起飞前24小时可退改','含手提7kg、托运20kg','西安','丽江','HO1234','14:10','17:20' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) x WHERE x.title='西安咸阳 - 丽江三义 · HO1234 直飞');
INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc,departure_city,arrival_city,flight_no,depart_time,arrive_time)
SELECT '北京首都 - 厦门高崎 · MF8102 直飞','FLIGHT','厦门',1050.00,30,'ON',4,'/ota/images/products/03-airport-transfer.jpg','每日航班','经济舱/公务舱','起飞前24小时可退改','含手提7kg、托运20kg','北京','厦门','MF8102','07:40','10:55' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) x WHERE x.title='北京首都 - 厦门高崎 · MF8102 直飞');
INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc,departure_city,arrival_city,flight_no,depart_time,arrive_time)
SELECT '上海浦东 - 厦门高崎 · FM9268 直飞','FLIGHT','厦门',720.00,35,'ON',4,'/ota/images/products/03-airport-transfer.jpg','每日航班','经济舱','起飞前24小时可退改','含手提7kg、托运20kg','上海','厦门','FM9268','15:30','17:40' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) x WHERE x.title='上海浦东 - 厦门高崎 · FM9268 直飞');
INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc,departure_city,arrival_city,flight_no,depart_time,arrive_time)
SELECT '杭州萧山 - 桂林两江 · CA1823 直飞','FLIGHT','桂林',830.00,28,'ON',5,'/ota/images/products/03-airport-transfer.jpg','每日航班','经济舱','起飞前24小时可退改','含手提7kg、托运20kg','杭州','桂林','CA1823','11:20','14:10' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) x WHERE x.title='杭州萧山 - 桂林两江 · CA1823 直飞');
INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc,departure_city,arrival_city,flight_no,depart_time,arrive_time)
SELECT '广州白云 - 青岛胶东 · CZ3521 直飞','FLIGHT','青岛',960.00,32,'ON',6,'/ota/images/products/03-airport-transfer.jpg','每日航班','经济舱/公务舱','起飞前24小时可退改','含手提7kg、托运20kg','广州','青岛','CZ3521','16:50','20:05' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) x WHERE x.title='广州白云 - 青岛胶东 · CZ3521 直飞');

-- 3. 推荐素材补两条航班，使“机票 -> 酒店/内容”组合在推荐区也能出现
USE platform_db;
INSERT INTO recommend_content(title,destination,site,ref_id,enabled)
SELECT '北京飞三亚特价航班','三亚','ota',(SELECT id FROM ota_db.product WHERE flight_no='HU7291' LIMIT 1),1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM recommend_content) x WHERE x.title='北京飞三亚特价航班');
INSERT INTO recommend_content(title,destination,site,ref_id,enabled)
SELECT '上海飞厦门早班机','厦门','ota',(SELECT id FROM ota_db.product WHERE flight_no='FM9268' LIMIT 1),1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM recommend_content) x WHERE x.title='上海飞厦门早班机');

SELECT type,COUNT(*) FROM ota_db.product GROUP BY type;
SELECT id,title,type,city,departure_city,arrival_city,flight_no,depart_time,arrive_time FROM ota_db.product WHERE type='FLIGHT' ORDER BY id;
SELECT id,title,destination,site,ref_id FROM platform_db.recommend_content WHERE title LIKE '%航班%' OR title LIKE '%早班机%';
