# 三视角角色化改造（M4.1）

目标：让游客、资源方、营销方登录后看到的信息与自己的职责严格匹配，前端不展示无关入口，后端同时按身份过滤数据，避免靠"隐藏按钮"做权限。

## 一、三种视角的可见范围

| 视角 | 身份 | 能看到 | 不能看到 |
|---|---|---|---|
| 游客 | 未登录 | 四站导览、公开推荐、推广活动详情（落地页）、登录/注册入口 | 提交计划、推广码管理、投放活动、任何报表、佣金、会员、审核操作 |
| 资源方 | SUPPLIER | 自己提交的计划及审核状态、自己计划的推广码、自己名下的投放活动（可启停）、自己计划的曝光/点击/收入/归因佣金 | 其他资源方的计划与数据、审核操作、全站统计、会员列表、全站佣金 |
| 营销方 | ADMIN | 全站计划审核、全站投放活动启停、全站报表、数据中台统计、会员列表、全站佣金明细 | 无需提交计划（提交属于资源方动作，页面已隐藏） |

## 二、演示账号

| 账号 | 密码 | 说明 |
|---|---|---|
| 不登录 | — | 游客视角 |
| supplier1 | supplier123 | 三亚海旅资源方（member_id=1） |
| supplier2 | supplier123 | 成都美食资源方（member_id=2） |
| supplier3 | supplier123 | 丽江文旅资源方（member_id=3） |
| supplier4 | supplier123 | 厦门海景资源方（member_id=6，13 迁移新增） |
| supplier5 | supplier123 | 杭州亲子资源方（member_id=7，13 迁移新增） |
| supplier6 | supplier123 | 西安夜游资源方（member_id=8，13 迁移新增） |
| admin | admin123 | 营销方管理员 |

公开注册入口只能创建 SUPPLIER 账号，并自动创建 member 记录绑定 member_id；**无法注册 ADMIN**。这些均为课程演示账号，不涉及数据库口令。

## 三、数据库扩展

执行顺序：`01 → 02 → 03 → 04 → 05 → 06 → 07 → 08 → 09 → 10 → 11 → 12 → 13`。角色隔离表结构由 07 引入，账号范围由 12 补全，13 只补充演示数据。

`sql/07_role_extend.sql`：
- `account` 增加 `member_id`、`display_name` 两列，把资源方账号与 `member` 表关联；
- 插入三个演示资源方账号；
- 营销方账号仍为 `admin`。

## 四、后端隔离点

统一入口 `edu.travel.platform.util.RoleGuard`：`role()` / `isAdmin()` / `isSupplier()` / `inBackstage()` / `memberId()`。

| 接口 | 游客 | 资源方 | 营销方 |
|---|---|---|---|
| `GET /api/audit` | FORBIDDEN | 仅 `supplier_id = 当前 member_id` | 全部 |
| `POST /api/audit?action=submit` | FORBIDDEN | 允许，`supplierId` 从 session 取，忽略前端传值 | 允许，可指定归属 |
| `POST /api/audit?action=review` | FORBIDDEN | FORBIDDEN | 允许，审核人写入登录账号 |
| `GET/POST /api/campaign` | 仅 `action=public` 可用 | 仅自己计划下的活动，启停同样受限 | 全部 |
| `GET /api/report` | FORBIDDEN | 计划/站点/日期/汇总全部按计划归属过滤 | 全站 |
| `GET /api/commission` | FORBIDDEN | 仅 `member_id = 当前 member_id` | 全部 |
| `GET /api/ad` | FORBIDDEN | FORBIDDEN | 数据中台全站统计 |
| `GET /api/auth?action=members` | FORBIDDEN | FORBIDDEN | 允许 |

补充防护：资源方账号若未绑定 `memberId`，所有列表直接返回空集，绝不降级为全站；注册接口强制角色为 SUPPLIER，堵住原先"自选 ADMIN"的越权漏洞。

## 五、前端统一角色壳

`platform/js/portal.js` 提供 `Portal.init({page, roles, onReady})`：
- 请求 `/api/auth?action=me` 获取当前身份；
- 按 `data-roles="visitor,supplier,admin"` 显示/隐藏导航项与内容区块（同时清除 `hidden` 属性，避免区块留空）；
- 统一注入登录/注册弹窗、身份徽章、退出按钮；
- 页面角色不在 `roles` 白名单时显示无权限卡片，后端仍做二次校验。

页面改动：
- `index.html`：游客看公开导览与推荐；资源方看"我的推广工作台"；营销方看"营销运营驾驶舱"。
- `partner.html`：提交计划仅资源方可见；营销方看到全站计划总览但不显示提交表单。
- `campaigns.html`、`report.html`：标题、说明、统计标签与表格列按角色切换，资源方不出现"资源方"列。
- `admin.html`：仅营销方可进入。
- `landing.html`：公开落地页，导航只保留当前身份可用项。
- `css/style.css`：新增角色徽章、视角横幅、快捷入口卡、数据范围提示、登录弹窗、无权限卡片样式；统一各页重复的表格样式。

## 六、验证结果

- 游客访问 `/api/audit` → `FORBIDDEN`；游客导航只有"平台首页、推广落地页"。
- 注册时传 `role=ADMIN` → 实际创建的是 SUPPLIER 账号，登录后角色仍为 SUPPLIER。
- 07 基线：supplier1 只看 `[301]`、2 条活动；supplier2 只看 `[302]`、1 条活动；admin 看全部 3 个计划、4 条活动。
- 13 数据后：admin 报表为 12 个计划（9 个已审核）、16 条活动、49 条广告事件；supplier4 只看到厦门 1 个计划、2 条活动，无法看到其他资源方数据。
- supplier1 提交计划自动绑定自己的 `memberId`，其他资源方看不到该计划；资源方调用审核接口返回 `FORBIDDEN`。
- 佣金列表：supplier1 只看到归属自己的记录。
- 截图：`D:/shots/roles/`（游客首页、资源方首页/中心/报表、营销方首页/后台/报表），中文与布局正常。

## 七、三个“资源方”身份的边界（v1.2.0 起统一归属）

系统里出现三种都叫“资源方”的身份，容易混淆，这里一次性说清：

| 身份 | 位置 | 能否登录 | 数据归属 |
|---|---|---|---|
| `SUPPLIER`（分销资源方） | 营销平台 `account` 表，如 supplier1 | 能，密码 supplier123 | 绑定 `member_id`，如 supplier1 → member 1（三亚资源方） |
| `SITE_SUPPLIER`（站点资源方） | 各站点 `account` 表，如 ota_supplier / guide_supplier / vlog_supplier | 能，密码 site123456 | 无直接 member_id；服务端按 `site_scope` 映射：OTA→member 1、GUIDE→member 2、VLOG→member 3 |
| 机器账号（如 sanya_supplier） | 营销平台 `member` 表 | 不能登录，仅供跨站接口签名 | 代表资源方主体，是计划/佣金最终归属的 `member_id` |

要点：

- 三者最终都以 `member_id` 统一数据归属。`RoleGuard.memberId()` 对平台资源方直接取绑定值，对站点资源方按 `site_scope` 映射，所以“在 OTA 用 ota_supplier 提交的计划”与“在平台用 supplier1 看到的计划”是同一份数据。
- `SITE_SUPPLIER` 在营销平台被 `portal.js` 视作 `SUPPLIER`，可进入资源方中心、报表与效果回溯；站点管理员 `SITE_ADMIN` 仍只在自己站点有效，进不了营销后台。
- 机器账号只用于四站之间的 appId/appSecret 签名调用（如订单上报、佣金结算），不作为可登录的人。
- 因此“一个三亚资源方”虽然有三张身份表记录，但看计划、投放、佣金、效果回溯时看到的是同一份归属数据，不再各看各的。

## 八、安全说明

所有账号口令、appSecret 均为课程演示值；真实数据库口令未写入任何脚本或文档，`db.properties` 仍由 `.gitignore` 排除。
