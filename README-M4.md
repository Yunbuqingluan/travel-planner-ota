# M4 分销与投放说明

> 在 M3「行为上报 → 画像 → 推荐 → 幂等计费 → 佣金结算」之上，补齐 **分销计划 → 审核 → 投放 → 归因 → 报表** 的闭环。

## 一、业务闭环

```
资源方提交分销计划 (PENDING)
        ↓ 管理员审核
   APPROVED → 自动生成推广码 + 投放活动（交易站 + 内容站）
        ↓ 投放中的素材在推荐中优先展示
各站推荐点击携带 promoCode → 平台幂等计费并写入计划归因
        ↓ OTA 预订携带同一 promoCode
佣金结算自动归属该分销计划
        ↓
按计划 / 站点 / 日期查看曝光、点击、收入、订单与归因佣金
```

## 二、新增文件与改动

### 数据库 `sql/06_m4_extend.sql`
- `plan_audit` 补全 `supplier_id`（修复原提交必失败的问题）、`site`、`destination`、`budget`、`content_id`、`promo_code`、`start_at`、`end_at`
- 新表 `ad_campaign`：投放活动，推广码唯一，支持 `ON/OFF` 启停
- `ad_event` 增加 `plan_id / promo_code / campaign_id / site` 归因字段与索引
- `commission` 增加 `plan_id / promo_code`
- 演示数据：3 条已审核计划 + 4 条投放活动（推广码如 `PROMO-SANYA-DIVE`）

> 关键口径：**`plan_id` 一律使用 `plan_audit.id`（主键）**，业务编号仍是 `plan_audit.plan_id`。演示活动用子查询取主键，避免报表 JOIN 错位。

### 平台后端（分层不变）
| 层 | 新增 / 改动 |
|---|---|
| model | `Campaign`；`RecommendContent` 加 `promoCode`；`Commission` 加归因字段 |
| dao | `CampaignDao`（活动、推广码反查、启停、归因）、`ReportDao`（三维聚合）；`PlanAuditDao` 补全提交字段；`DataDao` 推荐带 promo、计费/佣金带归因 |
| service | `CampaignService` / `ReportService` + Impl；审核通过触发 `activateForPlan()` 幂等生成活动 |
| controller | `CampaignServlet`（`/api/campaign`）、`ReportServlet`（`/api/report`）；`AdServlet` / `CommissionServlet` 接收并解析推广码 |

### 四站前端
- 平台新增独立页面：`partner.html`（资源方提交与推广码查询）、`campaigns.html`（投放活动启停）、`report.html`（多维报表）、`landing.html`（推广落地页）
- `admin.html` / `index.html` 增加分销计划、投放活动与报表入口；看板增加归因指标
- OTA / 攻略 / Vlog 推荐卡片携带 `promoCode` 计费并写入本地；OTA 下单读取推广码上报平台做佣金归因
- 所有 HTML/JS 仍带 UTF-8 BOM，中文正常

## 三、接口

| 接口 | 权限 | 说明 |
|---|---|---|
| `GET /api/campaign?action=public&promo=` | 公开 | 按推广码查询落地页活动 |
| `GET /api/campaign` | 管理员 | 投放活动列表 |
| `POST /api/campaign` | 管理员 | `{id}` 启停切换 |
| `GET /api/report?group=summary\|plan\|site\|day` | 管理员 | 投放报表（不带 group 返回全部） |
| `POST /api/audit?action=submit` | 公开 | 增加 `site/destination/budget/contentId/planId` |
| `POST /api/audit?action=review` | 管理员 | 审核通过后自动生成投放活动 |
| `POST /api/ad` / `/api/commission` | 公开/签名 | 增加 `promoCode`，服务端反查计划归因 |

## 四、验证结果

- 未登录访问 `/api/report`、`/api/campaign`、`/api/audit` → `FORBIDDEN`；登录 admin 后全部可读
- 推荐接口返回 6 条，投放中素材排前三且带 `promoCode`
- 同一推广码连续点击：第一次 `billed=true`，第二次 `billed=false`（幂等保持）
- 新提交计划 `planId=999` → `PENDING` → 审核通过 → 自动生成 2 条投放活动与推广码
- OTA 预订 1888 元产品并携带 `PROMO-SANYA-DIVE` → 佣金 188.80 元，自动归属计划 1
- 报表按计划聚合：三亚计划 `events=1, clicks=1, revenue=0.05, orders=1, commission=188.80`
- 浏览器截图：平台首页、资源方中心、推广落地页、登录锁定页、后台看板、报表页、投放活动页，中文全部正常（`D:/shots/m4/`）

## 五、踩坑记录

1. 原 `plan_audit` 表没有 `supplier_id` 列，但 DAO 一直 INSERT 该列——M4 脚本补列后才真正可用。
2. MySQL 客户端导入 UTF-8 SQL 必须加 `--default-character-set=utf8mb4`，否则中文报 `Incorrect string value`。
3. `ad_campaign.plan_id` 曾用业务编号 301，而审核生成用主键，导致报表按计划 JOIN 全部为 0；统一为主键后修复。
4. 本机沙箱阻止读取原 MySQL 数据目录的 `auto.cnf`；验证时改用 `D:/wb_m4_data` 独立实例并重新导入四库脚本。
