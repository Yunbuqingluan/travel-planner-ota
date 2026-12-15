-- M4.1 三视角角色体系：游客 / 资源方(SUPPLIER) / 营销方(ADMIN)
-- 在 01~06 脚本之后执行；用于给资源方独立登录身份并与 member 表绑定
USE platform_db;

ALTER TABLE account
  ADD COLUMN member_id BIGINT NULL,
  ADD COLUMN display_name VARCHAR(64);

-- 演示资源方账号：supplier123 的 SHA-256(salt+raw) 值，与 PasswordUtil 一致
INSERT INTO account(username,password_hash,role,member_id,display_name) VALUES
('supplier1','822544d390b3f743e241bace5ac27b276d2dabdd8b8fb1c695be039875c0ee71','SUPPLIER',1,'三亚海旅资源方'),
('supplier2','822544d390b3f743e241bace5ac27b276d2dabdd8b8fb1c695be039875c0ee71','SUPPLIER',2,'成都美食资源方'),
('supplier3','822544d390b3f743e241bace5ac27b276d2dabdd8b8fb1c695be039875c0ee71','SUPPLIER',3,'丽江文旅资源方');

UPDATE account SET display_name='营销运营' WHERE username='admin';

-- 说明：公开注册只允许 SUPPLIER，注册时自动创建 member 记录并回写 member_id；
-- 营销方 ADMIN 账号只能由数据库/运维分配，注册接口不再接受角色自选。
