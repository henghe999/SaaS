# CloudPOS
（开发版本请勿下载）
CloudPOS 是基于 Spring Boot + MyBatis-Plus + Spring Security + JWT 的多租户 SaaS 收银系统基础工程。

当前已完成的首批内容：

- 多模块 Maven 工程
- 通用响应与全局异常处理
- 基于 `X-Tenant-Id` 的租户上下文与 MyBatis-Plus 租户拦截
- 支持前端联调的跨域配置
- 认证接口：登录、刷新 Token、退出、当前用户信息
- 平台端租户管理基础接口
- 商户端商品分类与商品管理基础接口
- MySQL 初始化脚本与演示数据
- Knife4j 接口文档配置

## 模块说明

- `cloudpos-common`: 常量、异常、统一返回
- `cloudpos-framework`: 安全认证、多租户、公共配置、认证接口
- `cloudpos-platform`: 平台管理端启动模块与租户管理
- `cloudpos-merchant`: 商户管理端启动模块与商品中心
- `cloudpos-web`: Vue3 + Element Plus 控制台前端
- `sql`: 建表脚本与初始化数据

## 环境要求

按规划文档建议：

- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 6.0+

## 初始化数据库

依次执行：

```sql
source sql/init.sql;
source sql/data.sql;
```

## 默认账号

- 平台管理员：`platform_admin / Admin@123456`
- 商户管理员：`merchant_admin / Admin@123456`

商户管理员登录时建议同时传入租户信息：

- Header: `X-Tenant-Id: 1`
or
- Request Body: `tenantId: 1`

## 启动方式

平台端：

```bash
mvn -DskipTests install
mvn -f cloudpos-platform/pom.xml spring-boot:run
```

商户端：

```bash
mvn -DskipTests install
mvn -f cloudpos-merchant/pom.xml spring-boot:run
```

PowerShell 一键启动脚本：

```powershell
.\start-merchant.ps1
.\start-platform.ps1
```

## 当前接口

认证：

- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `POST /api/auth/logout`
- `GET /api/auth/info`

平台端：

- `POST /api/platform/tenant`
- `PUT /api/platform/tenant/{id}`
- `GET /api/platform/tenant/{id}`
- `GET /api/platform/tenant/list`
- `POST /api/platform/subscription`
- `PUT /api/platform/subscription/{id}`
- `GET /api/platform/subscription/{id}`
- `GET /api/platform/subscription/list`
- `GET /api/platform/dashboard/overview`

商户端：

- `POST /api/category`
- `PUT /api/category/{id}`
- `DELETE /api/category/{id}`
- `GET /api/category/list`
- `POST /api/product`
- `PUT /api/product/{id}`
- `DELETE /api/product/{id}`
- `GET /api/product/{id}`
- `GET /api/product/list`
- `POST /api/order`
- `GET /api/order/{id}`
- `GET /api/order/list`
- `POST /api/order/{id}/refund`
- `POST /api/member`
- `PUT /api/member/{id}`
- `GET /api/member/{id}`
- `GET /api/member/list`
- `POST /api/member/{id}/recharge`
- `POST /api/employee`
- `PUT /api/employee/{id}`
- `GET /api/employee/{id}`
- `GET /api/employee/list`
- `POST /api/marketing/coupon-template`
- `PUT /api/marketing/coupon-template/{id}`
- `GET /api/marketing/coupon-template/list`
- `POST /api/marketing/coupon-template/{id}/issue`
- `POST /api/marketing/promotion`
- `PUT /api/marketing/promotion/{id}`
- `GET /api/marketing/promotion/list`
- `GET /api/report/overview`
- `GET /api/report/product-ranking`
- `GET /api/report/daily-trend`
- `GET /api/report/member-analysis`

前端：

- `cd cloudpos-web && npm install`
- `npm run dev`
- `npm run build`

## 后续顺序

后续将按规划文档的功能顺序继续推进：

1. 测试完善与接口联调
2. POS 收银细节增强
3. 更完整的页面与角色能力
