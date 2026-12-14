-- 营销平台库（数据中台）
DROP DATABASE IF EXISTS platform_db;
CREATE DATABASE platform_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE platform_db;

CREATE TABLE member (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL UNIQUE,
  app_secret VARCHAR(128),
  role VARCHAR(20) NOT NULL DEFAULT 'WEBMASTER',
  status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE account (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL UNIQUE,
  password_hash VARCHAR(128) NOT NULL,
  role VARCHAR(20) NOT NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE plan_audit (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  plan_id BIGINT NOT NULL,
  title VARCHAR(200),
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  reviewer VARCHAR(64),
  reviewed_at DATETIME,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE user_profile (
  openid VARCHAR(64) PRIMARY KEY,
  top_destination VARCHAR(50),
  behavior_count INT NOT NULL DEFAULT 0,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE recommend_content (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(200) NOT NULL,
  destination VARCHAR(50),
  site VARCHAR(20),
  ref_id BIGINT,
  enabled INT NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE ad_event (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  openid VARCHAR(64),
  content_id BIGINT,
  event_type VARCHAR(20) NOT NULL,
  billed INT NOT NULL DEFAULT 0,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_imp (openid, content_id, event_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE commission (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  member_id BIGINT,
  amount DECIMAL(10,2) DEFAULT 0,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO member(username,app_secret,role,status) VALUES
('sanya_supplier','sec_supplier_001','SUPPLIER','ACTIVE'),
('chengdu_supplier','sec_supplier_002','SUPPLIER','ACTIVE'),
('lijiang_supplier','sec_supplier_003','SUPPLIER','ACTIVE'),
('guide_webmaster','sec_guide_001','WEBMASTER','ACTIVE'),
('vlog_webmaster','sec_vlog_001','WEBMASTER','ACTIVE');

INSERT INTO account(username,password_hash,role) VALUES
('admin','c659b504d25c91fc4cb1dc6783878e7474053e2f21b6699076bc492f16e4347a','ADMIN');

INSERT INTO recommend_content(title,destination,site,ref_id,enabled) VALUES
('三亚潜水体验单人票','三亚','ota',2,1),
('亚龙湾海景酒店3晚套餐','三亚','ota',1,1),
('蜈支洲岛一日游套票','三亚','ota',5,1),
('三亚攻略精选','三亚','guide',1,1),
('成都美食地图精选','成都','guide',2,1),
('成都宽窄巷子美食套餐','成都','ota',7,1),
('三亚潜水Vlog·水下世界','三亚','vlog',1,1),
('凤凰机场接机实录','三亚','vlog',2,1),
('丽江古城慢生活Vlog','丽江','vlog',5,1),
('玉龙雪山攻略','丽江','guide',6,1);
