# M3 跨站主链路说明

## 一、总体架构

营销平台（platform）作为**数据中台**，四个站点通过**零依赖 HTTP 客户端 + appSecret 令牌**串联成一条完整链路：

```
   OTA订票网        旅游攻略网        旅游Vlog网
      |                 |                |
      | SEARCH/BUY      | VIEW/阅读       | VIEW/观看
      | 佣金结算        | 曝光点击        | 曝光点击
      +--------> 营销平台数据中台 <------+
                      |
       行为上报 -> 用户画像 -> 智能推荐 -> 幂等计费 -> 佣金结算
```

四站仍是**独立工程、独立数据库**，跨站只通过 HTTP API 交互，符合前后端分离与分层架构。

## 二、主链路五步

| 步骤 | 说明 | 接口 |
|---|---|---|
| 1. 行为上报 | 各站服务端携带 appId/appSecret 上报 SEARCH/VIEW/BUY 事件；OTA 搜索经本站 `/api/track` 网关转发，游客跳过 | `POST /platform/api/track` |
| 2. 用户画像 | 按 openid 记录行为数，最近一次带目的地的行为写入 `top_destination`（当前关注目的地） | `GET /platform/api/profile?openid=` |
| 3. 智能推荐 | 命中画像目的地的素材硬优先（最多 5 条），不足时用通用素材兜底，四站结果一致 | `GET /platform/api/profile?action=recommend&openid=` |
| 4. 曝光点击幂等计费 | `uk_imp(openid,content_id,event_type)` 唯一索引保证同一事件只计费一次 | `POST /platform/api/ad` |
| 5. 佣金结算 | OTA 预订成功后按订单金额 ×10% 结算，`uk_order_no` 防重复结算 | `POST /platform/api/commission` |

## 三、技术难点与实现

1. **跨站鉴权**：`SignUtil.check()` 查 member 表校验 appId/appSecret 且 status=ACTIVE；令牌只存服务端 `cross.properties`，不暴露给前端。
2. **并发幂等**：广告计费用 `INSERT IGNORE` + 唯一索引，佣金用 `uk_order_no`，重复请求返回 `billed=false`/`settled=false`。
3. **事务一致性**：行为上报写明细 + 更新画像在同一事务；OTA 预订先本地事务提交，跨站协同失败不影响主流程。
4. **画像聚合**：`behavior_log` 明细表 + `user_profile` 汇总表，`top_destination` 取最近一次带目的地行为（`ORDER BY id DESC LIMIT 1`），便于“搜什么就推什么”的旗舰演示。`behavior_count` 仍累计全部行为数。
5. **零依赖 HTTP**：`HttpApiClient` 使用 JDK `HttpURLConnection`，含 3s 超时与失败降级，四站各一份（按包名）。

## 四、验证结果（浏览器截图 + API 联调）

- 未鉴权上报 → `UNAUTHORIZED`；鉴权后上报成功
- guide/vlog 上报"成都"×2 → 画像 `topDestination=成都, behaviorCount=2`，推荐把"成都美食地图精选"排第一
- 曝光点击连续两次 → 第一次 `billed=true`，第二次 `billed=false`（幂等生效）
- 佣金连续结算两次 → 第一次 `settled=true`，第二次 `settled=false`（幂等生效）
- OTA 预订"三亚潜水体验单人票"398 元 → 自动形成 buyer1 的"三亚"画像，并自动结算佣金 39.80 元
- 看板汇总：行为 3 / 画像 2 / 已计费 1 / 广告收入 0.05 / 佣金 79.6 / 推荐素材 7
- 四站截图：中文全部正常，推荐卡片在 OTA/guide/vlog 均正常渲染（6 张，含来源站标签）
- OTA 搜索上报：`tourist02` 原本画像=成都 → 搜“三亚”后 `top_destination=三亚` → 三站推荐前 5 条全为三亚；再搜“成都”后画像与推荐同步切回成都
- 机票旗舰链路：搜“三亚”+类型“机票”返回 4 个航班；`tourist21` 连续预订 HU7291 航班与亚龙湾酒店，订单 2 条、库存分别 32→31 / 5→4

## 五、前端可见效果

- **营销平台**：实时数据看板（6 指标）、用户画像与跨站推荐查询、佣金结算记录、会员与审核（沿用 M2）
- **OTA/攻略/Vlog**：页面顶部新增"为你推荐 / 跨站推荐"区，展示平台下发的 6 条推荐，点"查看并计费"触发幂等计费并跳转对应站点

## 六、数据库变更

`sql/05_m3_extend.sql`：
- `behavior_log` 行为明细表
- `commission` 加 `order_no/openid/base_amount/rate` 与唯一键 `uk_order_no`
- `ad_event` 加 `unit_price`
- 补充 4 条跨目的地推荐素材（共 7 条）

后续 `sql/13_rich_test_data.sql` 扩到 28 条素材，`sql/14_flight_extend.sql` 再加 2 条航班素材（共 30 条），并给 `ota_db.product` 增加 `departure_city/arrival_city/flight_no/depart_time/arrive_time` 五个航班字段。
