# 四站升级与管理员权限说明（打磨版）

## 一、本轮升级内容

### 1. 管理员权限体系（后台数据隔离）
- `platform_db.account` 预置管理员账号 **admin / admin123**（带盐 SHA-256）
- 新增 `AdminGuard`，基于 session 中的 role=ADMIN 鉴权
- **后台 API（需管理员）**：看板统计 `GET /api/ad`、佣金列表 `GET /api/commission`、会员列表 `GET /api/auth?action=members`、审核列表 `GET /api/audit`、审核操作 `POST /api/audit?action=review`、画像查询 `GET /api/profile`
- **公开 API（无需登录）**：跨站推荐 `GET /api/profile?action=recommend`、行为上报 `POST /api/track`、广告计费 `POST /api/ad`、提交计划 `POST /api/audit?action=submit`
- `GET /api/auth?action=isAdmin` 返回当前是否管理员，前端据此显示后台入口
- 未授权访问后台 API 统一返回 `{"code":"FORBIDDEN","message":"需要管理员权限"}`

### 2. 多页面结构（不再单页）
| 站点 | 页面 |
|---|---|
| OTA | `index.html` 首页、`detail.html` 产品详情、`orders.html` 我的订单 |
| 营销平台 | `index.html` 前台门户、`admin.html` 独立管理后台（权限门禁） |
| 攻略网 | `index.html` 列表、`detail.html` 文章详情 |
| Vlog 网 | `index.html` 列表、`detail.html` 视频详情 |

### 3. 视觉美化
- 统一设计系统：CSS 变量 + 渐变头部 + 卡片阴影 + 悬停动效 + emoji 图标封面
- 四站主题色各异：OTA 蓝、平台绿、攻略靛蓝、Vlog 玫红
- 统一导航栏、页脚、Toast 提示、状态徽章（PENDING/APPROVED/REJECTED）

### 4. 响应式适配
- `@media(max-width:768px)`：导航换行、网格自适应、搜索框堆叠、详情区单列

### 5. 演示数据丰富
- OTA 产品 12 个（三亚/成都/丽江/大理，酒店/门票/接送机/美食/跟团）
- 攻略 8 篇、Vlog 7 条、推荐素材 14 条、分销会员 5 个

## 二、验证结果

- **权限**：未登录访问 6 个后台 API 全部 `FORBIDDEN`；`isAdmin=false`；登录 admin 后 `isAdmin=true` 且所有后台数据正常读取；公开推荐接口不受影响
- **页面**：四站首页 + 5 个子页面全部 HTTP 200
- **截图**（D:/shots/polish/）：四站首页、admin 锁定页、admin 登录后看板、攻略详情页、手机视口响应式——中文全部正常，视觉专业
- **后台看板实测**：行为 6 / 画像 3 / 已计费 2 / 广告收入 0.10 / 佣金 228.60 / 推荐 14

## 三、演示账号

- 管理员：`admin` / `admin123`（登录前台后顶部出现"管理后台"入口）
- 其他会员：`sanya_supplier`、`guide_webmaster` 等（app_secret 见服务端 `cross.properties`）

## 四、踩坑记录

1. 生成脚本里 CSS/JS 的 `{{ }}` 是为 Python format 准备的转义，必须还原成单花括号，否则 CSS 整段失效（guide/vlog 曾出现无样式页面，已修复）
2. 管理员密码是带盐 SHA-256（`platform_salt_2026`+明文），SQL 中预置哈希必须用 `sha256(salt+raw)`，不能用 MySQL `SHA2()` 裸哈希
