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
  status VARCHAR(20) NOT NULL DEFAULT 'PUBLISHED',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
INSERT INTO content(title,summary,video_url,destination,status) VALUES
('三亚潜水Vlog｜水下世界太震撼','第一视角记录亚龙湾潜水','https://example.com/vlog/sanya-dive.mp4','三亚','PUBLISHED'),
('凤凰机场接机实录','落地三亚的第一段旅程','https://example.com/vlog/airport-pickup.mp4','三亚','PUBLISHED'),
('蜈支洲岛一日游｜海岛日记','阳光沙滩与碧海蓝天','https://example.com/vlog/wuzhizhou.mp4','三亚','PUBLISHED'),
('成都美食探店｜辣到停不下来','苍蝇馆子深度体验','https://example.com/vlog/chengdu-food.mp4','成都','PUBLISHED'),
('丽江古城慢生活Vlog','寻找柔软时光','https://example.com/vlog/lijiang-oldtown.mp4','丽江','PUBLISHED'),
('玉龙雪山登顶实录','挑战海拔4680米','https://example.com/vlog/yulong-snow.mp4','丽江','PUBLISHED'),
('大理洱海骑行｜风花雪月','环海西路一路向西','https://example.com/vlog/dali-erhai.mp4','大理','PUBLISHED');
