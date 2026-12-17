# 智能旅游分销系统（Smart Travel Distribution System）

> Web 期末大作业 · 四站点联邦架构 · 当前版本 v1.3.0（营销方数据闭环：实时分成、游客画像、ID归一、净收益对账、产品管理）

四个相互独立、各自独立数据库的网站，通过 HTTP API + appSecret 令牌鉴权串成一条完整的分销链路：**行为上报 → 用户画像 → 智能推荐 → 曝光点击幂等计费 → 佣金结算**。

技术栈：Tomcat 10.1 + Jakarta EE 10 + JDK 17 + MySQL 8/9 + Maven WAR，零第三方运行时依赖（自研 JSON 序列化、HTTP 客户端、密码哈希工具）。

## v1.3.0 更新摘要（营销方视角审计整改）

- 【P0-A 媒体分成实时化】新增曝光/点击计费时实时写入 `media_settlement`，不再只靠迁移回填的历史快照；分成比例 `MEDIA_SHARE_RATE` 与结算周期可在媒体结算页由营销方配置，变更写入 `settlement_config_log`；支持批量结算生成批次号（`sql/23`）。
- 【P0-B 游客搜索上报】四站同源共享匿名访客 ID（`anonVisitId`），未登录游客搜索也上报 `behavior_log`/画像；「搜三亚机票→看攻略出亚龙湾」对游客成立。服务端只接受 `anon_` 前缀匿名 ID，防冒充登录用户。
- 【P0-C ID 归一】新增 `content_link` 映射 `material.id ↔ recommend_content.id`，推广码归因与产品报表不再靠两套自增 ID 数值巧合关联（`sql/24`）。
- 【P1 运营效率】最常去目的地改为按行为频次统计；报表补净收益对账（广告收入−媒体分成−订单佣金）、点击率/转化率/投产比；推荐位支持置顶、加权、出价排序（`sql/25`）；会员档案可维护 member_id 绑定、角色、站点范围；画像支持行为溯源。
- 【P2 规范】攻略/Vlog 推荐卡补 IMPRESSION 曝光上报（游客匿名）；审核支持批量通过/拒绝；佣金与媒体分成支持批量结算；营销后台新增 OTA 产品管理（新增/改价改库存/上下架）。

## v1.2.0 更新摘要

- 投放自主配置：资源方提交计划时可自定单价、预算周期（总/日）、投放站点、广告位、投放时段与起止日期；审核通过后按配置自动生成投放活动，不再写死两条。
- 预算口径升级：按单价计费并支持日预算按当日累计限额，耗尽自动停投；时段（全天/工作日/周末/夜间）与起止日期不在窗口内不计费。
- 媒体效果回溯：攻略网/Vlog 网新增“投放效果”页，资源方查看自己素材在哪些文章/视频页曝光、落地页与逐条明细，服务端按 member 隔离；营销方看全站（`sql/22` 回填历史展示内容）。
- 佣金结算闭环：佣金增加待结/已结状态与对账凭证，营销后台可按计划/产品/状态/时间筛选、分页，并批量标记已结。
- 三个资源方身份边界：`SUPPLIER`（平台分销资源方，绑定 member）、`SITE_SUPPLIER`（站点资源方，按 siteScope 映射到同一 member）、`sanya_supplier` 等 `member` 表中的机器账号（仅用于跨站签名，不可登录）。三者最终以 member_id 统一数据归属，详见 `README-ROLES.md`。

## v1.1.2 更新摘要

- 资源方身份统一：站点资源方（SITE_SUPPLIER）按站点映射到平台资源方 member，OTA 提交与查看计划、平台资源方中心、报表与佣金归属一致。
- OTA 计划列表修复：`plans.html` 改走 OTA 网关并携带登录令牌，站点资源方不再看到空列表。
- 素材归属：新增资源方自建素材入口，公共素材共享、自建素材仅归属资源方可用；计划提交校验素材归属。
- 审核反馈：驳回必须填写原因，资源方可见驳回原因；支持资源方撤回待审核计划。
- 预算口径统一：OTA、平台首页、资源方中心、管理后台统一展示“预算上限/已用”，展示审核人/驳回原因与提交时间。
- 效果指标：报表增加点击率、转化率、投产比（归因 GMV / 推广成本）与 GMV，趋势数据保留。
- 佣金可配置：计划级佣金比例（默认 10%）随推广码归因结算生效。

## v1.1.1 更新摘要

- 三站首页：搜索栏置顶、本站精选 + “查看全部”二级页、跨站推荐置底且只显示 4 条。
- OTA：按机票/酒店/门票/美食/跟团游/接送机分区展示，每区 4 条并支持对应类型的全部页。
- 收藏：卡片与详情页的“☆ 收藏”按钮清晰可见，支持“我的收藏”与“浏览足迹”。
- 分销闭环：媒体站长结算隔离、素材与预算控制、会员画像管理、产品维度报表、下单上报 outbox 失败重试。
- 账号与体验：真实注册登录、统一弹窗登录、角色与站点范围隔离、后台仅管理员可见、20+ 测试账号。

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
- **防重复预订**：生成列 `active_key` + 唯一索引 `uk_active_order`，仅 `SUCCESS` 订单参与唯一约束，取消后可重购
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
mysql -uroot -p < 13_rich_test_data.sql
mysql -uroot -p < 14_flight_extend.sql
mysql -uroot -p < 15_webmaster_settlement.sql
mysql -uroot -p < 16_material_budget.sql
mysql -uroot -p < 17_member_profile_manage.sql
mysql -uroot -p < 18_product_report.sql
mysql -uroot -p < 19_track_outbox.sql
mysql -uroot -p < 20_supplier_feedback.sql
mysql -uroot -p < 21_commission_rate.sql
mysql -uroot -p < 22_campaign_config_settlement.sql
mysql -uroot -p < 23_media_settlement_live.sql
mysql -uroot -p < 24_content_id_link.sql
mysql -uroot -p < 25_recommend_ranking.sql
```

> 09：修复取消订单后记录消失（仅 SUCCESS 参与唯一约束）；10：收藏与浏览足迹表；11：攻略/Vlog 正文扩写；12：划分账号适用范围，新增各站点管理员/资源方登录账号，并标注 `member` 表机器账号；13：批量补充演示数据；14：机票产品字段与 12 条航班数据；15：可登录媒体站长账号 + 曝光点击 70% 分成结算表；16：真实素材表 + 计划预算上限与超限停投；17：会员启用状态 + 画像维护审计；18：ad_event/commission 产品维度回填；19：跨站上报本地补偿队列；20：素材归属、驳回原因与预算口径统一；21：计划级佣金比例与 GMV 口径；22：投放单价/周期/站点/广告位/时段配置、佣金结算状态、媒体展示位置回填；23：媒体分成实时结算配置与批次；24：素材与推荐内容 ID 映射；25：推荐置顶/加权/出价。这些迁移均可重复执行。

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
- 游客：用 `tourist01 / tourist123`（tourist01~tourist40 任意账号）在任一站点"登录/注册"，一处登录四站通用；也可不登录浏览公开内容。
- 资源方：用 `supplier1 / supplier123`（另有 supplier2~supplier6）登录，只能看到自己的计划、推广码、投放活动与效果报表。
- 营销方：用 `admin / admin123` 登录，进入全站后台审核计划、管理投放、查看报表与佣金。
- 媒体站长：用 `webmaster_guide / site123456`（或 `webmaster_vlog`）登录营销平台，进入「媒体结算」只看本站曝光点击分成。
- 站点资源方：用 `ota_supplier / site123456` 登录 OTA，进入「分销计划」提交投放计划（素材 + 预算）。
（均为公开的课程演示账号，非真实凭证；统一账号详见 `README-AUTH.md`，三视角详见 `README-ROLES.md`。）

### 5. 演示数据规模（19 迁移后）

| 数据 | 数量 | 用途 |
|---|---|---|
| OTA 产品 / 订单 | 48 / 27 | 多城市检索、分页、库存售罄与下架态、取消/完成订单 |
| 其中 FLIGHT 机票 | 12（三亚 4） | “搜三亚机票 + 订三亚酒店”旗舰示例，含航班号与起降时间 |
| 攻略 / Vlog | 20 / 17 | 列表分页、目的地筛选、详情正文、B 站播放源复用已验证链接 |
| 游客 / 资源方账号 | 40 / 6 | 跨站登录、角色隔离、报表按资源方收缩 |
| 推荐素材 | 30 | 目的地命中优先 + 通用兜底，含 2 条航班素材 |
| 平台行为 / 画像 | 88 / 21 | OTA 搜索也上报；最近一次目的地写入画像并驱动跨站推荐 |
| 分销计划 / 投放活动 | 12 / 16 | 待审、通过、驳回三种状态，推广码归因 |
| 广告事件 / 佣金 | 49 / 23 | 曝光点击幂等计费、按天报表、佣金结算 |

Vlog 新增条目复用 04 脚本中已验证有效的 B 站 BV 号，避免无效播放链接；13 脚本生成的图片路径复用现有 12 张实拍图，加载失败时前端自动露出 emoji 兜底。

### 6. 媒体结算、计划预算与管理闭环（15~19 迁移）

- **媒体站长**：`webmaster_guide / webmaster_vlog / site123456` 登录营销平台进入 `media.html`，只看本站曝光点击与 70% 分成结算（`media_settlement` 逐笔可核对 `ad_event`）；营销方 `admin` 可看全站。
- **OTA 计划入口**：`ota_supplier / site123456` 登录 OTA 进入 `plans.html`，选真实素材（`material` 表）提交计划，资源方身份由登录账号推导、前端无法伪造 `supplierId`；预算数值化并有上限，计费到达上限自动停投。
- **会员与画像管理**：营销后台 `admin.html` 可新增/改名/停用会员（停用即清令牌强制下线），可维护画像 `top_destination/behavior_count` 并记录维护人。
- **产品维度报表**：`report.html` 新增「按产品/内容下钻」区块，展示点击、订单、广告收入与归因佣金。
- **上报可靠性**：下单后的跨站 BUY 上报先落 `ota_db.track_outbox` 再发送，失败留队列、下次请求顺带重试（最多 3 次），不阻塞下单主流程。
- 整改状态跟踪见 `output/旅客使用建议整改跟踪表.docx`（7 项遗漏 + 4 项不合理全部标注已解决）。

**首页与二级页**：三站首页首屏是「为你推荐」（其他网站的广告，平台下发 6 条），其下只展示 6 条本站精选；点击「查看全部」进入 `all.html` 查看全量内容并使用搜索/筛选/分页。本站精选按“最近关注目的地”优先排序：OTA 搜索时写入同源 `localStorage.travel_last_search_dest`，未命中时取平台推荐第一条目的地；用户显式选择排序时不干预。

**旗舰演示路径**：`tourist01/tourist123` 登录 → 进入 OTA「全部产品」页搜“三亚”并选“机票” → 选 HU7291 航班预订 → 再订“亚龙湾海景酒店3晚套餐” → 返回首页或打开攻略/Vlog，首页「精选」区优先展示三亚内容，「为你推荐」广告区前 5 条也是三亚。游客不登录时搜索不上报，推荐退化为公开热门素材。

## 编码方案（防中文乱码，四重保险）
1. 所有静态 HTML/JS/CSS 带 UTF-8 BOM
2. HTML 内 `<meta charset="UTF-8">`
3. EncodingFilter 只对 `/api/*` 声明响应编码；静态资源走字节流，避免二次编码
4. 所有响应加 `Cache-Control: no-store` 禁缓存

## 接口速览
- OTA: `GET /api/products?city=&type=`, `POST /api/book`, `GET /api/orders`, `GET /api/recommend`, `POST /api/track`, `POST /api/ad`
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
