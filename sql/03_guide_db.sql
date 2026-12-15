-- 旅游攻略库（演示数据丰富版）
DROP DATABASE IF EXISTS guide_db;
CREATE DATABASE guide_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE guide_db;
CREATE TABLE site_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL UNIQUE,
  password_hash VARCHAR(128) NOT NULL,
  openid VARCHAR(64),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE content (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(200) NOT NULL,
  summary VARCHAR(300),
  body TEXT,
  video_url VARCHAR(300),
  destination VARCHAR(50),
  cover_url VARCHAR(300),
  author_id BIGINT,
  author_name VARCHAR(60),
  duration VARCHAR(20),
  view_count INT NOT NULL DEFAULT 0,
  status VARCHAR(20) NOT NULL DEFAULT 'PUBLISHED',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
INSERT INTO content(title,summary,body,destination,status,author_name,cover_url,duration,view_count) VALUES
('三亚潜水全攻略','第一视角记录亚龙湾潜水，新手也能看懂','<h3>潜水点推荐</h3><p>亚龙湾海水清澈，能见度高，适合初学潜水。建议上午下水，光线最好。</p><h3>注意事项</h3><p>记得带防水袋，遵守教练指引，保护海洋生态。</p>','三亚','PUBLISHED','旅行阿哲','/guide/images/covers/02-sanya-diving.jpg','8分钟',12800),
('成都美食地图','本地人私藏苍蝇馆子，辣得过瘾','<h3>必吃清单</h3><p>宽窄巷子周边小吃、建设路夜市、玉林串串香，每一口都是成都味道。</p><h3>避坑指南</h3><p>点菜先问辣度，备好肠胃药。</p>','成都','PUBLISHED','小鹿漫游','/guide/images/covers/07-chengdu-food.jpg','12分钟',9600),
('凤凰机场接机实录','落地三亚的第一段旅程','<h3>交通指南</h3><p>机场到市区约40分钟，可选择机场大巴、出租车或预约接机专车。</p><h3>温馨提示</h3><p>旺季建议提前预约，避免排队。</p>','三亚','PUBLISHED','旅途笔记','/guide/images/covers/03-airport-transfer.jpg','6分钟',7400),
('丽江古城慢游指南','在柔软时光里迷失方向','<h3>古城路线</h3><p>大水车、四方街、木府、狮子山，一天走完精华景点。</p><h3>美食推荐</h3><p>鸡豆凉粉、腊排骨火锅、鲜花饼，别错过。</p>','丽江','PUBLISHED','背包小陈','/guide/images/covers/10-lijiang-inn.jpg','15分钟',15200),
('玉龙雪山徒步攻略','近距离感受雪山之美','<h3>行程安排</h3><p>建议提前订索道票，早上出发避开人流。蓝月谷值得停留拍照。</p><h3>高原反应</h3><p>备好氧气瓶，放缓节奏，多喝水。</p>','丽江','PUBLISHED','阿May','/guide/images/covers/11-yulong-snow.jpg','10分钟',8800),
('大理洱海骑行日记','风花雪月的正确打开方式','<h3>骑行路线</h3><p>才村码头出发，沿环海西路骑行，全程约40公里，风景绝佳。</p><h3>最佳时间</h3><p>清晨或傍晚光线柔和，适合拍照。</p>','大理','PUBLISHED','风之旅人','/guide/images/covers/12-erhai-cycling.jpg','9分钟',6300),
('蜈支洲岛玩乐全攻略','三亚必打卡的海岛','<h3>水上项目</h3><p>潜水、摩托艇、拖伞应有尽有，建议提前网购套票更划算。</p><h3>上岛须知</h3><p>注意防晒，备好换洗衣物，关注天气。</p>','三亚','PUBLISHED','嘟嘟','/guide/images/covers/05-wuzhizhou-island.jpg','11分钟',11300),
('九寨沟三日纯玩攻略','童话世界的深度游','<h3>行程规划</h3><p>第一天成都出发，第二天沟内游览，第三天返程。五花海、诺日朗瀑布必看。</p><h3>装备建议</h3><p>保暖衣物、相机、充足电池。</p>','成都','PUBLISHED','海边的卡夫卡','/guide/images/covers/08-jiuzhaigou.jpg','13分钟',5200);
