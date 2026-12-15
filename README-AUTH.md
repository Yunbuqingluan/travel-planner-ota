# 统一账号中心（M5）

四个站点从"四套身份"升级为**一套账号、一处登录、四站通用**。游客不再手填 openid，改用真实注册登录；资源方、营销方角色保持不变。

## 架构

```
           ┌─────────────────────────────┐
           │  平台 platform_db.account   │  ← 唯一身份源
           │  ADMIN / SUPPLIER / TOURIST  │
           │  token + openid              │
           └──────────────┬──────────────┘
                          │ /platform/api/auth
        register / login / verify / logout / me
                          │
   ┌──────────┬───────────┼───────────┬──────────┐
   │  OTA     │  攻略网   │  Vlog网   │  营销平台 │
   │ 首页/详情/订单  首页/详情  首页/详情   三视角   │
   └──────────┴───────────┴───────────┴──────────┘
        四站同源于 localhost:8080（跨域名需另做 SSO），localStorage 按 origin 共享
        → 存 travel_auth = {token, openid, username, role}
        → 一处登录，四站顶栏自动显示同一身份
        → 业务请求带 Authorization: Bearer <token>，后端向平台核验后才认 openid
```

## 身份机制

- 四站均引入 `js/auth.js`（`window.TravelAuth`），统一调用平台 `/platform/api/auth`。
- OTA / 攻略 / Vlog 的登录入口是右上角按钮打开的居中遮罩弹窗（与营销平台一致），页面底部不再放登录表单；详情页、订单页、确认页同样可打开，点遮罩或"关闭"退出。`guide/vlog/js/app.js` 无条件调用 `renderHeader()`，避免静态表单移除后弹窗不初始化。
- 登录后返回 `token`（有效期 24h）和 `openid`（`u_用户名`），存浏览器 `localStorage.travel_auth`。
- 页面加载时以 POST 方式 `verify` 校验 token（避免 token 出现在 URL），失效自动清除；各站业务（下单、订单、推荐、行为上报）由后端从 token 解析 openid，不再相信前端参数。
- 平台首页 `portal.js` 将 `TOURIST` 归为游客视图，能看到公开推荐与四站导览，看不到后台数据。

## 测试账号

| 账号                        | 密码            | 角色       | 用途                                           |
| ------------------------- | ------------- | -------- | -------------------------------------------- |
| `tourist01` ~ `tourist40` | `tourist123`  | TOURIST  | 40 个游客测试账号（08 脚本 20 个 + 13 脚本 20 个），跨站体验统一身份 |
| supplier1 ~ `supplier6`   | `supplier123` | SUPPLIER | 资源方，看自己的计划/投放/佣金                             |
| `admin`                   | `admin123`    | ADMIN    | 营销方，全站审核/报表/后台                               |

公开注册入口：四站任意页面右上角"登录/注册"→ 切到"注册"，只能创建 TOURIST；`ADMIN` 角色注册一律拒绝（Dao 层白名单）。平台登录弹窗里的注册创建 SUPPLIER。

## 账号区分（12 迁移）

系统里有**两张不同的账号表**，不要混用：

| 表         | 用途                               | 能否登录前台 |
| --------- | -------------------------------- | ------ |
| `account` | 人的统一登录账号，含 token/openid          | 是      |
| `member`  | 跨站接口签名用的机器账号，`app_secret` 参与请求签名 | 否      |

`member` 里的 `sanya_supplier` / `chengdu_supplier` / `lijiang_supplier` / `xiamen_supplier` / `hangzhou_supplier` / `xian_supplier` 是**资源方接口客户端身份**，`guide_webmaster` / `vlog_webmaster` 是**攻略网/Vlog 网站点客户端身份**，它们只用于 `HttpApiClient` 调用平台接口，不是管理员账号，也没有登录密码。12 迁移给它们加了 `account_type`（`SUPPLIER_CLIENT` / `SITE_CLIENT`）和 `site_scope` 字段以便区分；13 迁移补充后三个资源方机器账号及其对应的 `supplier4~6` 登录账号。

`account` 表的角色按站点/职责拆开：

| 账号                                                  | 密码            | 角色              | site_scope         | 作用                        |
| --------------------------------------------------- | ------------- | --------------- | ------------------ | ------------------------- |
| `admin`                                             | `admin123`    | `ADMIN`         | PLATFORM           | 营销平台管理员：审核分销计划、投放、全站报表与佣金 |
| `supplier1~6`                                       | `supplier123` | `SUPPLIER`      | PLATFORM           | 营销平台分销资源方：只看自己名下计划/活动/佣金  |
| `ota_admin`                                         | `site123456`  | `SITE_ADMIN`    | OTA                | OTA 站管理员，只在 OTA 站点有效      |
| `guide_admin`                                       | `site123456`  | `SITE_ADMIN`    | GUIDE              | 攻略站管理员，只在攻略站有效            |
| `vlog_admin`                                        | `site123456`  | `SITE_ADMIN`    | VLOG               | Vlog 站管理员，只在 Vlog 站有效     |
| `ota_supplier` / `guide_supplier` / `vlog_supplier` | `site123456`  | `SITE_SUPPLIER` | OTA / GUIDE / VLOG | 各站点资源方，只在对应站点有效           |
| `tourist01~40`                                      | `tourist123`  | `TOURIST`       | ALL                | 游客，四站通用                   |

`SITE_ADMIN` / `SITE_SUPPLIER` 在营销平台按游客授权，看不到后台数据；三站顶栏会显示角色后缀（如"站点管理员"），营销平台顶栏显示 `用户名（展示名）`。

## 登录入口修复（2026-12-15 19:00）

此前部分页面点"登录/注册"没有反应，现已修复：

- OTA / 攻略 / Vlog：`js/auth.js` 的 `renderHeader()` 在缺少 `#auth-panel` 的页面（详情页、订单页、确认页）自动补建登录表单；按钮、表单、错误提示与登录后刷新全部生效。表单取值改用 `form.elements['字段']`，避免与表单内置属性冲突。
- 营销平台：`js/portal.js` 把右上角"登录/注册"按钮绑定到登录弹窗；登录成功后把 `token/openid/role` 写入同一个 `localStorage.travel_auth`，登出时清理。此前平台只写会话、不写令牌，导致在三站登录后平台仍显示游客。
- 服务端 `RoleGuard.current()` 增加 `Authorization: Bearer <token>` 兜底：没有会话时向平台核验令牌，因此三站登录状态在平台同样有效；`AuthServlet` 增加 POST `logout`，令牌不再出现在 URL。

验证：OTA 首页、OTA 详情/订单、攻略详情、Vlog 首页均可点按钮完成登录；平台 `admin/admin123` 登录后显示营销方并可进入资源方页面，`supplier1/supplier123` 访问管理员接口返回 `FORBIDDEN`；只带 token（无会话）请求 `/api/auth?action=me` 返回 `SUCCESS:ADMIN`；登出后 token 失效，业务接口返回 `NOT_LOGIN`。

## 数据库变更

`sql/08_unified_auth.sql`（在 01~07 之后执行）：

- `account` 加 `openid` / `token` / `token_expire` 字段，`openid` 建唯一索引；
- 已有账号补 `openid=u_用户名`；
- 插入 20 个 TOURIST 测试用户。

`sql/13_rich_test_data.sql`（在 01~12 之后执行，可重复运行）：

- 账号：再补 20 个 TOURIST（tourist21~~40）和 3 个资源方登录账号（supplier4~~6），同步补 3 个 `member` 机器账号；
- 角色验证：`supplier4/supplier123` 登录后只能看到厦门资源方的 1 个计划、2 条活动；`tourist21/tourist123` 可登录并查询订单；
- 其他表只新增演示数据，不修改表结构、不覆盖既有业务记录。

## 全链路验证（2026-12-15 实测）

- API：登录 tourist01 拿到 token → verify 返回统一身份；新注册 tourist_new 成功；注册 ADMIN 返回 FORBIDDEN。
- 业务：用 `u_tourist01` 在 OTA 下单 398 元，订单正确归属；推荐按同一 openid 聚合。
- 浏览器：OTA 注册/authdemo01 登录后，攻略站、Vlog 站、平台顶栏均自动显示 `authdemo01`，openid 一致为 `u_authdemo01`；中文与布局正常，截图在 `D:/shots/auth/`。
- 平台游客视图：role=VISITOR，公开推荐正常渲染，无后台数据泄露。

## 安全边界

- 角色白名单：公开注册仅 TOURIST/SUPPLIER，ADMIN 必须数据库分配。
- token 存服务端 `account.token`，登出置空；校验带 `token_expire` 时效。
- 资源方数据隔离逻辑（M4.1）不变，仍按 memberId 过滤。

## 备注

- 测试账号与演示口令均为课程演示用途，非真实凭证。
- 视频源为 B 站 iframe 测试链接（见 README-M4 后的 Vlog 改造），部署正式服务器后可扩充。
