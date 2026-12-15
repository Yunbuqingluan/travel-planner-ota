# 游客体验改进（四批完整落地）

依据《旅客使用建议.docx》提出的四批改进方案，于 2026-12-15 全部实施并验证。核心目标：让游客看到的是旅程信息，而不是系统内部机制；让运营配置不再写死；让内容有真实的字段支撑；让下单成为完整闭环。

## 第 1 批 · 去掉开发者视角外露

| 位置 | 改动前 | 改动后 |
|---|---|---|
| OTA/攻略/Vlog 推荐卡片按钮 | 查看并计费 | 查看详情 |
| OTA 详情页 feature | 下单后自动结算分销佣金（演示） | 出发日期 / 费用包含 / 退改规则 |
| 推广落地页卡片 | 推广码会自动参与佣金归因 | 查看行程详情与真实评价 |
| 平台游客卡片 | 下单后可查看归因订单 | 订单可在「我的订单」随时查看 |
| OTA 页脚 | 前后端分离分层架构 | 已移除 |

资源方、营销方后台的"推广码/佣金/归因"字样保留——那些是他们的业务内容，不是游客视角。

## 第 2 批 · 跨站地址配置化与移动端修复

- 四站新增 `js/config.js`：定义 `window.SITE_BASE` 与 `siteUrl(path)`，默认取当前页面 origin。注意：统一登录要求四站同源部署；若改为独立域名，需另行实现 SSO，不能只靠 `TRAVEL_SITE_BASE`。
- 13 个页面注入 config.js；前端所有 `http://localhost:8080/...` 硬编码清零：平台首页/落地页的卡片链接改为根相对路径，三站推荐跳转改走 `siteUrl()`，平台 JS 的两个 URL 拼接也改为 `siteUrl()`。
- 四个后端 `HttpApiClient` 支持环境变量 `TRAVEL_PLATFORM_BASE` 覆盖 `cross.properties`，无需改代码即可换部署地址。
- OTA 移动端修复：卡片/网格 `min-width:0`、标题 `overflow-wrap:anywhere`、窄屏网格改为 `repeat(2,minmax(0,1fr))`，消除横向截断。

## 第 3 批 · 补数据字段与内容展示

- `product` 表新增 `cover_url / depart_date / specs / refund_rule / include_desc`，12 条产品全部补齐真实套餐信息（规格、出发时间、退改、包含项）；`cover_url` 后续已由 emoji 换成实拍图片路径。
- OTA 首页卡片展示出发时间；详情页展示规格、费用包含、退改规则。
- 攻略/Vlog `content` 表新增 `author_name / duration / view_count`，8 篇攻略 + 7 条 Vlog 全部补齐作者、封面图标、时长、阅读/播放量；详情页新增 `.detail-meta` 行展示。
- 攻略/Vlog 首页把"为你推荐"从首屏下沉到内容列表之后；OTA 推荐区本就在产品之后，保持不变。

## 第 4 批 · 身份与下单闭环

- 详情页"立即预订"改为跳转 `checkout.html` 确认页：展示产品规格、费用包含、退改规则、价格明细，并提供未来 7 天的出发日期与规格下拉。
- `orders` 表新增 `qty / depart_date / specs`；预订接口接收并落库，库存仍是条件原子扣减 `UPDATE ... WHERE stock>=?`。
- 订单页新增取消按钮：事务内回滚库存、状态改 `CANCELLED`；后续迁移 09 改为生成列唯一约束，不再改写 openid，取消记录仍可见。
- OTA 首页搜索栏新增类型、最低价、最高价、排序、分页；后端 `ProductDao.search()` 支持多条件 + 排序 + `LIMIT/OFFSET`。

## 验证记录

- SQL 重导后：12 产品 / 8 攻略 / 7 Vlog / 订单表 10 列。
- API 实测：类型筛选得到 5 条门票；价格 200-600 升序返回 228/288/328；详情新字段正确；攻略与 Vlog meta 正确。
- 下单闭环：库存 20 → 下单 2 份 → 18 → 取消 → 20；订单状态 `CANCELLED`，重复预订成功。旧版曾改写 openid，本轮已由迁移 09 修复。
- 角色隔离无回归：游客访问审核接口 `FORBIDDEN`；注册 ADMIN 被拒；supplier1 只见 1 条计划，admin 见 3 条。
- 浏览器截图六张位于 `D:/shots/ux/`，中文与布局正常；确认页日期 bug（`getDate` 漏括号）已修复并重截。
- 四站均已重新构建 WAR 并部署，服务端口：Tomcat 8080、MySQL 3306。

## 复查整改（本轮）

- **P0 身份**：四站新增 `IdentityGuard`，业务请求携带 `Authorization: Bearer <token>`；后端向平台 `POST /api/auth?action=verify` 核验后才取 openid。下单、订单、推荐、行为上报、曝光计费均不再信任请求里的 openid；平台 `/api/ad` 只接受服务端 appId/appSecret 调用。
- **P0 订单**：迁移 09 删除旧唯一索引，改用生成列 `active_key`（仅 SUCCESS 参与唯一）；取消订单只改状态，openid 保持不变，「已取消」记录可见且可重新预订。
- **P1 实拍图**：12 产品 + 8 攻略 + 7 Vlog 封面全部换成真实图片路径，图片资源落在各站 `images/`；卡片与详情用 `coverHtml()` 渲染 `<img>`，加载失败回退 emoji。
- **P1 配置口径**：`auth.js` 以 `TRAVEL_PLATFORM_BASE || SITE_BASE` 为平台地址；文档明确统一登录要求同源部署，独立域名需另做 SSO。
- **P1 下单**：详情页可选数量，确认页可改数量并实时算价；出发日期改 `YYYY-MM-DD`；文案改「预订确认 / 预计费用」并注明演示不含在线支付；后端校验数量 1-20 与日期格式。
- **P2**：迁移 10 新增三站收藏/足迹表与 `/api/engagement`；三站增加收藏按钮、收藏/足迹页面；四站补齐客服与政策静态页；迁移 11 扩写攻略与 Vlog 正文。
