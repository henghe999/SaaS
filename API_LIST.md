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

## 平台端

平台总览：

- `GET /api/platform/dashboard/overview`

租户管理：

- `POST /api/platform/tenant`
- `PUT /api/platform/tenant/{id}`
- `GET /api/platform/tenant/{id}`
- `GET /api/platform/tenant/list`
- `POST /api/platform/tenant/{id}/audit`

租户订阅：

- `POST /api/platform/subscription`
- `PUT /api/platform/subscription/{id}`
- `GET /api/platform/subscription/{id}`
- `GET /api/platform/subscription/list`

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
