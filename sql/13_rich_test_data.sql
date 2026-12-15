-- 13 丰富测试数据（在 01~12 之后执行，可重复运行）
-- 说明：只新增演示数据，不重建表；所有写入均做业务键防重或 INSERT IGNORE。
SET NAMES utf8mb4;

USE ota_db;
-- 1. OTA 产品：新增 24 条，覆盖多城市、多类型、售罄与下架状态
INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc)
SELECT '三亚湾日落海景公寓', 'HOTEL', '三亚', 698.00, 14, 'ON', 1, '/ota/images/products/01-sanya-hotel.jpg', '每日可订', '园景房/海景房', '入住前2天可免费取消', '含双早、海边散步路线' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) AS x WHERE x.title='三亚湾日落海景公寓');

INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc)
SELECT '亚龙湾森林徒步半日游', 'TOUR', '三亚', 258.00, 18, 'ON', 1, '/ota/images/products/06-forest-park.jpg', '每日 08:30 发团', '成人/亲子', '出发前1天可退', '含导游、景区门票、矿泉水' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) AS x WHERE x.title='亚龙湾森林徒步半日游');

INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc)
SELECT '三亚免税城穿梭巴士', 'AIRPORT', '三亚', 38.00, 30, 'ON', 1, '/ota/images/products/03-airport-transfer.jpg', '每小时一班', '单程/往返', '发车前30分钟可退', '含市区接送、行李存放' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) AS x WHERE x.title='三亚免税城穿梭巴士');

INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc)
SELECT '海棠湾儿童乐园亲子票', 'TICKET', '三亚', 328.00, 12, 'ON', 1, '/ota/images/products/04-hotel-family.jpg', '每日 09:00-18:00', '儿童票/亲子票', '未使用可退', '含乐园门票、亲子活动' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) AS x WHERE x.title='海棠湾儿童乐园亲子票');

INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc)
SELECT '成都锦里夜游美食套餐', 'FOOD', '成都', 198.00, 20, 'ON', 2, '/ota/images/products/07-chengdu-food.jpg', '每日 17:00-22:00', '双人餐/四人餐', '用餐前2小时可取消', '含小吃拼盘、甜品、饮品' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) AS x WHERE x.title='成都锦里夜游美食套餐');

INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc)
SELECT '成都都江堰一日游', 'TOUR', '成都', 368.00, 16, 'ON', 2, '/ota/images/products/08-jiuzhaigou.jpg', '每日 07:30 发团', '标准团/小团', '出发前2天可退', '含往返交通、门票、讲解' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) AS x WHERE x.title='成都都江堰一日游');

INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc)
SELECT '成都熊猫基地夜宿体验', 'TOUR', '成都', 588.00, 6, 'ON', 2, '/ota/images/products/09-panda.jpg', '每周六发团', '单人/亲子', '出发前3天可退', '含夜宿、科普课程、清晨观猫' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) AS x WHERE x.title='成都熊猫基地夜宿体验');

INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc)
SELECT '丽江束河古镇客栈', 'HOTEL', '丽江', 528.00, 13, 'ON', 3, '/ota/images/products/10-lijiang-inn.jpg', '每日可订', '大床房/双床房', '入住前2天可免费取消', '含双早、古镇接送' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) AS x WHERE x.title='丽江束河古镇客栈');

INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc)
SELECT '丽江拉市海骑马体验', 'TOUR', '丽江', 288.00, 15, 'ON', 3, '/ota/images/products/12-erhai-cycling.jpg', '每日 09:00-16:00', '单程/环湖', '出行前1天可退', '含马匹、装备、向导' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) AS x WHERE x.title='丽江拉市海骑马体验');

INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc)
SELECT '大理古城精品民宿', 'HOTEL', '大理', 458.00, 10, 'ON', 3, '/ota/images/products/10-lijiang-inn.jpg', '每日可订', '庭院房/城景房', '入住前3天可免费取消', '含双早、古城接驳' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) AS x WHERE x.title='大理古城精品民宿');

INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc)
SELECT '厦门环岛海景酒店2晚', 'HOTEL', '厦门', 1088.00, 16, 'ON', 4, '/ota/images/products/01-sanya-hotel.jpg', '每日可订', '海景房/亲子房', '入住前3天可免费取消', '含双早、环岛路骑行地图' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) AS x WHERE x.title='厦门环岛海景酒店2晚');

INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc)
SELECT '鼓浪屿一日游套票', 'TICKET', '厦门', 268.00, 22, 'ON', 4, '/ota/images/products/05-wuzhizhou-island.jpg', '每日 08:00 发船', '成人票/学生票', '出行前1天可退', '含往返船票、岛上联票' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) AS x WHERE x.title='鼓浪屿一日游套票');

INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc)
SELECT '杭州西湖亲子游船票', 'TICKET', '杭州', 158.00, 25, 'ON', 5, '/ota/images/products/12-erhai-cycling.jpg', '每日 08:30-17:00', '成人票/儿童票', '未使用可退', '含游船、湖心岛门票' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) AS x WHERE x.title='杭州西湖亲子游船票');

INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc)
SELECT '杭州灵隐寺+龙井茶园', 'TOUR', '杭州', 328.00, 14, 'ON', 5, '/ota/images/products/08-jiuzhaigou.jpg', '每日 08:00 发团', '标准团/小团', '出发前1天可退', '含门票、茶园参观、讲解' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) AS x WHERE x.title='杭州灵隐寺+龙井茶园');

INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc)
SELECT '西安城墙夜游门票', 'TICKET', '西安', 168.00, 20, 'ON', 6, '/ota/images/products/08-jiuzhaigou.jpg', '每日 18:00-22:00', '成人票/学生票', '未使用可退', '含门票、夜游导览图' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) AS x WHERE x.title='西安城墙夜游门票');

INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc)
SELECT '西安兵马俑半日游', 'TOUR', '西安', 398.00, 12, 'ON', 6, '/ota/images/products/09-panda.jpg', '每日 08:00/13:00', '标准团/小团', '出发前1天可退', '含往返交通、门票、讲解' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) AS x WHERE x.title='西安兵马俑半日游');

INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc)
SELECT '桂林漓江竹筏体验', 'TOUR', '桂林', 488.00, 9, 'ON', 1, '/ota/images/products/12-erhai-cycling.jpg', '每日 08:00-16:00', '双人筏/四人筏', '雨天可退', '含竹筏、救生装备、往返接驳' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) AS x WHERE x.title='桂林漓江竹筏体验');

INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc)
SELECT '青岛海鲜美食套餐', 'FOOD', '青岛', 238.00, 18, 'ON', 2, '/ota/images/products/07-chengdu-food.jpg', '每日 11:00-21:00', '双人餐/四人餐', '用餐前2小时可取消', '含海鲜拼盘、原浆啤酒' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) AS x WHERE x.title='青岛海鲜美食套餐');

INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc)
SELECT '青岛海边骑行一日游', 'TOUR', '青岛', 198.00, 21, 'ON', 3, '/ota/images/products/12-erhai-cycling.jpg', '每日 09:00 集合', '单人/双人', '出行前1天可退', '含自行车、骑行装备、领队' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) AS x WHERE x.title='青岛海边骑行一日游');

INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc)
SELECT '张家界天门山索道票', 'TICKET', '张家界', 528.00, 7, 'ON', 4, '/ota/images/products/11-yulong-snow.jpg', '每日 07:30-16:00', '成人票/套票', '未使用可退', '含索道票、景区交通' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) AS x WHERE x.title='张家界天门山索道票');

INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc)
SELECT '昆明滇池观海鸥', 'TOUR', '昆明', 188.00, 0, 'ON', 5, '/ota/images/products/05-wuzhizhou-island.jpg', '每日 09:00 发团', '成人/亲子', '出发前1天可退', '含观光车、鸥食、讲解' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) AS x WHERE x.title='昆明滇池观海鸥');

INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc)
SELECT '苏州园林夜游套票', 'TICKET', '苏州', 228.00, 11, 'ON', 6, '/ota/images/products/10-lijiang-inn.jpg', '每日 18:00-21:30', '成人票/亲子票', '未使用可退', '含夜游门票、评弹演出' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) AS x WHERE x.title='苏州园林夜游套票');

INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc)
SELECT '三亚潜水摄影跟拍服务', 'TOUR', '三亚', 388.00, 5, 'OFF', 1, '/ota/images/products/02-sanya-diving.jpg', '每日 10:00', '单人/双人', '出行前1天可退', '含水下摄影、电子版照片' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) AS x WHERE x.title='三亚潜水摄影跟拍服务');

INSERT INTO product(title,type,city,price,stock,status,supplier_id,cover_url,depart_date,specs,refund_rule,include_desc)
SELECT '成都火锅双人套餐（限时）', 'FOOD', '成都', 168.00, 0, 'OFF', 2, '/ota/images/products/07-chengdu-food.jpg', '限时下架', '双人餐', '不可退', '含锅底、荤素拼盘' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM product) AS x WHERE x.title='成都火锅双人套餐（限时）');

-- 2. OTA 订单：新增 22 条，含成功/取消/已完成，库存按快照初始化
INSERT INTO orders(openid,product_id,product_title,amount,qty,depart_date,specs,status,booked_at)
SELECT 'u_tourist02', (SELECT id FROM (SELECT id FROM product WHERE title='三亚湾日落海景公寓') t), '三亚湾日落海景公寓', 698.00, 1, '2026-12-20', '标准', 'SUCCESS', '2026-12-08 09:00:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM orders) AS x WHERE x.openid='u_tourist02' AND x.product_id=(SELECT id FROM (SELECT id FROM product WHERE title='三亚湾日落海景公寓') t));

INSERT INTO orders(openid,product_id,product_title,amount,qty,depart_date,specs,status,booked_at)
SELECT 'u_tourist03', (SELECT id FROM (SELECT id FROM product WHERE title='亚龙湾森林徒步半日游') t), '亚龙湾森林徒步半日游', 516.00, 2, '2026-12-21', '标准', 'SUCCESS', '2026-12-09 10:07:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM orders) AS x WHERE x.openid='u_tourist03' AND x.product_id=(SELECT id FROM (SELECT id FROM product WHERE title='亚龙湾森林徒步半日游') t));

INSERT INTO orders(openid,product_id,product_title,amount,qty,depart_date,specs,status,booked_at)
SELECT 'u_tourist04', (SELECT id FROM (SELECT id FROM product WHERE title='三亚免税城穿梭巴士') t), '三亚免税城穿梭巴士', 152.00, 4, '2026-12-22', '标准', 'SUCCESS', '2026-12-10 11:14:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM orders) AS x WHERE x.openid='u_tourist04' AND x.product_id=(SELECT id FROM (SELECT id FROM product WHERE title='三亚免税城穿梭巴士') t));

INSERT INTO orders(openid,product_id,product_title,amount,qty,depart_date,specs,status,booked_at)
SELECT 'u_tourist05', (SELECT id FROM (SELECT id FROM product WHERE title='海棠湾儿童乐园亲子票') t), '海棠湾儿童乐园亲子票', 328.00, 1, '2026-12-23', '标准', 'SUCCESS', '2026-12-11 12:21:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM orders) AS x WHERE x.openid='u_tourist05' AND x.product_id=(SELECT id FROM (SELECT id FROM product WHERE title='海棠湾儿童乐园亲子票') t));

INSERT INTO orders(openid,product_id,product_title,amount,qty,depart_date,specs,status,booked_at)
SELECT 'u_tourist06', (SELECT id FROM (SELECT id FROM product WHERE title='成都锦里夜游美食套餐') t), '成都锦里夜游美食套餐', 396.00, 2, '2026-12-24', '标准', 'SUCCESS', '2026-12-12 13:28:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM orders) AS x WHERE x.openid='u_tourist06' AND x.product_id=(SELECT id FROM (SELECT id FROM product WHERE title='成都锦里夜游美食套餐') t));

INSERT INTO orders(openid,product_id,product_title,amount,qty,depart_date,specs,status,booked_at)
SELECT 'u_tourist07', (SELECT id FROM (SELECT id FROM product WHERE title='成都都江堰一日游') t), '成都都江堰一日游', 368.00, 1, '2026-12-25', '标准', 'SUCCESS', '2026-12-13 14:35:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM orders) AS x WHERE x.openid='u_tourist07' AND x.product_id=(SELECT id FROM (SELECT id FROM product WHERE title='成都都江堰一日游') t));

INSERT INTO orders(openid,product_id,product_title,amount,qty,depart_date,specs,status,booked_at)
SELECT 'u_tourist08', (SELECT id FROM (SELECT id FROM product WHERE title='成都熊猫基地夜宿体验') t), '成都熊猫基地夜宿体验', 588.00, 1, '2026-12-26', '标准', 'SUCCESS', '2026-12-14 15:42:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM orders) AS x WHERE x.openid='u_tourist08' AND x.product_id=(SELECT id FROM (SELECT id FROM product WHERE title='成都熊猫基地夜宿体验') t));

INSERT INTO orders(openid,product_id,product_title,amount,qty,depart_date,specs,status,booked_at)
SELECT 'u_tourist09', (SELECT id FROM (SELECT id FROM product WHERE title='丽江束河古镇客栈') t), '丽江束河古镇客栈', 1056.00, 2, '2026-12-27', '标准', 'SUCCESS', '2026-12-15 16:49:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM orders) AS x WHERE x.openid='u_tourist09' AND x.product_id=(SELECT id FROM (SELECT id FROM product WHERE title='丽江束河古镇客栈') t));

INSERT INTO orders(openid,product_id,product_title,amount,qty,depart_date,specs,status,booked_at)
SELECT 'u_tourist10', (SELECT id FROM (SELECT id FROM product WHERE title='丽江拉市海骑马体验') t), '丽江拉市海骑马体验', 288.00, 1, '2026-12-20', '标准', 'SUCCESS', '2026-12-08 17:56:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM orders) AS x WHERE x.openid='u_tourist10' AND x.product_id=(SELECT id FROM (SELECT id FROM product WHERE title='丽江拉市海骑马体验') t));

INSERT INTO orders(openid,product_id,product_title,amount,qty,depart_date,specs,status,booked_at)
SELECT 'u_tourist11', (SELECT id FROM (SELECT id FROM product WHERE title='大理古城精品民宿') t), '大理古城精品民宿', 458.00, 1, '2026-12-21', '标准', 'SUCCESS', '2026-12-09 18:03:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM orders) AS x WHERE x.openid='u_tourist11' AND x.product_id=(SELECT id FROM (SELECT id FROM product WHERE title='大理古城精品民宿') t));

INSERT INTO orders(openid,product_id,product_title,amount,qty,depart_date,specs,status,booked_at)
SELECT 'u_tourist12', (SELECT id FROM (SELECT id FROM product WHERE title='厦门环岛海景酒店2晚') t), '厦门环岛海景酒店2晚', 2176.00, 2, '2026-12-22', '标准', 'SUCCESS', '2026-12-10 09:10:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM orders) AS x WHERE x.openid='u_tourist12' AND x.product_id=(SELECT id FROM (SELECT id FROM product WHERE title='厦门环岛海景酒店2晚') t));

INSERT INTO orders(openid,product_id,product_title,amount,qty,depart_date,specs,status,booked_at)
SELECT 'u_tourist13', (SELECT id FROM (SELECT id FROM product WHERE title='鼓浪屿一日游套票') t), '鼓浪屿一日游套票', 268.00, 1, '2026-12-23', '标准', 'SUCCESS', '2026-12-11 10:17:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM orders) AS x WHERE x.openid='u_tourist13' AND x.product_id=(SELECT id FROM (SELECT id FROM product WHERE title='鼓浪屿一日游套票') t));

INSERT INTO orders(openid,product_id,product_title,amount,qty,depart_date,specs,status,booked_at)
SELECT 'u_tourist14', (SELECT id FROM (SELECT id FROM product WHERE title='杭州西湖亲子游船票') t), '杭州西湖亲子游船票', 474.00, 3, '2026-12-24', '标准', 'SUCCESS', '2026-12-12 11:24:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM orders) AS x WHERE x.openid='u_tourist14' AND x.product_id=(SELECT id FROM (SELECT id FROM product WHERE title='杭州西湖亲子游船票') t));

INSERT INTO orders(openid,product_id,product_title,amount,qty,depart_date,specs,status,booked_at)
SELECT 'u_tourist15', (SELECT id FROM (SELECT id FROM product WHERE title='杭州灵隐寺+龙井茶园') t), '杭州灵隐寺+龙井茶园', 328.00, 1, '2026-12-25', '标准', 'SUCCESS', '2026-12-13 12:31:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM orders) AS x WHERE x.openid='u_tourist15' AND x.product_id=(SELECT id FROM (SELECT id FROM product WHERE title='杭州灵隐寺+龙井茶园') t));

INSERT INTO orders(openid,product_id,product_title,amount,qty,depart_date,specs,status,booked_at)
SELECT 'u_tourist16', (SELECT id FROM (SELECT id FROM product WHERE title='西安城墙夜游门票') t), '西安城墙夜游门票', 336.00, 2, '2026-12-26', '标准', 'SUCCESS', '2026-12-14 13:38:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM orders) AS x WHERE x.openid='u_tourist16' AND x.product_id=(SELECT id FROM (SELECT id FROM product WHERE title='西安城墙夜游门票') t));

INSERT INTO orders(openid,product_id,product_title,amount,qty,depart_date,specs,status,booked_at)
SELECT 'u_tourist17', (SELECT id FROM (SELECT id FROM product WHERE title='西安兵马俑半日游') t), '西安兵马俑半日游', 398.00, 1, '2026-12-27', '标准', 'SUCCESS', '2026-12-15 14:45:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM orders) AS x WHERE x.openid='u_tourist17' AND x.product_id=(SELECT id FROM (SELECT id FROM product WHERE title='西安兵马俑半日游') t));

INSERT INTO orders(openid,product_id,product_title,amount,qty,depart_date,specs,status,booked_at)
SELECT 'u_tourist18', (SELECT id FROM (SELECT id FROM product WHERE title='桂林漓江竹筏体验') t), '桂林漓江竹筏体验', 488.00, 1, '2026-12-20', '标准', 'SUCCESS', '2026-12-08 15:52:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM orders) AS x WHERE x.openid='u_tourist18' AND x.product_id=(SELECT id FROM (SELECT id FROM product WHERE title='桂林漓江竹筏体验') t));

INSERT INTO orders(openid,product_id,product_title,amount,qty,depart_date,specs,status,booked_at)
SELECT 'u_tourist19', (SELECT id FROM (SELECT id FROM product WHERE title='青岛海鲜美食套餐') t), '青岛海鲜美食套餐', 476.00, 2, '2026-12-21', '标准', 'SUCCESS', '2026-12-09 16:59:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM orders) AS x WHERE x.openid='u_tourist19' AND x.product_id=(SELECT id FROM (SELECT id FROM product WHERE title='青岛海鲜美食套餐') t));

INSERT INTO orders(openid,product_id,product_title,amount,qty,depart_date,specs,status,booked_at)
SELECT 'u_tourist20', (SELECT id FROM (SELECT id FROM product WHERE title='青岛海边骑行一日游') t), '青岛海边骑行一日游', 198.00, 1, '2026-12-22', '标准', 'CANCELLED', '2026-12-10 17:06:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM orders) AS x WHERE x.openid='u_tourist20' AND x.product_id=(SELECT id FROM (SELECT id FROM product WHERE title='青岛海边骑行一日游') t));

INSERT INTO orders(openid,product_id,product_title,amount,qty,depart_date,specs,status,booked_at)
SELECT 'u_tourist01', (SELECT id FROM (SELECT id FROM product WHERE title='张家界天门山索道票') t), '张家界天门山索道票', 528.00, 1, '2026-12-23', '标准', 'CANCELLED', '2026-12-11 18:13:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM orders) AS x WHERE x.openid='u_tourist01' AND x.product_id=(SELECT id FROM (SELECT id FROM product WHERE title='张家界天门山索道票') t));

INSERT INTO orders(openid,product_id,product_title,amount,qty,depart_date,specs,status,booked_at)
SELECT 'u_tourist03', (SELECT id FROM (SELECT id FROM product WHERE title='丽江古城精品客栈2晚') t), '丽江古城精品客栈2晚', 1976.00, 2, '2026-12-24', '标准', 'FINISHED', '2026-12-12 09:20:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM orders) AS x WHERE x.openid='u_tourist03' AND x.product_id=(SELECT id FROM (SELECT id FROM product WHERE title='丽江古城精品客栈2晚') t));

INSERT INTO orders(openid,product_id,product_title,amount,qty,depart_date,specs,status,booked_at)
SELECT 'u_tourist04', (SELECT id FROM (SELECT id FROM product WHERE title='玉龙雪山索道+蓝月谷') t), '玉龙雪山索道+蓝月谷', 468.00, 1, '2026-12-25', '标准', 'SUCCESS', '2026-12-13 10:27:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM orders) AS x WHERE x.openid='u_tourist04' AND x.product_id=(SELECT id FROM (SELECT id FROM product WHERE title='玉龙雪山索道+蓝月谷') t));

-- 3. OTA 行为/收藏/足迹与站点分销计划
INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist01', 'VIEW', '三亚', 14, '2026-12-09 10:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist01' AND x.event_type='VIEW' AND x.destination='三亚' AND x.ref_id=14);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist01', 'SEARCH', '三亚', 16, '2026-12-10 10:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist01' AND x.event_type='SEARCH' AND x.destination='三亚' AND x.ref_id=16);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist02', 'VIEW', '三亚', 15, '2026-12-10 11:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist02' AND x.event_type='VIEW' AND x.destination='三亚' AND x.ref_id=15);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist02', 'SEARCH', '三亚', 17, '2026-12-11 11:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist02' AND x.event_type='SEARCH' AND x.destination='三亚' AND x.ref_id=17);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist03', 'VIEW', '三亚', 16, '2026-12-11 12:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist03' AND x.event_type='VIEW' AND x.destination='三亚' AND x.ref_id=16);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist03', 'SEARCH', '三亚', 18, '2026-12-12 12:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist03' AND x.event_type='SEARCH' AND x.destination='三亚' AND x.ref_id=18);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist04', 'VIEW', '成都', 17, '2026-12-12 13:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist04' AND x.event_type='VIEW' AND x.destination='成都' AND x.ref_id=17);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist04', 'SEARCH', '成都', 19, '2026-12-13 13:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist04' AND x.event_type='SEARCH' AND x.destination='成都' AND x.ref_id=19);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist05', 'VIEW', '成都', 18, '2026-12-13 14:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist05' AND x.event_type='VIEW' AND x.destination='成都' AND x.ref_id=18);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist05', 'SEARCH', '成都', 20, '2026-12-14 14:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist05' AND x.event_type='SEARCH' AND x.destination='成都' AND x.ref_id=20);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist06', 'VIEW', '成都', 19, '2026-12-14 15:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist06' AND x.event_type='VIEW' AND x.destination='成都' AND x.ref_id=19);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist06', 'SEARCH', '成都', 21, '2026-12-09 15:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist06' AND x.event_type='SEARCH' AND x.destination='成都' AND x.ref_id=21);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist07', 'VIEW', '丽江', 20, '2026-12-08 16:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist07' AND x.event_type='VIEW' AND x.destination='丽江' AND x.ref_id=20);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist07', 'SEARCH', '丽江', 22, '2026-12-10 16:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist07' AND x.event_type='SEARCH' AND x.destination='丽江' AND x.ref_id=22);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist08', 'VIEW', '丽江', 21, '2026-12-09 17:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist08' AND x.event_type='VIEW' AND x.destination='丽江' AND x.ref_id=21);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist08', 'SEARCH', '丽江', 23, '2026-12-11 17:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist08' AND x.event_type='SEARCH' AND x.destination='丽江' AND x.ref_id=23);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist09', 'VIEW', '大理', 22, '2026-12-10 18:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist09' AND x.event_type='VIEW' AND x.destination='大理' AND x.ref_id=22);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist09', 'SEARCH', '大理', 24, '2026-12-12 18:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist09' AND x.event_type='SEARCH' AND x.destination='大理' AND x.ref_id=24);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist10', 'VIEW', '厦门', 23, '2026-12-11 09:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist10' AND x.event_type='VIEW' AND x.destination='厦门' AND x.ref_id=23);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist10', 'SEARCH', '厦门', 25, '2026-12-13 09:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist10' AND x.event_type='SEARCH' AND x.destination='厦门' AND x.ref_id=25);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist11', 'VIEW', '厦门', 24, '2026-12-12 10:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist11' AND x.event_type='VIEW' AND x.destination='厦门' AND x.ref_id=24);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist11', 'SEARCH', '厦门', 26, '2026-12-14 10:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist11' AND x.event_type='SEARCH' AND x.destination='厦门' AND x.ref_id=26);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist12', 'VIEW', '杭州', 25, '2026-12-13 11:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist12' AND x.event_type='VIEW' AND x.destination='杭州' AND x.ref_id=25);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist12', 'SEARCH', '杭州', 27, '2026-12-09 11:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist12' AND x.event_type='SEARCH' AND x.destination='杭州' AND x.ref_id=27);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist13', 'VIEW', '杭州', 26, '2026-12-14 12:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist13' AND x.event_type='VIEW' AND x.destination='杭州' AND x.ref_id=26);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist13', 'SEARCH', '杭州', 28, '2026-12-10 12:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist13' AND x.event_type='SEARCH' AND x.destination='杭州' AND x.ref_id=28);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist14', 'VIEW', '西安', 27, '2026-12-08 13:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist14' AND x.event_type='VIEW' AND x.destination='西安' AND x.ref_id=27);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist14', 'SEARCH', '西安', 29, '2026-12-11 13:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist14' AND x.event_type='SEARCH' AND x.destination='西安' AND x.ref_id=29);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist15', 'VIEW', '西安', 28, '2026-12-09 14:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist15' AND x.event_type='VIEW' AND x.destination='西安' AND x.ref_id=28);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist15', 'SEARCH', '西安', 30, '2026-12-12 14:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist15' AND x.event_type='SEARCH' AND x.destination='西安' AND x.ref_id=30);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist16', 'VIEW', '桂林', 29, '2026-12-10 15:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist16' AND x.event_type='VIEW' AND x.destination='桂林' AND x.ref_id=29);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist16', 'SEARCH', '桂林', 31, '2026-12-13 15:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist16' AND x.event_type='SEARCH' AND x.destination='桂林' AND x.ref_id=31);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist17', 'VIEW', '青岛', 30, '2026-12-11 16:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist17' AND x.event_type='VIEW' AND x.destination='青岛' AND x.ref_id=30);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist17', 'SEARCH', '青岛', 32, '2026-12-14 16:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist17' AND x.event_type='SEARCH' AND x.destination='青岛' AND x.ref_id=32);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist18', 'VIEW', '青岛', 31, '2026-12-12 17:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist18' AND x.event_type='VIEW' AND x.destination='青岛' AND x.ref_id=31);

INSERT INTO behavior_log(openid,event_type,destination,ref_id,created_at)
SELECT 'u_tourist18', 'SEARCH', '青岛', 15, '2026-12-09 17:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist18' AND x.event_type='SEARCH' AND x.destination='青岛' AND x.ref_id=15);

INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist01',14,'2026-12-11 10:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist02',15,'2026-12-12 10:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist03',16,'2026-12-13 10:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist04',17,'2026-12-14 10:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist05',18,'2026-12-10 10:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist06',19,'2026-12-11 10:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist07',20,'2026-12-12 10:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist08',21,'2026-12-13 10:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist09',22,'2026-12-14 10:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist10',23,'2026-12-10 10:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist11',24,'2026-12-11 10:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist12',25,'2026-12-12 10:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist13',26,'2026-12-13 10:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist14',27,'2026-12-14 10:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist15',28,'2026-12-10 10:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist16',29,'2026-12-11 10:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist17',30,'2026-12-12 10:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist18',31,'2026-12-13 10:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist19',32,'2026-12-14 10:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist20',13,'2026-12-10 10:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist01',14,'2026-12-11 10:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist02',15,'2026-12-12 10:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist01',14,'2026-12-10 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist02',15,'2026-12-11 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist03',16,'2026-12-12 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist04',17,'2026-12-13 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist05',18,'2026-12-14 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist06',19,'2026-12-09 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist07',20,'2026-12-10 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist08',21,'2026-12-11 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist09',22,'2026-12-12 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist10',23,'2026-12-13 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist11',24,'2026-12-14 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist12',25,'2026-12-09 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist13',26,'2026-12-10 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist14',27,'2026-12-11 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist15',28,'2026-12-12 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist16',29,'2026-12-13 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist17',30,'2026-12-14 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist18',31,'2026-12-09 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist19',32,'2026-12-10 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist20',33,'2026-12-11 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist01',34,'2026-12-12 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist02',13,'2026-12-13 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist03',14,'2026-12-14 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist04',15,'2026-12-09 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist05',16,'2026-12-10 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist06',17,'2026-12-11 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist07',18,'2026-12-12 11:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist08',19,'2026-12-13 11:00:00');
INSERT INTO distribution_plan(title,supplier_id,status)
SELECT '厦门海岛资源联合投放', 4, 'PENDING' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM distribution_plan) AS x WHERE x.title='厦门海岛资源联合投放');

INSERT INTO distribution_plan(title,supplier_id,status)
SELECT '杭州亲子游资源合作', 5, 'APPROVED' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM distribution_plan) AS x WHERE x.title='杭州亲子游资源合作');

INSERT INTO distribution_plan(title,supplier_id,status)
SELECT '西安夜游门票投放', 6, 'APPROVED' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM distribution_plan) AS x WHERE x.title='西安夜游门票投放');

INSERT INTO distribution_plan(title,supplier_id,status)
SELECT '桂林山水淡季推广', 1, 'PENDING' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM distribution_plan) AS x WHERE x.title='桂林山水淡季推广');

INSERT INTO distribution_plan(title,supplier_id,status)
SELECT '青岛美食季资源合作', 2, 'REJECTED' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM distribution_plan) AS x WHERE x.title='青岛美食季资源合作');

INSERT INTO distribution_plan(title,supplier_id,status)
SELECT '大理民宿内容共创', 3, 'PENDING' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM distribution_plan) AS x WHERE x.title='大理民宿内容共创');


USE guide_db;
-- 4. 攻略：新增 12 篇（11 篇发布、1 篇草稿）
INSERT INTO content(title,summary,body,destination,cover_url,author_name,duration,view_count,status)
SELECT '厦门环岛路骑行指南', '沿着海岸线把城市骑成一张明信片', '<h3>行程亮点</h3><p>从白城沙滩出发，沿环岛路一路向东，海堤与木栈道交替出现。</p><h3>实用建议</h3><p>清晨光线柔和，午后注意防晒；共享单车适合短途，长线建议租借专业车辆。</p><h3>小结</h3><p>适合安排半天，中途在曾厝垵补给。</p>', '厦门', '/guide/images/covers/01-sanya-hotel.jpg', '海风旅行家', '10分钟', 8600, 'PUBLISHED' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM content) AS x WHERE x.title='厦门环岛路骑行指南');

INSERT INTO content(title,summary,body,destination,cover_url,author_name,duration,view_count,status)
SELECT '鼓浪屿一日慢游攻略', '避开人潮的小岛路线', '<h3>行程亮点</h3><p>早班船上岛，先走笔山路与日光岩，再回到龙头路吃小吃。</p><h3>实用建议</h3><p>船票提前预约，穿舒适鞋；岛上台阶较多，行李尽量轻便。</p><h3>小结</h3><p>把午后留给海边长椅，别把行程排得太满。</p>', '厦门', '/guide/images/covers/05-wuzhizhou-island.jpg', '小岛记录者', '12分钟', 11200, 'PUBLISHED' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM content) AS x WHERE x.title='鼓浪屿一日慢游攻略');

INSERT INTO content(title,summary,body,destination,cover_url,author_name,duration,view_count,status)
SELECT '杭州西湖慢游指南', '断桥、苏堤与一杯龙井', '<h3>行程亮点</h3><p>断桥出发，沿白堤到孤山，再走苏堤看湖面层次。</p><h3>实用建议</h3><p>周末人流大，建议早上七点前到达；游船与步行可以组合。</p><h3>小结</h3><p>西湖适合慢慢走，半天只能看精华。</p>', '杭州', '/guide/images/covers/12-erhai-cycling.jpg', '江南漫步', '9分钟', 9700, 'PUBLISHED' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM content) AS x WHERE x.title='杭州西湖慢游指南');

INSERT INTO content(title,summary,body,destination,cover_url,author_name,duration,view_count,status)
SELECT '杭州亲子茶园体验记', '龙井村里的半日自然课', '<h3>行程亮点</h3><p>茶园坡度平缓，适合带孩子认识采茶与冲泡过程。</p><h3>实用建议</h3><p>提前联系茶农家，确认体验时段；山里温差明显，带件薄外套。</p><h3>小结</h3><p>把茶文化变成一次轻松的户外活动。</p>', '杭州', '/guide/images/covers/08-jiuzhaigou.jpg', '亲子出行笔记', '8分钟', 5400, 'PUBLISHED' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM content) AS x WHERE x.title='杭州亲子茶园体验记');

INSERT INTO content(title,summary,body,destination,cover_url,author_name,duration,view_count,status)
SELECT '西安城墙夜游攻略', '灯光亮起时的古城行走路线', '<h3>行程亮点</h3><p>永宁门上城墙，租车骑行一圈，夜景与鼓楼遥相呼应。</p><h3>实用建议</h3><p>夜间风大，注意保暖；骑行遵守景区限速，拍照时先停车。</p><h3>小结</h3><p>夜游比白天更有气氛，适合安排在晚餐后。</p>', '西安', '/guide/images/covers/08-jiuzhaigou.jpg', '长安夜行', '7分钟', 13400, 'PUBLISHED' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM content) AS x WHERE x.title='西安城墙夜游攻略');

INSERT INTO content(title,summary,body,destination,cover_url,author_name,duration,view_count,status)
SELECT '兵马俑半日游避坑指南', '看懂一号坑的正确方式', '<h3>行程亮点</h3><p>先一号坑再三号坑，最后看铜车马展厅，动线更顺。</p><h3>实用建议</h3><p>请正规讲解或使用官方导览；景区较大，穿舒适鞋并备水。</p><h3>小结</h3><p>讲解决定体验，别只拍照打卡。</p>', '西安', '/guide/images/covers/09-panda.jpg', '历史爱好者', '11分钟', 10100, 'PUBLISHED' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM content) AS x WHERE x.title='兵马俑半日游避坑指南');

INSERT INTO content(title,summary,body,destination,cover_url,author_name,duration,view_count,status)
SELECT '桂林漓江竹筏实拍攻略', '山水画卷里的一段慢漂', '<h3>行程亮点</h3><p>从杨堤到兴坪是经典段落，沿途山峰层层展开。</p><h3>实用建议</h3><p>关注水位与天气，雨天可能停漂；救生衣必须穿好。</p><h3>小结</h3><p>全程约四小时，记得带防晒与少量补给。</p>', '桂林', '/guide/images/covers/12-erhai-cycling.jpg', '山水之间', '10分钟', 7800, 'PUBLISHED' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM content) AS x WHERE x.title='桂林漓江竹筏实拍攻略');

INSERT INTO content(title,summary,body,destination,cover_url,author_name,duration,view_count,status)
SELECT '青岛海边骑行日记', '从栈桥到奥帆中心的蓝色海岸', '<h3>行程亮点</h3><p>沿海岸线骑行，栈桥、八大关、五四广场依次串起。</p><h3>实用建议</h3><p>海风大，注意保暖；部分路段人多，控制速度。</p><h3>小结</h3><p>傍晚骑行最舒服，灯光亮起后更适合拍照。</p>', '青岛', '/guide/images/covers/12-erhai-cycling.jpg', '海边骑士', '8分钟', 6400, 'PUBLISHED' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM content) AS x WHERE x.title='青岛海边骑行日记');

INSERT INTO content(title,summary,body,destination,cover_url,author_name,duration,view_count,status)
SELECT '青岛海鲜点餐手册', '本地人常用的点单思路', '<h3>行程亮点</h3><p>先看时价再点单，贝类与海鲜面适合入门。</p><h3>实用建议</h3><p>问清计价单位和加工费；肠胃敏感者少量尝试。</p><h3>小结</h3><p>明码标价的店更省心，别只看门口招牌。</p>', '青岛', '/guide/images/covers/07-chengdu-food.jpg', '吃货小林', '6分钟', 8900, 'PUBLISHED' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM content) AS x WHERE x.title='青岛海鲜点餐手册');

INSERT INTO content(title,summary,body,destination,cover_url,author_name,duration,view_count,status)
SELECT '张家界天门山路线全解', '索道、玻璃栈道与山顶环线', '<h3>行程亮点</h3><p>索道上山后按西线玻璃栈道、天门洞顺序游览。</p><h3>实用建议</h3><p>索道票提前预约，山顶雾气变化快，注意防滑。</p><h3>小结</h3><p>体力一般可选择半程，量力而行。</p>', '张家界', '/guide/images/covers/11-yulong-snow.jpg', '山野记录', '13分钟', 12600, 'PUBLISHED' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM content) AS x WHERE x.title='张家界天门山路线全解');

INSERT INTO content(title,summary,body,destination,cover_url,author_name,duration,view_count,status)
SELECT '苏州园林夜游笔记', '留园与山塘街的另一种打开方式', '<h3>行程亮点</h3><p>白天看留园细节，晚上到山塘街听评弹，节奏刚好。</p><h3>实用建议</h3><p>园林狭窄处注意礼让；夜游需提前确认开放时段。</p><h3>小结</h3><p>苏州适合慢节奏，别一天塞太多园林。</p>', '苏州', '/guide/images/covers/10-lijiang-inn.jpg', '江南小满', '9分钟', 7200, 'PUBLISHED' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM content) AS x WHERE x.title='苏州园林夜游笔记');

INSERT INTO content(title,summary,body,destination,cover_url,author_name,duration,view_count,status)
SELECT '昆明滇池观鸥季节表', '什么时候去、在哪里拍最合适', '<h3>行程亮点</h3><p>冬季海鸥集中，滇池海埂大坝是经典观测点。</p><h3>实用建议</h3><p>不要投喂自带食物，按现场指引购买专用鸥食。</p><h3>小结</h3><p>草稿待补充每月观测记录。</p>', '昆明', '/guide/images/covers/05-wuzhizhou-island.jpg', '春城漫步', '7分钟', 4300, 'DRAFT' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM content) AS x WHERE x.title='昆明滇池观鸥季节表');

INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist01',10,'2026-12-11 12:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist02',11,'2026-12-12 12:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist03',12,'2026-12-13 12:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist04',13,'2026-12-14 12:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist05',14,'2026-12-10 12:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist06',15,'2026-12-11 12:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist07',16,'2026-12-12 12:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist08',17,'2026-12-13 12:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist09',18,'2026-12-14 12:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist10',19,'2026-12-10 12:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist11',20,'2026-12-11 12:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist12',9,'2026-12-12 12:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist13',10,'2026-12-13 12:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist14',11,'2026-12-14 12:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist15',12,'2026-12-10 12:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist16',13,'2026-12-11 12:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist17',14,'2026-12-12 12:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist18',15,'2026-12-13 12:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist19',16,'2026-12-14 12:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist20',17,'2026-12-10 12:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist01',10,'2026-12-10 13:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist02',11,'2026-12-11 13:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist03',12,'2026-12-12 13:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist04',13,'2026-12-13 13:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist05',14,'2026-12-14 13:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist06',15,'2026-12-09 13:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist07',16,'2026-12-10 13:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist08',17,'2026-12-11 13:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist09',18,'2026-12-12 13:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist10',19,'2026-12-13 13:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist11',20,'2026-12-14 13:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist12',9,'2026-12-09 13:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist13',10,'2026-12-10 13:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist14',11,'2026-12-11 13:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist15',12,'2026-12-12 13:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist16',13,'2026-12-13 13:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist17',14,'2026-12-14 13:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist18',15,'2026-12-09 13:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist19',16,'2026-12-10 13:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist20',17,'2026-12-11 13:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist01',18,'2026-12-12 13:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist02',19,'2026-12-13 13:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist03',20,'2026-12-14 13:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist04',9,'2026-12-09 13:00:00');

USE vlog_db;
-- 5. Vlog：新增 10 条；B 站播放源复用 04 脚本中已验证有效的 BV 号
INSERT INTO content(title,summary,body,video_url,destination,cover_url,author_name,duration,view_count,status)
SELECT '三亚湾日落公寓实拍｜阳台就是海', '傍晚的海面和社区周边散步', '<h3>行程亮点</h3><p>镜头路线</p><h3>实用建议</h3><p>拍摄提示</p><h3>小结</h3><p>观后小结</p>', 'https://player.bilibili.com/player.html?bvid=BV13h5Kz4EfC&page=1&high_quality=1', '三亚', '/vlog/images/covers/01-sanya-hotel.jpg', '海风旅行家', '7分钟', 9200, 'PUBLISHED' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM content) AS x WHERE x.title='三亚湾日落公寓实拍｜阳台就是海');

INSERT INTO content(title,summary,body,video_url,destination,cover_url,author_name,duration,view_count,status)
SELECT '亚龙湾森林徒步｜半日路线记录', '从入口到观景台的完整路线', '<h3>行程亮点</h3><p>镜头路线</p><h3>实用建议</h3><p>拍摄提示</p><h3>小结</h3><p>观后小结</p>', 'https://player.bilibili.com/player.html?bvid=BV13h5Kz4EfC&page=1&high_quality=1', '三亚', '/vlog/images/covers/06-forest-park.jpg', '山野记录', '8分钟', 6800, 'PUBLISHED' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM content) AS x WHERE x.title='亚龙湾森林徒步｜半日路线记录');

INSERT INTO content(title,summary,body,video_url,destination,cover_url,author_name,duration,view_count,status)
SELECT '成都锦里夜游｜小吃一路吃到底', '灯亮起来之后的街巷烟火气', '<h3>行程亮点</h3><p>镜头路线</p><h3>实用建议</h3><p>拍摄提示</p><h3>小结</h3><p>观后小结</p>', 'https://player.bilibili.com/player.html?bvid=BV1tbGgz4EST&page=1&high_quality=1', '成都', '/vlog/images/covers/07-chengdu-food.jpg', '吃货小林', '9分钟', 11800, 'PUBLISHED' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM content) AS x WHERE x.title='成都锦里夜游｜小吃一路吃到底');

INSERT INTO content(title,summary,body,video_url,destination,cover_url,author_name,duration,view_count,status)
SELECT '丽江束河古镇清晨散步', '比大研古城更安静的早晨', '<h3>行程亮点</h3><p>镜头路线</p><h3>实用建议</h3><p>拍摄提示</p><h3>小结</h3><p>观后小结</p>', 'https://player.bilibili.com/player.html?bvid=BV1XvdxYgEkX&page=1&high_quality=1', '丽江', '/vlog/images/covers/10-lijiang-inn.jpg', '丽江慢游', '6分钟', 7600, 'PUBLISHED' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM content) AS x WHERE x.title='丽江束河古镇清晨散步');

INSERT INTO content(title,summary,body,video_url,destination,cover_url,author_name,duration,view_count,status)
SELECT '大理古城民宿院子的一天', '在庭院里喝茶、发呆与看云', '<h3>行程亮点</h3><p>镜头路线</p><h3>实用建议</h3><p>拍摄提示</p><h3>小结</h3><p>观后小结</p>', 'https://player.bilibili.com/player.html?bvid=BV1yb421H7uu&page=1&high_quality=1', '大理', '/vlog/images/covers/10-lijiang-inn.jpg', '风之旅人', '8分钟', 5900, 'PUBLISHED' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM content) AS x WHERE x.title='大理古城民宿院子的一天');

INSERT INTO content(title,summary,body,video_url,destination,cover_url,author_name,duration,view_count,status)
SELECT '厦门环岛路骑行｜海风一路', '从白城沙滩到曾厝垵的骑行记录', '<h3>行程亮点</h3><p>镜头路线</p><h3>实用建议</h3><p>拍摄提示</p><h3>小结</h3><p>观后小结</p>', 'https://player.bilibili.com/player.html?bvid=BV11MVoznECs&page=1&high_quality=1', '厦门', '/vlog/images/covers/01-sanya-hotel.jpg', '海边骑士', '10分钟', 8300, 'PUBLISHED' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM content) AS x WHERE x.title='厦门环岛路骑行｜海风一路');

INSERT INTO content(title,summary,body,video_url,destination,cover_url,author_name,duration,view_count,status)
SELECT '杭州西湖清晨游船', '雾气还没散时的湖面', '<h3>行程亮点</h3><p>镜头路线</p><h3>实用建议</h3><p>拍摄提示</p><h3>小结</h3><p>观后小结</p>', 'https://player.bilibili.com/player.html?bvid=BV1yb421H7uu&page=1&high_quality=1', '杭州', '/vlog/images/covers/12-erhai-cycling.jpg', '江南漫步', '7分钟', 6300, 'PUBLISHED' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM content) AS x WHERE x.title='杭州西湖清晨游船');

INSERT INTO content(title,summary,body,video_url,destination,cover_url,author_name,duration,view_count,status)
SELECT '西安城墙夜骑｜灯光下的长安', '一圈骑完后的真实感受', '<h3>行程亮点</h3><p>镜头路线</p><h3>实用建议</h3><p>拍摄提示</p><h3>小结</h3><p>观后小结</p>', 'https://player.bilibili.com/player.html?bvid=BV1tbGgz4EST&page=1&high_quality=1', '西安', '/vlog/images/covers/08-jiuzhaigou.jpg', '长安夜行', '9分钟', 10400, 'PUBLISHED' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM content) AS x WHERE x.title='西安城墙夜骑｜灯光下的长安');

INSERT INTO content(title,summary,body,video_url,destination,cover_url,author_name,duration,view_count,status)
SELECT '桂林竹筏上的山水一卷', '杨堤到兴坪的慢漂片段', '<h3>行程亮点</h3><p>镜头路线</p><h3>实用建议</h3><p>拍摄提示</p><h3>小结</h3><p>观后小结</p>', 'https://player.bilibili.com/player.html?bvid=BV1geL96CEP6&page=1&high_quality=1', '桂林', '/vlog/images/covers/12-erhai-cycling.jpg', '山水之间', '11分钟', 7100, 'PUBLISHED' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM content) AS x WHERE x.title='桂林竹筏上的山水一卷');

INSERT INTO content(title,summary,body,video_url,destination,cover_url,author_name,duration,view_count,status)
SELECT '青岛海边日落骑行', '从栈桥骑到奥帆中心的傍晚', '<h3>行程亮点</h3><p>镜头路线</p><h3>实用建议</h3><p>拍摄提示</p><h3>小结</h3><p>观后小结</p>', 'https://player.bilibili.com/player.html?bvid=BV1Dz4y1D7Gs&page=1&high_quality=1', '青岛', '/vlog/images/covers/12-erhai-cycling.jpg', '海边日记', '8分钟', 4800, 'DRAFT' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM content) AS x WHERE x.title='青岛海边日落骑行');

INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist01',9,'2026-12-11 14:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist02',10,'2026-12-12 14:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist03',11,'2026-12-13 14:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist04',12,'2026-12-14 14:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist05',13,'2026-12-10 14:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist06',14,'2026-12-11 14:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist07',15,'2026-12-12 14:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist08',16,'2026-12-13 14:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist09',17,'2026-12-14 14:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist10',8,'2026-12-10 14:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist11',9,'2026-12-11 14:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist12',10,'2026-12-12 14:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist13',11,'2026-12-13 14:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist14',12,'2026-12-14 14:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist15',13,'2026-12-10 14:00:00');
INSERT IGNORE INTO favorite(openid,ref_id,created_at) VALUES('u_tourist16',14,'2026-12-11 14:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist01',9,'2026-12-10 15:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist02',10,'2026-12-11 15:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist03',11,'2026-12-12 15:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist04',12,'2026-12-13 15:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist05',13,'2026-12-14 15:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist06',14,'2026-12-09 15:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist07',15,'2026-12-10 15:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist08',16,'2026-12-11 15:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist09',17,'2026-12-12 15:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist10',8,'2026-12-13 15:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist11',9,'2026-12-14 15:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist12',10,'2026-12-09 15:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist13',11,'2026-12-10 15:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist14',12,'2026-12-11 15:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist15',13,'2026-12-12 15:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist16',14,'2026-12-13 15:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist17',15,'2026-12-14 15:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist18',16,'2026-12-09 15:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist19',17,'2026-12-10 15:00:00');
INSERT IGNORE INTO history(openid,ref_id,created_at) VALUES('u_tourist20',8,'2026-12-11 15:00:00');

USE platform_db;
-- 6. 平台账号：新增 20 个游客 + 3 个资源方登录账号（机器账号同步补充）
INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'tourist21', '67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27', 'TOURIST', 'u_tourist21', '游客21', 'ALL' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM account) AS x WHERE x.username='tourist21');

INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'tourist22', '67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27', 'TOURIST', 'u_tourist22', '游客22', 'ALL' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM account) AS x WHERE x.username='tourist22');

INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'tourist23', '67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27', 'TOURIST', 'u_tourist23', '游客23', 'ALL' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM account) AS x WHERE x.username='tourist23');

INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'tourist24', '67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27', 'TOURIST', 'u_tourist24', '游客24', 'ALL' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM account) AS x WHERE x.username='tourist24');

INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'tourist25', '67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27', 'TOURIST', 'u_tourist25', '游客25', 'ALL' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM account) AS x WHERE x.username='tourist25');

INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'tourist26', '67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27', 'TOURIST', 'u_tourist26', '游客26', 'ALL' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM account) AS x WHERE x.username='tourist26');

INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'tourist27', '67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27', 'TOURIST', 'u_tourist27', '游客27', 'ALL' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM account) AS x WHERE x.username='tourist27');

INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'tourist28', '67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27', 'TOURIST', 'u_tourist28', '游客28', 'ALL' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM account) AS x WHERE x.username='tourist28');

INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'tourist29', '67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27', 'TOURIST', 'u_tourist29', '游客29', 'ALL' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM account) AS x WHERE x.username='tourist29');

INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'tourist30', '67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27', 'TOURIST', 'u_tourist30', '游客30', 'ALL' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM account) AS x WHERE x.username='tourist30');

INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'tourist31', '67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27', 'TOURIST', 'u_tourist31', '游客31', 'ALL' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM account) AS x WHERE x.username='tourist31');

INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'tourist32', '67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27', 'TOURIST', 'u_tourist32', '游客32', 'ALL' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM account) AS x WHERE x.username='tourist32');

INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'tourist33', '67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27', 'TOURIST', 'u_tourist33', '游客33', 'ALL' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM account) AS x WHERE x.username='tourist33');

INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'tourist34', '67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27', 'TOURIST', 'u_tourist34', '游客34', 'ALL' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM account) AS x WHERE x.username='tourist34');

INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'tourist35', '67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27', 'TOURIST', 'u_tourist35', '游客35', 'ALL' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM account) AS x WHERE x.username='tourist35');

INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'tourist36', '67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27', 'TOURIST', 'u_tourist36', '游客36', 'ALL' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM account) AS x WHERE x.username='tourist36');

INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'tourist37', '67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27', 'TOURIST', 'u_tourist37', '游客37', 'ALL' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM account) AS x WHERE x.username='tourist37');

INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'tourist38', '67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27', 'TOURIST', 'u_tourist38', '游客38', 'ALL' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM account) AS x WHERE x.username='tourist38');

INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'tourist39', '67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27', 'TOURIST', 'u_tourist39', '游客39', 'ALL' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM account) AS x WHERE x.username='tourist39');

INSERT INTO account(username,password_hash,role,openid,display_name,site_scope)
SELECT 'tourist40', '67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27', 'TOURIST', 'u_tourist40', '游客40', 'ALL' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM account) AS x WHERE x.username='tourist40');

INSERT INTO member(username,app_secret,role,status,site_scope,account_type)
SELECT 'xiamen_supplier', 'sec_supplier_006', 'SUPPLIER', 'ACTIVE', 'PLATFORM', 'SUPPLIER_CLIENT' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM member) AS x WHERE x.username='xiamen_supplier');

INSERT INTO member(username,app_secret,role,status,site_scope,account_type)
SELECT 'hangzhou_supplier', 'sec_supplier_007', 'SUPPLIER', 'ACTIVE', 'PLATFORM', 'SUPPLIER_CLIENT' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM member) AS x WHERE x.username='hangzhou_supplier');

INSERT INTO member(username,app_secret,role,status,site_scope,account_type)
SELECT 'xian_supplier', 'sec_supplier_008', 'SUPPLIER', 'ACTIVE', 'PLATFORM', 'SUPPLIER_CLIENT' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM member) AS x WHERE x.username='xian_supplier');

INSERT INTO account(username,password_hash,role,openid,display_name,member_id,site_scope)
SELECT 'supplier4', '822544d390b3f743e241bace5ac27b276d2dabdd8b8fb1c695be039875c0ee71', 'SUPPLIER', 'u_supplier4', '厦门海景资源方', '6', 'PLATFORM' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM account) AS x WHERE x.username='supplier4');

INSERT INTO account(username,password_hash,role,openid,display_name,member_id,site_scope)
SELECT 'supplier5', '822544d390b3f743e241bace5ac27b276d2dabdd8b8fb1c695be039875c0ee71', 'SUPPLIER', 'u_supplier5', '杭州亲子资源方', '7', 'PLATFORM' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM account) AS x WHERE x.username='supplier5');

INSERT INTO account(username,password_hash,role,openid,display_name,member_id,site_scope)
SELECT 'supplier6', '822544d390b3f743e241bace5ac27b276d2dabdd8b8fb1c695be039875c0ee71', 'SUPPLIER', 'u_supplier6', '西安夜游资源方', '8', 'PLATFORM' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM account) AS x WHERE x.username='supplier6');

-- 7. 推荐素材：新增 14 条，覆盖新增产品/攻略/Vlog
INSERT INTO recommend_content(title,destination,site,ref_id,enabled)
SELECT '厦门环岛海景酒店2晚', '厦门', 'ota', (SELECT id FROM (SELECT id FROM ota_db.product WHERE title='厦门环岛海景酒店2晚') t), 1 FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM recommend_content) AS x WHERE x.title='厦门环岛海景酒店2晚');

INSERT INTO recommend_content(title,destination,site,ref_id,enabled)
SELECT '鼓浪屿一日游精选', '厦门', 'ota', (SELECT id FROM (SELECT id FROM ota_db.product WHERE title='鼓浪屿一日游套票') t), 1 FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM recommend_content) AS x WHERE x.title='鼓浪屿一日游精选');

INSERT INTO recommend_content(title,destination,site,ref_id,enabled)
SELECT '杭州西湖亲子游精选', '杭州', 'ota', (SELECT id FROM (SELECT id FROM ota_db.product WHERE title='杭州西湖亲子游船票') t), 1 FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM recommend_content) AS x WHERE x.title='杭州西湖亲子游精选');

INSERT INTO recommend_content(title,destination,site,ref_id,enabled)
SELECT '西安城墙夜游精选', '西安', 'ota', (SELECT id FROM (SELECT id FROM ota_db.product WHERE title='西安城墙夜游门票') t), 1 FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM recommend_content) AS x WHERE x.title='西安城墙夜游精选');

INSERT INTO recommend_content(title,destination,site,ref_id,enabled)
SELECT '桂林漓江竹筏精选', '桂林', 'ota', (SELECT id FROM (SELECT id FROM ota_db.product WHERE title='桂林漓江竹筏体验') t), 1 FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM recommend_content) AS x WHERE x.title='桂林漓江竹筏精选');

INSERT INTO recommend_content(title,destination,site,ref_id,enabled)
SELECT '青岛海鲜美食精选', '青岛', 'ota', (SELECT id FROM (SELECT id FROM ota_db.product WHERE title='青岛海鲜美食套餐') t), 1 FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM recommend_content) AS x WHERE x.title='青岛海鲜美食精选');

INSERT INTO recommend_content(title,destination,site,ref_id,enabled)
SELECT '厦门环岛路骑行指南', '厦门', 'guide', (SELECT id FROM (SELECT id FROM guide_db.content WHERE title='厦门环岛路骑行指南') t), 1 FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM recommend_content) AS x WHERE x.title='厦门环岛路骑行指南');

INSERT INTO recommend_content(title,destination,site,ref_id,enabled)
SELECT '杭州西湖慢游指南', '杭州', 'guide', (SELECT id FROM (SELECT id FROM guide_db.content WHERE title='杭州西湖慢游指南') t), 1 FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM recommend_content) AS x WHERE x.title='杭州西湖慢游指南');

INSERT INTO recommend_content(title,destination,site,ref_id,enabled)
SELECT '西安城墙夜游攻略', '西安', 'guide', (SELECT id FROM (SELECT id FROM guide_db.content WHERE title='西安城墙夜游攻略') t), 1 FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM recommend_content) AS x WHERE x.title='西安城墙夜游攻略');

INSERT INTO recommend_content(title,destination,site,ref_id,enabled)
SELECT '桂林山水摄影指南', '桂林', 'guide', (SELECT id FROM (SELECT id FROM guide_db.content WHERE title='桂林漓江竹筏实拍攻略') t), 1 FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM recommend_content) AS x WHERE x.title='桂林山水摄影指南');

INSERT INTO recommend_content(title,destination,site,ref_id,enabled)
SELECT '青岛海边骑行Vlog', '青岛', 'vlog', (SELECT id FROM (SELECT id FROM vlog_db.content WHERE title='青岛海边日落骑行') t), 1 FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM recommend_content) AS x WHERE x.title='青岛海边骑行Vlog');

INSERT INTO recommend_content(title,destination,site,ref_id,enabled)
SELECT '西安夜游Vlog', '西安', 'vlog', (SELECT id FROM (SELECT id FROM vlog_db.content WHERE title='西安城墙夜骑｜灯光下的长安') t), 1 FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM recommend_content) AS x WHERE x.title='西安夜游Vlog');

INSERT INTO recommend_content(title,destination,site,ref_id,enabled)
SELECT '厦门鼓浪屿Vlog', '厦门', 'vlog', (SELECT id FROM (SELECT id FROM vlog_db.content WHERE title='厦门环岛路骑行｜海风一路') t), 1 FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM recommend_content) AS x WHERE x.title='厦门鼓浪屿Vlog');

INSERT INTO recommend_content(title,destination,site,ref_id,enabled)
SELECT '杭州西湖晨游Vlog', '杭州', 'vlog', (SELECT id FROM (SELECT id FROM vlog_db.content WHERE title='杭州西湖清晨游船') t), 1 FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM recommend_content) AS x WHERE x.title='杭州西湖晨游Vlog');

-- 8. 分销计划：新增 6 条已审核、2 条待审、1 条驳回
INSERT INTO plan_audit(plan_id,title,status,reviewer,reviewed_at,supplier_id,site,destination,budget,content_id,promo_code)
SELECT 401, '厦门海岛酒店联合推广', 'APPROVED', 'admin', NOW(), 6, 'ota', '厦门', 3200.00, (SELECT id FROM (SELECT id FROM recommend_content WHERE title='厦门环岛海景酒店2晚') t), 'PROMO-XIAMEN-HOTEL' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM plan_audit) AS x WHERE x.plan_id=401);

INSERT INTO plan_audit(plan_id,title,status,reviewer,reviewed_at,supplier_id,site,destination,budget,content_id,promo_code)
SELECT 402, '杭州亲子游内容投放', 'APPROVED', 'admin', NOW(), 7, 'guide', '杭州', 2600.00, (SELECT id FROM (SELECT id FROM recommend_content WHERE title='杭州西湖亲子游精选') t), 'PROMO-HANGZHOU-FAMILY' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM plan_audit) AS x WHERE x.plan_id=402);

INSERT INTO plan_audit(plan_id,title,status,reviewer,reviewed_at,supplier_id,site,destination,budget,content_id,promo_code)
SELECT 403, '西安夜游Vlog投放', 'APPROVED', 'admin', NOW(), 8, 'vlog', '西安', 1800.00, (SELECT id FROM (SELECT id FROM recommend_content WHERE title='西安夜游Vlog') t), 'PROMO-XIAN-NIGHT' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM plan_audit) AS x WHERE x.plan_id=403);

INSERT INTO plan_audit(plan_id,title,status,reviewer,reviewed_at,supplier_id,site,destination,budget,content_id,promo_code)
SELECT 404, '桂林山水攻略分销', 'APPROVED', 'admin', NOW(), 1, 'guide', '桂林', 2400.00, (SELECT id FROM (SELECT id FROM recommend_content WHERE title='桂林山水摄影指南') t), 'PROMO-GUILIN-SCENERY' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM plan_audit) AS x WHERE x.plan_id=404);

INSERT INTO plan_audit(plan_id,title,status,reviewer,reviewed_at,supplier_id,site,destination,budget,content_id,promo_code)
SELECT 405, '青岛海鲜美食季', 'APPROVED', 'admin', NOW(), 2, 'ota', '青岛', 1500.00, (SELECT id FROM (SELECT id FROM recommend_content WHERE title='青岛海鲜美食精选') t), 'PROMO-QINGDAO-FOOD' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM plan_audit) AS x WHERE x.plan_id=405);

INSERT INTO plan_audit(plan_id,title,status,reviewer,reviewed_at,supplier_id,site,destination,budget,content_id,promo_code)
SELECT 406, '大理洱海内容加投', 'APPROVED', 'admin', NOW(), 3, 'vlog', '大理', 1200.00, (SELECT id FROM (SELECT id FROM recommend_content WHERE title='青岛海边骑行Vlog') t), 'PROMO-ERHAI-REPLAY' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM plan_audit) AS x WHERE x.plan_id=406);

INSERT INTO plan_audit(plan_id,title,status,reviewer,reviewed_at,supplier_id,site,destination,budget,content_id,promo_code)
SELECT 407, '三亚亲子酒店加投', 'PENDING', NULL, NULL, 1, 'ota', '三亚', 4200.00, (SELECT id FROM (SELECT id FROM recommend_content WHERE title='厦门环岛海景酒店2晚') t), 'PROMO-SANYA-KIDS' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM plan_audit) AS x WHERE x.plan_id=407);

INSERT INTO plan_audit(plan_id,title,status,reviewer,reviewed_at,supplier_id,site,destination,budget,content_id,promo_code)
SELECT 408, '成都熊猫基地内容合作', 'PENDING', NULL, NULL, 2, 'guide', '成都', 2100.00, (SELECT id FROM (SELECT id FROM recommend_content WHERE title='杭州西湖慢游指南') t), 'PROMO-PANDA-STAY' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM plan_audit) AS x WHERE x.plan_id=408);

INSERT INTO plan_audit(plan_id,title,status,reviewer,reviewed_at,supplier_id,site,destination,budget,content_id,promo_code)
SELECT 409, '丽江客栈淡季推广', 'REJECTED', 'admin', NOW(), 3, 'ota', '丽江', 900.00, (SELECT id FROM (SELECT id FROM recommend_content WHERE title='鼓浪屿一日游精选') t), 'PROMO-LIJIANG-LOW' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM plan_audit) AS x WHERE x.plan_id=409);

-- 9. 投放活动：每个已审核计划生成主站 + 内容站两条活动
INSERT IGNORE INTO ad_campaign(plan_id,promo_code,content_id,site,slot,status) VALUES((SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=401) t),'PROMO-XIAMEN-HOTEL',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='厦门环岛海景酒店2晚') t),'ota','首页推荐位','ON'),((SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=401) t),'PROMO-XIAMEN-HOTEL-GUIDE',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='厦门环岛海景酒店2晚') t),'guide','内容页推荐位','ON');
INSERT IGNORE INTO ad_campaign(plan_id,promo_code,content_id,site,slot,status) VALUES((SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=402) t),'PROMO-HANGZHOU-FAMILY',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='杭州西湖亲子游精选') t),'guide','首页推荐位','ON'),((SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=402) t),'PROMO-HANGZHOU-FAMILY-VLOG',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='杭州西湖亲子游精选') t),'vlog','内容页推荐位','ON');
INSERT IGNORE INTO ad_campaign(plan_id,promo_code,content_id,site,slot,status) VALUES((SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=403) t),'PROMO-XIAN-NIGHT',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='西安夜游Vlog') t),'vlog','首页推荐位','ON'),((SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=403) t),'PROMO-XIAN-NIGHT-GUIDE',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='西安夜游Vlog') t),'guide','内容页推荐位','ON');
INSERT IGNORE INTO ad_campaign(plan_id,promo_code,content_id,site,slot,status) VALUES((SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=404) t),'PROMO-GUILIN-SCENERY',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='桂林山水摄影指南') t),'guide','首页推荐位','ON'),((SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=404) t),'PROMO-GUILIN-SCENERY-VLOG',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='桂林山水摄影指南') t),'vlog','内容页推荐位','ON');
INSERT IGNORE INTO ad_campaign(plan_id,promo_code,content_id,site,slot,status) VALUES((SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=405) t),'PROMO-QINGDAO-FOOD',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='青岛海鲜美食精选') t),'ota','首页推荐位','ON'),((SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=405) t),'PROMO-QINGDAO-FOOD-GUIDE',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='青岛海鲜美食精选') t),'guide','内容页推荐位','ON');
INSERT IGNORE INTO ad_campaign(plan_id,promo_code,content_id,site,slot,status) VALUES((SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=406) t),'PROMO-ERHAI-REPLAY',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='青岛海边骑行Vlog') t),'vlog','首页推荐位','ON'),((SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=406) t),'PROMO-ERHAI-REPLAY-GUIDE',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='青岛海边骑行Vlog') t),'guide','内容页推荐位','ON');
-- 10. 跨站行为、画像与广告事件：让推荐和报表呈现真实趋势
INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist01', 'ota', 'VIEW', '三亚', 14, '2026-12-09 09:03:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist01' AND x.site='ota' AND x.event_type='VIEW' AND x.destination='三亚' AND x.ref_id=14);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist01', 'guide', 'VIEW', '三亚', 10, '2026-12-10 09:03:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist01' AND x.site='guide' AND x.event_type='VIEW' AND x.destination='三亚' AND x.ref_id=10);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist01', 'vlog', 'CLICK', '三亚', 9, '2026-12-11 09:03:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist01' AND x.site='vlog' AND x.event_type='CLICK' AND x.destination='三亚' AND x.ref_id=9);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist01', 'ota', 'BOOK', '三亚', 14, '2026-12-12 09:03:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist01' AND x.site='ota' AND x.event_type='BOOK' AND x.destination='三亚' AND x.ref_id=14);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist02', 'ota', 'VIEW', '成都', 15, '2026-12-10 10:06:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist02' AND x.site='ota' AND x.event_type='VIEW' AND x.destination='成都' AND x.ref_id=15);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist02', 'guide', 'VIEW', '成都', 11, '2026-12-11 10:06:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist02' AND x.site='guide' AND x.event_type='VIEW' AND x.destination='成都' AND x.ref_id=11);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist02', 'vlog', 'CLICK', '成都', 10, '2026-12-12 10:06:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist02' AND x.site='vlog' AND x.event_type='CLICK' AND x.destination='成都' AND x.ref_id=10);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist02', 'ota', 'BOOK', '成都', 15, '2026-12-13 10:06:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist02' AND x.site='ota' AND x.event_type='BOOK' AND x.destination='成都' AND x.ref_id=15);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist03', 'ota', 'VIEW', '大理', 16, '2026-12-11 11:09:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist03' AND x.site='ota' AND x.event_type='VIEW' AND x.destination='大理' AND x.ref_id=16);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist03', 'guide', 'VIEW', '大理', 12, '2026-12-12 11:09:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist03' AND x.site='guide' AND x.event_type='VIEW' AND x.destination='大理' AND x.ref_id=12);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist03', 'vlog', 'CLICK', '大理', 11, '2026-12-13 11:09:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist03' AND x.site='vlog' AND x.event_type='CLICK' AND x.destination='大理' AND x.ref_id=11);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist03', 'ota', 'BOOK', '大理', 16, '2026-12-14 11:09:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist03' AND x.site='ota' AND x.event_type='BOOK' AND x.destination='大理' AND x.ref_id=16);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist04', 'ota', 'VIEW', '杭州', 17, '2026-12-12 12:12:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist04' AND x.site='ota' AND x.event_type='VIEW' AND x.destination='杭州' AND x.ref_id=17);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist04', 'guide', 'VIEW', '杭州', 13, '2026-12-13 12:12:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist04' AND x.site='guide' AND x.event_type='VIEW' AND x.destination='杭州' AND x.ref_id=13);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist04', 'vlog', 'CLICK', '杭州', 12, '2026-12-14 12:12:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist04' AND x.site='vlog' AND x.event_type='CLICK' AND x.destination='杭州' AND x.ref_id=12);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist04', 'ota', 'BOOK', '杭州', 17, '2026-12-11 12:12:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist04' AND x.site='ota' AND x.event_type='BOOK' AND x.destination='杭州' AND x.ref_id=17);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist05', 'ota', 'VIEW', '西安', 18, '2026-12-13 13:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist05' AND x.site='ota' AND x.event_type='VIEW' AND x.destination='西安' AND x.ref_id=18);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist05', 'guide', 'VIEW', '西安', 14, '2026-12-14 13:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist05' AND x.site='guide' AND x.event_type='VIEW' AND x.destination='西安' AND x.ref_id=14);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist05', 'vlog', 'CLICK', '西安', 13, '2026-12-10 13:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist05' AND x.site='vlog' AND x.event_type='CLICK' AND x.destination='西安' AND x.ref_id=13);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist05', 'ota', 'BOOK', '西安', 18, '2026-12-12 13:15:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist05' AND x.site='ota' AND x.event_type='BOOK' AND x.destination='西安' AND x.ref_id=18);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist06', 'ota', 'VIEW', '青岛', 19, '2026-12-14 14:18:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist06' AND x.site='ota' AND x.event_type='VIEW' AND x.destination='青岛' AND x.ref_id=19);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist06', 'guide', 'VIEW', '青岛', 15, '2026-12-09 14:18:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist06' AND x.site='guide' AND x.event_type='VIEW' AND x.destination='青岛' AND x.ref_id=15);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist06', 'vlog', 'CLICK', '青岛', 14, '2026-12-11 14:18:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist06' AND x.site='vlog' AND x.event_type='CLICK' AND x.destination='青岛' AND x.ref_id=14);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist06', 'ota', 'BOOK', '青岛', 19, '2026-12-13 14:18:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist06' AND x.site='ota' AND x.event_type='BOOK' AND x.destination='青岛' AND x.ref_id=19);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist07', 'ota', 'VIEW', '苏州', 20, '2026-12-08 15:21:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist07' AND x.site='ota' AND x.event_type='VIEW' AND x.destination='苏州' AND x.ref_id=20);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist07', 'guide', 'VIEW', '苏州', 16, '2026-12-10 15:21:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist07' AND x.site='guide' AND x.event_type='VIEW' AND x.destination='苏州' AND x.ref_id=16);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist07', 'vlog', 'CLICK', '苏州', 15, '2026-12-12 15:21:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist07' AND x.site='vlog' AND x.event_type='CLICK' AND x.destination='苏州' AND x.ref_id=15);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist07', 'ota', 'BOOK', '苏州', 20, '2026-12-14 15:21:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist07' AND x.site='ota' AND x.event_type='BOOK' AND x.destination='苏州' AND x.ref_id=20);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist08', 'ota', 'VIEW', '三亚', 21, '2026-12-09 16:24:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist08' AND x.site='ota' AND x.event_type='VIEW' AND x.destination='三亚' AND x.ref_id=21);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist08', 'guide', 'VIEW', '三亚', 17, '2026-12-11 16:24:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist08' AND x.site='guide' AND x.event_type='VIEW' AND x.destination='三亚' AND x.ref_id=17);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist08', 'vlog', 'CLICK', '三亚', 16, '2026-12-13 16:24:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist08' AND x.site='vlog' AND x.event_type='CLICK' AND x.destination='三亚' AND x.ref_id=16);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist08', 'ota', 'BOOK', '三亚', 21, '2026-12-11 16:24:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist08' AND x.site='ota' AND x.event_type='BOOK' AND x.destination='三亚' AND x.ref_id=21);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist09', 'ota', 'VIEW', '三亚', 22, '2026-12-10 17:27:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist09' AND x.site='ota' AND x.event_type='VIEW' AND x.destination='三亚' AND x.ref_id=22);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist09', 'guide', 'VIEW', '三亚', 18, '2026-12-12 17:27:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist09' AND x.site='guide' AND x.event_type='VIEW' AND x.destination='三亚' AND x.ref_id=18);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist09', 'vlog', 'CLICK', '三亚', 17, '2026-12-14 17:27:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist09' AND x.site='vlog' AND x.event_type='CLICK' AND x.destination='三亚' AND x.ref_id=17);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist09', 'ota', 'BOOK', '三亚', 22, '2026-12-12 17:27:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist09' AND x.site='ota' AND x.event_type='BOOK' AND x.destination='三亚' AND x.ref_id=22);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist10', 'ota', 'VIEW', '成都', 23, '2026-12-11 18:30:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist10' AND x.site='ota' AND x.event_type='VIEW' AND x.destination='成都' AND x.ref_id=23);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist10', 'guide', 'VIEW', '成都', 19, '2026-12-13 18:30:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist10' AND x.site='guide' AND x.event_type='VIEW' AND x.destination='成都' AND x.ref_id=19);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist10', 'vlog', 'CLICK', '成都', 8, '2026-12-10 18:30:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist10' AND x.site='vlog' AND x.event_type='CLICK' AND x.destination='成都' AND x.ref_id=8);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist10', 'ota', 'BOOK', '成都', 23, '2026-12-13 18:30:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist10' AND x.site='ota' AND x.event_type='BOOK' AND x.destination='成都' AND x.ref_id=23);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist11', 'ota', 'VIEW', '大理', 24, '2026-12-12 19:33:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist11' AND x.site='ota' AND x.event_type='VIEW' AND x.destination='大理' AND x.ref_id=24);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist11', 'guide', 'VIEW', '大理', 20, '2026-12-14 19:33:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist11' AND x.site='guide' AND x.event_type='VIEW' AND x.destination='大理' AND x.ref_id=20);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist11', 'vlog', 'CLICK', '大理', 9, '2026-12-11 19:33:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist11' AND x.site='vlog' AND x.event_type='CLICK' AND x.destination='大理' AND x.ref_id=9);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist11', 'ota', 'BOOK', '大理', 24, '2026-12-14 19:33:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist11' AND x.site='ota' AND x.event_type='BOOK' AND x.destination='大理' AND x.ref_id=24);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist12', 'ota', 'VIEW', '杭州', 25, '2026-12-13 08:36:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist12' AND x.site='ota' AND x.event_type='VIEW' AND x.destination='杭州' AND x.ref_id=25);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist12', 'guide', 'VIEW', '杭州', 9, '2026-12-09 08:36:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist12' AND x.site='guide' AND x.event_type='VIEW' AND x.destination='杭州' AND x.ref_id=9);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist12', 'vlog', 'CLICK', '杭州', 10, '2026-12-12 08:36:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist12' AND x.site='vlog' AND x.event_type='CLICK' AND x.destination='杭州' AND x.ref_id=10);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist12', 'ota', 'BOOK', '杭州', 25, '2026-12-11 08:36:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist12' AND x.site='ota' AND x.event_type='BOOK' AND x.destination='杭州' AND x.ref_id=25);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist13', 'ota', 'VIEW', '西安', 26, '2026-12-14 09:39:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist13' AND x.site='ota' AND x.event_type='VIEW' AND x.destination='西安' AND x.ref_id=26);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist13', 'guide', 'VIEW', '西安', 10, '2026-12-10 09:39:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist13' AND x.site='guide' AND x.event_type='VIEW' AND x.destination='西安' AND x.ref_id=10);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist13', 'vlog', 'CLICK', '西安', 11, '2026-12-13 09:39:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist13' AND x.site='vlog' AND x.event_type='CLICK' AND x.destination='西安' AND x.ref_id=11);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist13', 'ota', 'BOOK', '西安', 26, '2026-12-12 09:39:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist13' AND x.site='ota' AND x.event_type='BOOK' AND x.destination='西安' AND x.ref_id=26);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist14', 'ota', 'VIEW', '青岛', 27, '2026-12-08 10:42:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist14' AND x.site='ota' AND x.event_type='VIEW' AND x.destination='青岛' AND x.ref_id=27);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist14', 'guide', 'VIEW', '青岛', 11, '2026-12-11 10:42:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist14' AND x.site='guide' AND x.event_type='VIEW' AND x.destination='青岛' AND x.ref_id=11);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist14', 'vlog', 'CLICK', '青岛', 12, '2026-12-14 10:42:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist14' AND x.site='vlog' AND x.event_type='CLICK' AND x.destination='青岛' AND x.ref_id=12);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist14', 'ota', 'BOOK', '青岛', 27, '2026-12-13 10:42:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist14' AND x.site='ota' AND x.event_type='BOOK' AND x.destination='青岛' AND x.ref_id=27);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist15', 'ota', 'VIEW', '苏州', 28, '2026-12-09 11:45:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist15' AND x.site='ota' AND x.event_type='VIEW' AND x.destination='苏州' AND x.ref_id=28);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist15', 'guide', 'VIEW', '苏州', 12, '2026-12-12 11:45:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist15' AND x.site='guide' AND x.event_type='VIEW' AND x.destination='苏州' AND x.ref_id=12);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist15', 'vlog', 'CLICK', '苏州', 13, '2026-12-10 11:45:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist15' AND x.site='vlog' AND x.event_type='CLICK' AND x.destination='苏州' AND x.ref_id=13);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist15', 'ota', 'BOOK', '苏州', 28, '2026-12-14 11:45:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist15' AND x.site='ota' AND x.event_type='BOOK' AND x.destination='苏州' AND x.ref_id=28);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist16', 'ota', 'VIEW', '三亚', 29, '2026-12-10 12:48:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist16' AND x.site='ota' AND x.event_type='VIEW' AND x.destination='三亚' AND x.ref_id=29);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist16', 'guide', 'VIEW', '三亚', 13, '2026-12-13 12:48:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist16' AND x.site='guide' AND x.event_type='VIEW' AND x.destination='三亚' AND x.ref_id=13);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist16', 'vlog', 'CLICK', '三亚', 14, '2026-12-11 12:48:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist16' AND x.site='vlog' AND x.event_type='CLICK' AND x.destination='三亚' AND x.ref_id=14);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist16', 'ota', 'BOOK', '三亚', 29, '2026-12-11 12:48:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist16' AND x.site='ota' AND x.event_type='BOOK' AND x.destination='三亚' AND x.ref_id=29);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist17', 'ota', 'VIEW', '三亚', 30, '2026-12-11 13:51:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist17' AND x.site='ota' AND x.event_type='VIEW' AND x.destination='三亚' AND x.ref_id=30);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist17', 'guide', 'VIEW', '三亚', 14, '2026-12-14 13:51:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist17' AND x.site='guide' AND x.event_type='VIEW' AND x.destination='三亚' AND x.ref_id=14);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist17', 'vlog', 'CLICK', '三亚', 15, '2026-12-12 13:51:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist17' AND x.site='vlog' AND x.event_type='CLICK' AND x.destination='三亚' AND x.ref_id=15);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist17', 'ota', 'BOOK', '三亚', 30, '2026-12-12 13:51:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist17' AND x.site='ota' AND x.event_type='BOOK' AND x.destination='三亚' AND x.ref_id=30);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist18', 'ota', 'VIEW', '成都', 31, '2026-12-12 14:54:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist18' AND x.site='ota' AND x.event_type='VIEW' AND x.destination='成都' AND x.ref_id=31);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist18', 'guide', 'VIEW', '成都', 15, '2026-12-09 14:54:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist18' AND x.site='guide' AND x.event_type='VIEW' AND x.destination='成都' AND x.ref_id=15);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist18', 'vlog', 'CLICK', '成都', 16, '2026-12-13 14:54:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist18' AND x.site='vlog' AND x.event_type='CLICK' AND x.destination='成都' AND x.ref_id=16);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist18', 'ota', 'BOOK', '成都', 31, '2026-12-13 14:54:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist18' AND x.site='ota' AND x.event_type='BOOK' AND x.destination='成都' AND x.ref_id=31);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist19', 'ota', 'VIEW', '大理', 32, '2026-12-13 15:57:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist19' AND x.site='ota' AND x.event_type='VIEW' AND x.destination='大理' AND x.ref_id=32);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist19', 'guide', 'VIEW', '大理', 16, '2026-12-10 15:57:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist19' AND x.site='guide' AND x.event_type='VIEW' AND x.destination='大理' AND x.ref_id=16);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist19', 'vlog', 'CLICK', '大理', 17, '2026-12-14 15:57:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist19' AND x.site='vlog' AND x.event_type='CLICK' AND x.destination='大理' AND x.ref_id=17);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist19', 'ota', 'BOOK', '大理', 32, '2026-12-14 15:57:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist19' AND x.site='ota' AND x.event_type='BOOK' AND x.destination='大理' AND x.ref_id=32);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist20', 'ota', 'VIEW', '杭州', 13, '2026-12-14 16:00:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist20' AND x.site='ota' AND x.event_type='VIEW' AND x.destination='杭州' AND x.ref_id=13);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist20', 'guide', 'VIEW', '杭州', 17, '2026-12-11 16:00:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist20' AND x.site='guide' AND x.event_type='VIEW' AND x.destination='杭州' AND x.ref_id=17);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist20', 'vlog', 'CLICK', '杭州', 8, '2026-12-10 16:00:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist20' AND x.site='vlog' AND x.event_type='CLICK' AND x.destination='杭州' AND x.ref_id=8);

INSERT INTO behavior_log(openid,site,event_type,destination,ref_id,created_at)
SELECT 'u_tourist20', 'ota', 'BOOK', '杭州', 13, '2026-12-11 16:00:00' FROM (SELECT 1) AS d
WHERE NOT EXISTS (SELECT 1 FROM (SELECT * FROM behavior_log) AS x WHERE x.openid='u_tourist20' AND x.site='ota' AND x.event_type='BOOK' AND x.destination='杭州' AND x.ref_id=13);

INSERT INTO user_profile(openid,top_destination,behavior_count,updated_at)
SELECT b.openid,
  (SELECT d.destination FROM behavior_log d WHERE d.openid=b.openid AND d.destination IS NOT NULL
   GROUP BY d.destination ORDER BY COUNT(*) DESC LIMIT 1),
  COUNT(*), NOW()
FROM behavior_log b GROUP BY b.openid
ON DUPLICATE KEY UPDATE top_destination=VALUES(top_destination),
  behavior_count=VALUES(behavior_count), updated_at=NOW();
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist01',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='厦门环岛海景酒店2晚') t),'IMPRESSION',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=401) t),'PROMO-XIAMEN-HOTEL',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-XIAMEN-HOTEL') t),'ota','2026-12-08 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist01',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='厦门环岛海景酒店2晚') t),'CLICK',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=401) t),'PROMO-XIAMEN-HOTEL',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-XIAMEN-HOTEL') t),'ota','2026-12-08 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist02',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='厦门环岛海景酒店2晚') t),'IMPRESSION',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=401) t),'PROMO-XIAMEN-HOTEL',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-XIAMEN-HOTEL') t),'ota','2026-12-09 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist02',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='厦门环岛海景酒店2晚') t),'CLICK',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=401) t),'PROMO-XIAMEN-HOTEL',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-XIAMEN-HOTEL') t),'ota','2026-12-09 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist03',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='厦门环岛海景酒店2晚') t),'IMPRESSION',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=401) t),'PROMO-XIAMEN-HOTEL',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-XIAMEN-HOTEL') t),'ota','2026-12-10 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist03',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='厦门环岛海景酒店2晚') t),'CLICK',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=401) t),'PROMO-XIAMEN-HOTEL',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-XIAMEN-HOTEL') t),'ota','2026-12-10 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist04',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='厦门环岛海景酒店2晚') t),'IMPRESSION',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=401) t),'PROMO-XIAMEN-HOTEL',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-XIAMEN-HOTEL') t),'ota','2026-12-11 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist04',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='厦门环岛海景酒店2晚') t),'CLICK',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=401) t),'PROMO-XIAMEN-HOTEL',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-XIAMEN-HOTEL') t),'ota','2026-12-11 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist05',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='杭州西湖亲子游精选') t),'IMPRESSION',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=402) t),'PROMO-HANGZHOU-FAMILY',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-HANGZHOU-FAMILY') t),'guide','2026-12-09 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist05',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='杭州西湖亲子游精选') t),'CLICK',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=402) t),'PROMO-HANGZHOU-FAMILY',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-HANGZHOU-FAMILY') t),'guide','2026-12-09 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist06',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='杭州西湖亲子游精选') t),'IMPRESSION',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=402) t),'PROMO-HANGZHOU-FAMILY',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-HANGZHOU-FAMILY') t),'guide','2026-12-10 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist06',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='杭州西湖亲子游精选') t),'CLICK',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=402) t),'PROMO-HANGZHOU-FAMILY',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-HANGZHOU-FAMILY') t),'guide','2026-12-10 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist07',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='杭州西湖亲子游精选') t),'IMPRESSION',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=402) t),'PROMO-HANGZHOU-FAMILY',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-HANGZHOU-FAMILY') t),'guide','2026-12-11 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist07',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='杭州西湖亲子游精选') t),'CLICK',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=402) t),'PROMO-HANGZHOU-FAMILY',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-HANGZHOU-FAMILY') t),'guide','2026-12-11 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist08',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='杭州西湖亲子游精选') t),'IMPRESSION',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=402) t),'PROMO-HANGZHOU-FAMILY',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-HANGZHOU-FAMILY') t),'guide','2026-12-12 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist08',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='杭州西湖亲子游精选') t),'CLICK',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=402) t),'PROMO-HANGZHOU-FAMILY',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-HANGZHOU-FAMILY') t),'guide','2026-12-12 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist09',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='西安夜游Vlog') t),'IMPRESSION',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=403) t),'PROMO-XIAN-NIGHT',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-XIAN-NIGHT') t),'vlog','2026-12-10 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist09',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='西安夜游Vlog') t),'CLICK',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=403) t),'PROMO-XIAN-NIGHT',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-XIAN-NIGHT') t),'vlog','2026-12-10 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist10',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='西安夜游Vlog') t),'IMPRESSION',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=403) t),'PROMO-XIAN-NIGHT',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-XIAN-NIGHT') t),'vlog','2026-12-11 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist10',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='西安夜游Vlog') t),'CLICK',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=403) t),'PROMO-XIAN-NIGHT',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-XIAN-NIGHT') t),'vlog','2026-12-11 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist11',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='西安夜游Vlog') t),'IMPRESSION',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=403) t),'PROMO-XIAN-NIGHT',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-XIAN-NIGHT') t),'vlog','2026-12-12 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist11',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='西安夜游Vlog') t),'CLICK',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=403) t),'PROMO-XIAN-NIGHT',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-XIAN-NIGHT') t),'vlog','2026-12-12 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist12',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='西安夜游Vlog') t),'IMPRESSION',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=403) t),'PROMO-XIAN-NIGHT',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-XIAN-NIGHT') t),'vlog','2026-12-13 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist12',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='西安夜游Vlog') t),'CLICK',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=403) t),'PROMO-XIAN-NIGHT',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-XIAN-NIGHT') t),'vlog','2026-12-13 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist13',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='桂林山水摄影指南') t),'IMPRESSION',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=404) t),'PROMO-GUILIN-SCENERY',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-GUILIN-SCENERY') t),'guide','2026-12-11 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist13',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='桂林山水摄影指南') t),'CLICK',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=404) t),'PROMO-GUILIN-SCENERY',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-GUILIN-SCENERY') t),'guide','2026-12-11 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist14',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='桂林山水摄影指南') t),'IMPRESSION',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=404) t),'PROMO-GUILIN-SCENERY',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-GUILIN-SCENERY') t),'guide','2026-12-12 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist14',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='桂林山水摄影指南') t),'CLICK',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=404) t),'PROMO-GUILIN-SCENERY',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-GUILIN-SCENERY') t),'guide','2026-12-12 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist15',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='桂林山水摄影指南') t),'IMPRESSION',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=404) t),'PROMO-GUILIN-SCENERY',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-GUILIN-SCENERY') t),'guide','2026-12-13 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist15',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='桂林山水摄影指南') t),'CLICK',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=404) t),'PROMO-GUILIN-SCENERY',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-GUILIN-SCENERY') t),'guide','2026-12-13 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist16',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='桂林山水摄影指南') t),'IMPRESSION',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=404) t),'PROMO-GUILIN-SCENERY',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-GUILIN-SCENERY') t),'guide','2026-12-14 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist16',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='桂林山水摄影指南') t),'CLICK',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=404) t),'PROMO-GUILIN-SCENERY',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-GUILIN-SCENERY') t),'guide','2026-12-14 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist17',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='青岛海鲜美食精选') t),'IMPRESSION',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=405) t),'PROMO-QINGDAO-FOOD',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-QINGDAO-FOOD') t),'ota','2026-12-12 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist17',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='青岛海鲜美食精选') t),'CLICK',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=405) t),'PROMO-QINGDAO-FOOD',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-QINGDAO-FOOD') t),'ota','2026-12-12 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist18',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='青岛海鲜美食精选') t),'IMPRESSION',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=405) t),'PROMO-QINGDAO-FOOD',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-QINGDAO-FOOD') t),'ota','2026-12-13 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist18',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='青岛海鲜美食精选') t),'CLICK',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=405) t),'PROMO-QINGDAO-FOOD',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-QINGDAO-FOOD') t),'ota','2026-12-13 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist19',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='青岛海鲜美食精选') t),'IMPRESSION',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=405) t),'PROMO-QINGDAO-FOOD',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-QINGDAO-FOOD') t),'ota','2026-12-14 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist19',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='青岛海鲜美食精选') t),'CLICK',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=405) t),'PROMO-QINGDAO-FOOD',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-QINGDAO-FOOD') t),'ota','2026-12-14 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist20',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='青岛海鲜美食精选') t),'IMPRESSION',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=405) t),'PROMO-QINGDAO-FOOD',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-QINGDAO-FOOD') t),'ota','2026-12-08 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist20',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='青岛海鲜美食精选') t),'CLICK',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=405) t),'PROMO-QINGDAO-FOOD',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-QINGDAO-FOOD') t),'ota','2026-12-08 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist01',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='青岛海边骑行Vlog') t),'IMPRESSION',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=406) t),'PROMO-ERHAI-REPLAY',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-ERHAI-REPLAY') t),'vlog','2026-12-13 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist01',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='青岛海边骑行Vlog') t),'CLICK',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=406) t),'PROMO-ERHAI-REPLAY',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-ERHAI-REPLAY') t),'vlog','2026-12-13 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist02',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='青岛海边骑行Vlog') t),'IMPRESSION',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=406) t),'PROMO-ERHAI-REPLAY',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-ERHAI-REPLAY') t),'vlog','2026-12-14 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist02',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='青岛海边骑行Vlog') t),'CLICK',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=406) t),'PROMO-ERHAI-REPLAY',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-ERHAI-REPLAY') t),'vlog','2026-12-14 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist03',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='青岛海边骑行Vlog') t),'IMPRESSION',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=406) t),'PROMO-ERHAI-REPLAY',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-ERHAI-REPLAY') t),'vlog','2026-12-08 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist03',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='青岛海边骑行Vlog') t),'CLICK',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=406) t),'PROMO-ERHAI-REPLAY',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-ERHAI-REPLAY') t),'vlog','2026-12-08 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist04',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='青岛海边骑行Vlog') t),'IMPRESSION',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=406) t),'PROMO-ERHAI-REPLAY',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-ERHAI-REPLAY') t),'vlog','2026-12-09 16:00:00');
INSERT IGNORE INTO ad_event(openid,content_id,event_type,billed,unit_price,plan_id,promo_code,campaign_id,site,created_at) VALUES('u_tourist04',(SELECT id FROM (SELECT id FROM recommend_content WHERE title='青岛海边骑行Vlog') t),'CLICK',1,0.05,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=406) t),'PROMO-ERHAI-REPLAY',(SELECT id FROM (SELECT id FROM ad_campaign WHERE promo_code='PROMO-ERHAI-REPLAY') t),'vlog','2026-12-09 16:00:00');
-- 11. 佣金：按成功订单补 20 条归因结算记录（order_no 唯一防重）
INSERT IGNORE INTO commission(order_no,openid,member_id,base_amount,rate,amount,plan_id,promo_code,created_at) VALUES('RICH-O001','u_tourist02',6,698.00,10.00,69.80,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=401) t),'PROMO-XIAMEN-HOTEL','2026-12-08 20:00:00');
INSERT IGNORE INTO commission(order_no,openid,member_id,base_amount,rate,amount,plan_id,promo_code,created_at) VALUES('RICH-O002','u_tourist03',7,516.00,10.00,51.60,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=402) t),'PROMO-HANGZHOU-FAMILY','2026-12-09 20:00:00');
INSERT IGNORE INTO commission(order_no,openid,member_id,base_amount,rate,amount,plan_id,promo_code,created_at) VALUES('RICH-O003','u_tourist04',8,152.00,10.00,15.20,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=403) t),'PROMO-XIAN-NIGHT','2026-12-10 20:00:00');
INSERT IGNORE INTO commission(order_no,openid,member_id,base_amount,rate,amount,plan_id,promo_code,created_at) VALUES('RICH-O004','u_tourist05',1,328.00,10.00,32.80,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=404) t),'PROMO-GUILIN-SCENERY','2026-12-11 20:00:00');
INSERT IGNORE INTO commission(order_no,openid,member_id,base_amount,rate,amount,plan_id,promo_code,created_at) VALUES('RICH-O005','u_tourist06',2,396.00,10.00,39.60,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=405) t),'PROMO-QINGDAO-FOOD','2026-12-12 20:00:00');
INSERT IGNORE INTO commission(order_no,openid,member_id,base_amount,rate,amount,plan_id,promo_code,created_at) VALUES('RICH-O006','u_tourist07',3,368.00,10.00,36.80,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=406) t),'PROMO-ERHAI-REPLAY','2026-12-13 20:00:00');
INSERT IGNORE INTO commission(order_no,openid,member_id,base_amount,rate,amount,plan_id,promo_code,created_at) VALUES('RICH-O007','u_tourist08',6,588.00,10.00,58.80,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=401) t),'PROMO-XIAMEN-HOTEL','2026-12-14 20:00:00');
INSERT IGNORE INTO commission(order_no,openid,member_id,base_amount,rate,amount,plan_id,promo_code,created_at) VALUES('RICH-O008','u_tourist09',7,1056.00,10.00,105.60,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=402) t),'PROMO-HANGZHOU-FAMILY','2026-12-15 20:00:00');
INSERT IGNORE INTO commission(order_no,openid,member_id,base_amount,rate,amount,plan_id,promo_code,created_at) VALUES('RICH-O009','u_tourist10',8,288.00,10.00,28.80,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=403) t),'PROMO-XIAN-NIGHT','2026-12-08 20:00:00');
INSERT IGNORE INTO commission(order_no,openid,member_id,base_amount,rate,amount,plan_id,promo_code,created_at) VALUES('RICH-O010','u_tourist11',1,458.00,10.00,45.80,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=404) t),'PROMO-GUILIN-SCENERY','2026-12-09 20:00:00');
INSERT IGNORE INTO commission(order_no,openid,member_id,base_amount,rate,amount,plan_id,promo_code,created_at) VALUES('RICH-O011','u_tourist12',2,2176.00,10.00,217.60,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=405) t),'PROMO-QINGDAO-FOOD','2026-12-10 20:00:00');
INSERT IGNORE INTO commission(order_no,openid,member_id,base_amount,rate,amount,plan_id,promo_code,created_at) VALUES('RICH-O012','u_tourist13',3,268.00,10.00,26.80,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=406) t),'PROMO-ERHAI-REPLAY','2026-12-11 20:00:00');
INSERT IGNORE INTO commission(order_no,openid,member_id,base_amount,rate,amount,plan_id,promo_code,created_at) VALUES('RICH-O013','u_tourist14',6,474.00,10.00,47.40,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=401) t),'PROMO-XIAMEN-HOTEL','2026-12-12 20:00:00');
INSERT IGNORE INTO commission(order_no,openid,member_id,base_amount,rate,amount,plan_id,promo_code,created_at) VALUES('RICH-O014','u_tourist15',7,328.00,10.00,32.80,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=402) t),'PROMO-HANGZHOU-FAMILY','2026-12-13 20:00:00');
INSERT IGNORE INTO commission(order_no,openid,member_id,base_amount,rate,amount,plan_id,promo_code,created_at) VALUES('RICH-O015','u_tourist16',8,336.00,10.00,33.60,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=403) t),'PROMO-XIAN-NIGHT','2026-12-14 20:00:00');
INSERT IGNORE INTO commission(order_no,openid,member_id,base_amount,rate,amount,plan_id,promo_code,created_at) VALUES('RICH-O016','u_tourist17',1,398.00,10.00,39.80,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=404) t),'PROMO-GUILIN-SCENERY','2026-12-15 20:00:00');
INSERT IGNORE INTO commission(order_no,openid,member_id,base_amount,rate,amount,plan_id,promo_code,created_at) VALUES('RICH-O017','u_tourist18',2,488.00,10.00,48.80,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=405) t),'PROMO-QINGDAO-FOOD','2026-12-08 20:00:00');
INSERT IGNORE INTO commission(order_no,openid,member_id,base_amount,rate,amount,plan_id,promo_code,created_at) VALUES('RICH-O018','u_tourist19',3,476.00,10.00,47.60,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=406) t),'PROMO-ERHAI-REPLAY','2026-12-09 20:00:00');
INSERT IGNORE INTO commission(order_no,openid,member_id,base_amount,rate,amount,plan_id,promo_code,created_at) VALUES('RICH-O019','u_tourist20',6,198.00,10.00,19.80,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=401) t),'PROMO-XIAMEN-HOTEL','2026-12-10 20:00:00');
INSERT IGNORE INTO commission(order_no,openid,member_id,base_amount,rate,amount,plan_id,promo_code,created_at) VALUES('RICH-O020','u_tourist01',7,528.00,10.00,52.80,(SELECT id FROM (SELECT id FROM plan_audit WHERE plan_id=402) t),'PROMO-HANGZHOU-FAMILY','2026-12-11 20:00:00');

SELECT 'ota.product' tbl,COUNT(*) n FROM ota_db.product UNION ALL SELECT 'ota.orders',COUNT(*) FROM ota_db.orders UNION ALL SELECT 'guide.content',COUNT(*) FROM guide_db.content UNION ALL SELECT 'vlog.content',COUNT(*) FROM vlog_db.content UNION ALL SELECT 'plat.account',COUNT(*) FROM platform_db.account UNION ALL SELECT 'plat.plan_audit',COUNT(*) FROM platform_db.plan_audit UNION ALL SELECT 'plat.ad_event',COUNT(*) FROM platform_db.ad_event UNION ALL SELECT 'plat.commission',COUNT(*) FROM platform_db.commission;
