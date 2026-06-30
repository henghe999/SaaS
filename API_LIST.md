# CloudPOS API List

本文档同步当前仓库已经落地的主要接口，按服务域拆分。

## 统一说明

- 平台端服务基地址：`http://localhost:8080`
- 商户端 / POS 服务基地址：`http://localhost:8081`
- 平台管理员租户：`tenantId = 0`
- 商户管理员 / 收银员：请求时需带 `X-Tenant-Id`
- 返回体统一结构：

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

## 认证

- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `POST /api/auth/logout`
- `GET /api/auth/info`

说明：

- 登录响应和 `/api/auth/info` 会返回 `roleCode`、`featureCodes`、`authorities`，前端菜单同时按角色、套餐功能和接口权限过滤。

## 平台端

平台总览：

- `GET /api/platform/dashboard/overview`

租户管理：

- `POST /api/platform/tenant`
- `POST /api/platform/tenant/register`
- `PUT /api/platform/tenant/{id}`
- `DELETE /api/platform/tenant/{id}`
- `GET /api/platform/tenant/{id}`
- `GET /api/platform/tenant/list`
- `POST /api/platform/tenant/{id}/audit`

说明：

- `DELETE /api/platform/tenant/{id}` 仅允许删除状态为“冻结”的租户，并会物理清理该租户的账号、商品、会员、订单、营销、交班和报表等租户域数据。
- 为兼容旧库和旧登录态，平台管理员当前持有 `tenant:audit` 或 `tenant:delete` 任一权限即可调用删除接口；建议后续仍补齐 `tenant:delete` 权限数据。

租户订阅：

- `POST /api/platform/subscription`
- `PUT /api/platform/subscription/{id}`
- `GET /api/platform/subscription/{id}`
- `GET /api/platform/subscription/list`

说明：

- 平台端套餐页提供“订阅维护”入口，可选择已有租户、已有套餐、订阅状态和到期时间。
- 商户端当前可见菜单以最新有效订阅的 `featureCodes` 为准，修改订阅后建议重新登录商户端刷新前端权限状态。

套餐管理：

- `POST /api/platform/package`
- `PUT /api/platform/package/{id}`
- `GET /api/platform/package/{id}`
- `GET /api/platform/package/list`

系统配置：

- `POST /api/platform/config`
- `PUT /api/platform/config/{id}`
- `GET /api/platform/config/{id}`
- `GET /api/platform/config/list`

## 商户管理端

商品分类：

- `POST /api/category`
- `PUT /api/category/{id}`
- `DELETE /api/category/{id}`
- `GET /api/category/list`

商品管理：

- `POST /api/product`
- `PUT /api/product/{id}`
- `DELETE /api/product/{id}`
- `GET /api/product/{id}`
- `GET /api/product/list`
- `GET /api/product/import-template`
- `POST /api/product/import`

说明：

- `POST /api/product` 与 `PUT /api/product/{id}` 请求体支持 `skus` 数组。
- `skus[]` 字段包含 `skuCode`、`skuName`、`price`、`stock`、`status`。
- `GET /api/product/list` 返回商品基础信息、汇总库存和 SKU 列表。
- 商品导入模板采用 SKU 模式，一行代表一个商品规格，同一商品可用多行表达多个规格。
- `t_product.stock` 是启用 SKU 库存汇总缓存，POS 下单真实扣减 `t_product_sku.stock`。

员工管理：

- `POST /api/employee`
- `PUT /api/employee/{id}`
- `GET /api/employee/{id}`
- `GET /api/employee/list`

会员管理：

- `POST /api/member`
- `PUT /api/member/{id}`
- `GET /api/member/{id}`
- `GET /api/member/list`
- `POST /api/member/{id}/recharge`

说明：

- 会员删除采用业务停用语义：调用 `PUT /api/member/{id}` 将 `status` 改为 `0`，历史订单、余额和积分流水不做物理删除。

订单管理：

- `POST /api/order`
- `POST /api/order/preview`
- `GET /api/order/{id}`
- `GET /api/order/list`
- `GET /api/order/export`
- `POST /api/order/{id}/refund`

说明：

- `POST /api/order` 和 `POST /api/order/preview` 的 `items[]` 支持 `skuId`，新前端会传入 `productId + skuId`。
- 兼容旧调用：未传 `skuId` 时后端会自动使用该商品第一条启用 SKU；如果商品没有 SKU，会按商品基础信息生成“默认规格”。
- `GET /api/order/list` 与 `GET /api/order/export` 支持 `orderNo`、`status`、`payType`、`startDate`、`endDate`、`memberKeyword`、`cashierKeyword`。
- 导出结果包含会员信息、收银员登录账号、支付方式文本、订单状态文本和商品规格摘要。
- 退款仅用于已支付订单，退款金额不能大于实付金额，退款成功后回补 SKU 库存并刷新日报表。
- `POST /api/order` 成功后返回 `order`、`items` 和更新后的 `member`，POS 可用 `member.balance` / `member.points` 立即刷新会员展示。

营销管理：

- `POST /api/marketing/coupon-template`
- `PUT /api/marketing/coupon-template/{id}`
- `GET /api/marketing/coupon-template/list`
- `POST /api/marketing/coupon-template/{id}/issue`
- `GET /api/marketing/coupon-template/member/{memberId}/list`
- `POST /api/marketing/promotion`
- `PUT /api/marketing/promotion/{id}`
- `GET /api/marketing/promotion/list`

说明：

- 促销保存请求支持 `memberOnly`：`0` 表示全部顾客可用，`1` 表示仅识别会员后可用；后端订单预览和下单都会跳过未识别会员的会员专享促销。

经营报表：

- `GET /api/report/overview`
- `GET /api/report/product-ranking`
- `GET /api/report/daily-trend`
- `GET /api/report/member-analysis`

说明：

- `GET /api/report/daily-trend` 优先读取 `t_daily_report`，查询范围内会按日期刷新缺失或变动的日报表数据。
- 订单创建和退款成功后会按订单日期刷新 `t_daily_report`，用于支撑趋势图和论文中的日报表落库说明。

店铺设置：

- `GET /api/store/setting`
- `PUT /api/store/setting`

## POS 收银台

POS 交班：

- `GET /api/pos/shift/current`
- `POST /api/pos/shift/open`
- `POST /api/pos/shift/close`

POS 依赖的通用业务接口：

- `POST /api/order`
- `POST /api/order/preview`
- `GET /api/member/{id}`
- `GET /api/member/list`
- `GET /api/marketing/coupon-template/member/{memberId}/list`

## 权限语义

- 未登录：HTTP `401`，`code = 401`
- Token 无效或过期：HTTP `401`，`code = 401`
- 已登录但无权限：HTTP `403`，`code = 403`
- 参数错误：HTTP `400`，`code = 400`
- 服务端异常：HTTP `500`，`code = 500`
