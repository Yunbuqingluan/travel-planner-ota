-- 旅游Vlog库（演示数据丰富版）
DROP DATABASE IF EXISTS vlog_db;
CREATE DATABASE vlog_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE vlog_db;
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
-- video_url 存 B 站官方 iframe 播放地址（player.bilibili.com），前端直接嵌入播放
-- 以下 BV 号均于 2026-12-15 通过 B 站 view 接口验证有效（code=0）
INSERT INTO content(title,summary,video_url,destination,status,author_name,cover_url,duration,view_count) VALUES
('三亚潜水Vlog｜水下世界太震撼','第一视角记录亚龙湾潜水','https://player.bilibili.com/player.html?bvid=BV13h5Kz4EfC&page=1&high_quality=1','三亚','PUBLISHED','潜水阿杰','/vlog/images/covers/02-sanya-diving.jpg','8分钟',12800),
('凤凰机场接机实录','落地三亚的第一段旅程','https://player.bilibili.com/player.html?bvid=BV1Dz4y1D7Gs&page=1&high_quality=1','三亚','PUBLISHED','小鹿漫游','/vlog/images/covers/03-airport-transfer.jpg','6分钟',7400),
('蜈支洲岛一日游｜海岛日记','阳光沙滩与碧海蓝天','https://player.bilibili.com/player.html?bvid=BV11MVoznECs&page=1&high_quality=1','三亚','PUBLISHED','海岛日记','/vlog/images/covers/05-wuzhizhou-island.jpg','10分钟',11300),
('成都美食探店｜辣到停不下来','苍蝇馆子深度体验','https://player.bilibili.com/player.html?bvid=BV1tbGgz4EST&page=1&high_quality=1','成都','PUBLISHED','吃货小林','/vlog/images/covers/07-chengdu-food.jpg','12分钟',9600),
('丽江古城慢生活Vlog','寻找柔软时光','https://player.bilibili.com/player.html?bvid=BV1XvdxYgEkX&page=1&high_quality=1','丽江','PUBLISHED','丽江慢游','/vlog/images/covers/10-lijiang-inn.jpg','9分钟',8800),
('玉龙雪山登顶实录','挑战海拔4680米','https://player.bilibili.com/player.html?bvid=BV1geL96CEP6&page=1&high_quality=1','丽江','PUBLISHED','雪山老驴','/vlog/images/covers/11-yulong-snow.jpg','11分钟',15200),
('大理洱海骑行｜风花雪月','环海西路一路向西','https://player.bilibili.com/player.html?bvid=BV1yb421H7uu&page=1&high_quality=1','大理','PUBLISHED','骑行小球','/vlog/images/covers/12-erhai-cycling.jpg','7分钟',6300);
