-- 统一账号中心：游客 TOURIST 角色 + 登录 token + 20 个测试用户
-- 在 01~07 脚本之后执行。四站共用 platform_db.account 作为唯一身份源。
USE platform_db;

-- 兼容 07 脚本新增的 member_id/display_name，本脚本再补 openid 与 token
ALTER TABLE account
  ADD COLUMN openid VARCHAR(64) NULL,
  ADD COLUMN token VARCHAR(128) NULL,
  ADD COLUMN token_expire DATETIME NULL;

-- 给已有管理员/资源方补 openid（用用户名，保证唯一）
UPDATE account SET openid = CONCAT('u_', username) WHERE openid IS NULL;

-- 统一 openid 加唯一索引（允许历史 NULL 已填，故可建）
CREATE UNIQUE INDEX uk_account_openid ON account(openid);

-- 20 个测试游客账号：tourist01 ~ tourist20，统一密码 tourist123
-- 密码哈希 = SHA256('platform_salt_2026' + 'tourist123')，与 PasswordUtil 一致
INSERT INTO account(username, password_hash, role, openid, display_name) VALUES
('tourist01','67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27','TOURIST','u_tourist01','游客01'),
('tourist02','67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27','TOURIST','u_tourist02','游客02'),
('tourist03','67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27','TOURIST','u_tourist03','游客03'),
('tourist04','67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27','TOURIST','u_tourist04','游客04'),
('tourist05','67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27','TOURIST','u_tourist05','游客05'),
('tourist06','67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27','TOURIST','u_tourist06','游客06'),
('tourist07','67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27','TOURIST','u_tourist07','游客07'),
('tourist08','67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27','TOURIST','u_tourist08','游客08'),
('tourist09','67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27','TOURIST','u_tourist09','游客09'),
('tourist10','67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27','TOURIST','u_tourist10','游客10'),
('tourist11','67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27','TOURIST','u_tourist11','游客11'),
('tourist12','67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27','TOURIST','u_tourist12','游客12'),
('tourist13','67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27','TOURIST','u_tourist13','游客13'),
('tourist14','67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27','TOURIST','u_tourist14','游客14'),
('tourist15','67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27','TOURIST','u_tourist15','游客15'),
('tourist16','67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27','TOURIST','u_tourist16','游客16'),
('tourist17','67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27','TOURIST','u_tourist17','游客17'),
('tourist18','67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27','TOURIST','u_tourist18','游客18'),
('tourist19','67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27','TOURIST','u_tourist19','游客19'),
('tourist20','67f5eb804cf1b5f245e04d9ba69081e081bfe973d6c4772c775660e9d9da4a27','TOURIST','u_tourist20','游客20');

-- 说明：公开注册入口（register）创建 TOURIST，openid=u_用户名；
-- ADMIN/SUPPLIER 仍只能由数据库分配，注册不接受角色自选。
