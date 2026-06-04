# CloudPOS
（开发版本请勿下载）
CloudPOS 是基于 Spring Boot + MyBatis-Plus + Spring Security + JWT + Vue 3 的多租户 SaaS 收银系统。当前仓库已经落地平台端、商户管理端、POS 收银台三条业务线，并完成了基础账号、权限、租户隔离、真实后端联调和前端控制台拆分。

## 当前能力

- 平台端
  - 平台总览
  - 租户管理与审核
  - 套餐管理
  - 系统配置
  - 租户订阅
- 商户管理端
  - 商户总览
  - 商品分类、商品管理、导入模板、商品导入
  - 员工管理
  - 会员管理、会员充值
  - 订单查询、订单导出、退款
  - 优惠券模板、发券、会员优惠券
  - 促销活动
  - 经营报表
  - 店铺设置
- POS 收银台
  - 收银登录
  - 订单预览与创建
  - 会员识别、优惠券识别
  - 交班结算

## 模块说明

- `cloudpos-common`：常量、统一返回、基础异常
- `cloudpos-framework`：认证授权、JWT、安全配置、租户上下文、公共控制器
- `cloudpos-platform`：平台端后端服务
- `cloudpos-merchant`：商户端与 POS 后端服务
- `cloudpos-web`：Vue 3 + Element Plus 前端控制台
- `sql`：初始化脚本、演示数据、升级脚本

## 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 6.0+
- Node.js 18+

## 数据库初始化

首次初始化：

```sql
source sql/init.sql;
source sql/data.sql;
```

增量升级：

```sql
source sql/upgrade_v2.sql;
```

如果 PowerShell 导入 SQL 时出现中文乱码，建议使用：

```powershell
mysql --default-character-set=utf8mb4 -u root -p cloudpos -e "source D:/app/aicode/project/SaaS/sql/data.sql"
```

## 默认账号

平台端：

- `platform_admin / Admin@123456`

商户端：

- 租户 `1`：`merchant_admin / Admin@123456`
- 租户 `2`：`merchant_admin / Admin@123456`
- 租户 `3`：`merchant_admin / Admin@123456`

POS 收银台：

- 租户 `1`：`cashier_01 / Admin@123456`
- 租户 `2`：`cashier_02 / Admin@123456`
- 租户 `3`：`cashier_03 / Admin@123456`

说明：

- 平台管理员使用 `tenantId = 0`
- 商户管理员和收银员登录时需要带租户 ID
- 当前商户员工账号就是收银员账号模型

## 启动方式

先安装所有后端模块：

```powershell
.\.tools\apache-maven-3.9.9\bin\mvn.cmd -DskipTests install
```

启动平台端：

```powershell
.\.tools\apache-maven-3.9.9\bin\mvn.cmd -f .\cloudpos-platform\pom.xml spring-boot:run
```

启动商户端与 POS 后端：

```powershell
.\.tools\apache-maven-3.9.9\bin\mvn.cmd -f .\cloudpos-merchant\pom.xml spring-boot:run
```

启动前端：

```powershell
cd .\cloudpos-web
D:\app\aicode\nodejs\npm.cmd install
D:\app\aicode\nodejs\npm.cmd run dev
```

默认端口：

- 平台端后端：`http://localhost:8080`
- 商户端 / POS 后端：`http://localhost:8081`
- 前端控制台：`http://localhost:5173`

## 前端入口说明

`http://localhost:5173` 当前是统一登录入口，登录后会按角色跳转：

- `platform_admin` -> 平台端控制台
- `merchant_admin` -> 商户管理端
- `cashier_*` -> POS 收银台

如果页面空白，优先处理：

1. `Ctrl + F5` 强制刷新
2. 清除浏览器 `Local Storage` 中的 `cloudpos-auth`
3. 使用无痕窗口重新打开

## 权限与返回语义

当前后端已经统一以下返回规范：

- 未登录访问：HTTP `401`，返回体 `code = 401`
- Token 无效或过期：HTTP `401`，返回体 `code = 401`
- 已登录但无权限：HTTP `403`，返回体 `code = 403`
- 参数校验或请求体格式错误：HTTP `400`，返回体 `code = 400`
- 服务端未处理异常：HTTP `500`，返回体 `code = 500`

认证失败样例：

```json
{
  "code": 401,
  "message": "invalid username or password",
  "data": null
}
```

无权限样例：

```json
{
  "code": 403,
  "message": "forbidden",
  "data": null
}
```

所有请求都会尽量带 `X-Request-Id`，便于前后端联调和日志追踪。

## 接口清单

完整接口清单见 [API_LIST.md](D:/app/aicode/project/SaaS/API_LIST.md)。

## 目前已验证的关键链路

- 平台管理员登录成功
- 商户管理员登录成功
- 收银员登录成功
- 角色返回 `roleCode`
- 商户端与 POS 收银台按角色分流
- `401/403` 返回语义符合规范
- 前端 `npm run build` 通过
- 后端多模块 Maven 构建通过

## 当前已知剩余事项

- JavaDoc 和注释规范已补到新增模块、核心控制器和安全链路，但还没有做到全仓 100% 覆盖
- README 与接口清单已同步到当前主要模块，后续新增接口仍需持续维护
- 如果需要严格按规划文档补齐所有测试用例、接口说明页和全仓注释覆盖，还需要继续做专项收尾
