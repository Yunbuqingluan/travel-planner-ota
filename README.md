# 智能旅游分销系统（Smart Travel Distribution System）

> Web 期末大作业 · 四站点联邦架构 · 第一个正式版本 v1.0

四个相互独立、各自独立数据库的网站，通过 HTTP API + appSecret 令牌鉴权串成一条完整的分销链路：**行为上报 → 用户画像 → 智能推荐 → 曝光点击幂等计费 → 佣金结算**。

技术栈：Tomcat 10.1 + Jakarta EE 10 + JDK 17 + MySQL 8/9 + Maven WAR，零第三方运行时依赖（自研 JSON 序列化、HTTP 客户端、密码哈希工具）。

## 站点

| 站点 | 上下文 | 数据库 | 主要功能 |
|---|---|---|---|
| OTA订票网 | `/ota` | `ota_db` | 产品检索、预订（并发锁）、订单查询、跨站推荐 |
| 营销平台（数据中台） | `/platform` | `platform_db` | 会员、注册登录、分销计划审核、投放活动与推广码、画像/推荐/计费/佣金/多维报表 |
| 旅游攻略网 | `/guide` | `guide_db` | 攻略浏览、目的地筛选、详情、注册登录、行为上报 |
| 旅游Vlog网 | `/vlog` | `vlog_db` | 视频浏览、目的地筛选、播放详情、注册登录、行为上报 |

## 分层与前后端分离

- 后端分层：`controller → service → service.impl → dao → model/dto`，工具类独立 `util`
- 前端：纯 HTML/CSS/JS + Fetch 调用 `/api/*`，统一响应 `{code, message, data}`
- 每站多页面：OTA（首页/详情/订单）、平台（前台门户 + 独立 admin 后台）、攻略与 Vlog（列表 + 详情）
- 响应式适配手机/平板；三视角角色隔离（`RoleGuard` 基于 session 角色鉴权，前端按角色渲染导航与内容，后端按身份过滤数据，详见 `README-ROLES.md`）

## 并发与一致性难点

- **库存原子扣减**：`UPDATE product SET stock=stock-? WHERE id=? AND stock>=? AND status='ON'`
- **防重复预订**：唯一索引 `uk_openid_product(openid, product_id)`
- **事务边界**：扣库存与写订单同一 Connection，异常整体回滚
- **幂等计费**：`ad_event` 唯一索引 + `INSERT IGNORE`，重复点击不重复计费
- **佣金幂等**：`commission.order_no` 唯一键，重复结算返回 `settled=false`
- **审核状态机**：`UPDATE plan_audit SET status=? WHERE id=? AND status='PENDING'`

## 快速开始

### 1. 准备数据库
```bash
cd sql
mysql -uroot -p < 01_ota_db.sql
mysql -uroot -p < 02_platform_db.sql
mysql -uroot -p < 03_guide_db.sql
mysql -uroot -p < 04_vlog_db.sql
mysql -uroot -p < 05_m3_extend.sql
mysql -uroot -p < 06_m4_extend.sql
mysql -uroot -p < 07_role_extend.sql
mysql -uroot -p < 08_unified_auth.sql
mysql -uroot -p < 09_order_cancel_fix.sql
mysql -uroot -p < 10_engagement_extend.sql
mysql -uroot -p < 11_content_extend.sql
mysql -uroot -p < 12_account_scope.sql
```

> 09：修复取消订单后记录消失（仅 SUCCESS 参与唯一约束）；10：收藏与浏览足迹表；11：攻略/Vlog 正文扩写；12：划分账号适用范围，新增各站点管理员/资源方登录账号，并标注 `member` 表机器账号。四个迁移均可重复执行。

### 2. 填写数据库连接（重要）
每个站点的 `src/main/resources/db.properties` **未提交到仓库**（含本机数据库口令，已被 `.gitignore` 排除）。
请将同目录下的 `db.properties.example` 复制为 `db.properties`，并填写你本机的 MySQL 口令：
```bash
cp ota/src/main/resources/db.properties.example ota/src/main/resources/db.properties
# 编辑 db.properties 中的 db.password
# platform / guide / vlog 同理
```

> 跨站调用令牌位于各站 `src/main/resources/cross.properties`，为演示用固定值，需与 `sql/02_platform_db.sql` 中 member 表的 `app_secret` 保持一致。

### 3. 构建与部署
```bash
mvn clean package -DskipTests   # 在每个站点目录执行
```
将生成的 `target/*.war` 放入 Tomcat `webapps/`，JDK 17 启动即可。

### 4. 体验三种视角
- 游客：用 `tourist01 / tourist123`（tourist01~tourist20 任意账号）在任一站点"登录/注册"，一处登录四站通用；也可不登录浏览公开内容。
- 资源方：用 `supplier1 / supplier123`（另有 supplier2、supplier3）登录，只能看到自己的计划、推广码、投放活动与效果报表。
- 营销方：用 `admin / admin123` 登录，进入全站后台审核计划、管理投放、查看报表与佣金。
（均为公开的课程演示账号，非真实凭证；统一账号详见 `README-AUTH.md`，三视角详见 `README-ROLES.md`。）

## 编码方案（防中文乱码，四重保险）
1. 所有静态 HTML/JS/CSS 带 UTF-8 BOM
2. HTML 内 `<meta charset="UTF-8">`
3. EncodingFilter 只对 `/api/*` 声明响应编码；静态资源走字节流，避免二次编码
4. 所有响应加 `Cache-Control: no-store` 禁缓存

## 接口速览
- OTA: `GET /api/products?city=`, `POST /api/book`, `GET /api/orders?openid=`, `GET /api/recommend`, `POST /api/ad`
- 平台: `/api/auth?action=register|login|verify|logout|me|role|members|isAdmin`, `/api/audit`, `/api/profile`, `/api/ad`, `/api/commission`, `/api/track`
  （统一账号：register 默认 TOURIST，可选 SUPPLIER，ADMIN 拒绝；verify 凭 token 换统一身份，四站共用；`/api/audit|/api/campaign|/api/report|/api/commission` 按角色过滤，详见 `README-AUTH.md` / `README-ROLES.md`）
- M4 投放: `GET /api/campaign?action=public&promo=`, `GET/POST /api/campaign`, `GET /api/report?group=summary|plan|site|day`
- 攻略/Vlog: `GET /api/contents?dest=|id=`, `GET /api/recommend`, `/api/user?action=register|login|me|logout`, `/api/track`

## 安全说明
- **仓库不含任何真实数据库口令**：`db.properties` 已通过 `.gitignore` 排除，仅提供脱敏模板。
- 仓库中的 `admin/admin123`、`sec_xxx` 等均为课程演示用的固定凭证，仅用于本地演示，请勿在公网环境使用真实数据。

## 文档
- `README-M3.md`：跨站主链路架构与验证
- `README-POLISH.md`：多页面、视觉美化与权限隔离
- `README-M4.md`：分销计划、投放活动、推广码归因与多维报表
- `README-ROLES.md`：游客 / 资源方 / 营销方三视角的可见范围、账号体系与后端隔离点
- `README-AUTH.md`：统一账号中心、20 个测试用户、一处登录四站通用的实现与验证
- `README-UX.md`：游客体验四批改进（去开发者视角、地址配置化、内容字段、下单闭环）与验证记录
