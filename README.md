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
  - 商品分类、商品管理、SKU 多规格、导入模板、商品导入
  - 员工管理
  - 会员管理、会员充值
  - 订单高级查询、订单详情、订单导出、退款
  - 优惠券模板、发券、会员优惠券
  - 促销活动
  - 经营报表、日报表落库
  - 店铺设置
- POS 收银台
  - 收银登录
  - SKU 规格选择、订单预览与创建
  - 会员识别、优惠券识别
  - 交班结算

## 模块说明

- `cloudpos-common`：常量、统一返回、基础异常
- `cloudpos-framework`：认证授权、JWT、安全配置、租户上下文、公共控制器
- `cloudpos-platform`：平台端后端服务
- `cloudpos-merchant`：商户端与 POS 后端服务
- `cloudpos-web`：Vue 3 + Element Plus 前端控制台
- `sql`：初始化脚本、演示数据、基线副本

## 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Node.js 18+
- Windows PowerShell（当前仓库命令以 PowerShell 为例）

## 数据库初始化

1. 先确认 MySQL 服务已经启动，并且你能使用有建库权限的账号登录。
2. 按需修改后端数据库连接配置：
   [cloudpos-platform/src/main/resources/application.yml](/SaaS/cloudpos-platform/src/main/resources/application.yml)
   [cloudpos-merchant/src/main/resources/application.yml](/SaaS/cloudpos-merchant/src/main/resources/application.yml)

当前仓库默认连接的是：

```text
host=localhost
port=3306
database=cloudpos
username=root
```

3. 在项目根目录执行首次初始化(使用该语句需在mysql指令行，极其不方便，请使用下方powershell的mysql语句导入)：

```sql
source sql/init.sql;
source sql/data.sql;
```

如果你想严格按基线副本重建，也可以执行：

```sql
source sql/init.original.sql;
source sql/data.original.sql;
```

如果 PowerShell 导入 SQL 时出现中文乱码（SaaS文件前面要加上完整的父目录路径，下同），建议使用：

```powershell
mysql --default-character-set=utf8mb4 -u root -p cloudpos -e "source /SaaS/sql/data.sql"
```

更完整的一次性导入示例：

```powershell
mysql --default-character-set=utf8mb4 -u root -p -e "source SaaS/sql/init.sql; source /SaaS/sql/data.sql;"
```

如果你是在旧数据库上升级本次 SKU / 日报表功能，而不是重建数据库，请先备份数据库，再执行升级补丁：

```powershell
mysql --default-character-set=utf8mb4 -u root -p cloudpos -e "source /SaaS/sql/patch_sku_daily_report.sql"
```

说明：

- `t_product.stock` 当前作为 SKU 启用库存汇总缓存，真实扣减以 `t_product_sku.stock` 为准。
- 旧商品会自动补一条“默认规格”，旧订单明细会尽量回填默认 SKU 信息。
- 全新初始化无需额外执行补丁，`init.sql` 与 `data.sql` 已包含 SKU 和日报表结构。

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

## 完整启动教程

以下步骤默认都在项目根目录 `\SaaS` 执行。
如果在idea运行后端，忽略以下步骤
如果在idea运行后端，忽略以下步骤
如果在idea运行后端，忽略以下步骤
如果在idea运行后端，忽略以下步骤
如果在idea运行后端，忽略以下步骤

### 1. 安装后端依赖

第一次启动前，先把公共模块安装到本地 Maven 仓库：

```powershell
.\.tools\apache-maven-3.9.9\bin\mvn.cmd -DskipTests install
```

如果这里失败，优先检查：

- JDK 是否为 17 或更高版本，最好用17跑，版本过高会产生依赖报错
- Maven 是否使用仓库自带的 `.\.tools\apache-maven-3.9.9\bin\mvn.cmd`
- 网络代理是否已正确配置到 Maven

### 2. 启动平台端后端

方式一：直接执行 Maven 命令

```powershell
.\.tools\apache-maven-3.9.9\bin\mvn.cmd -f .\cloudpos-platform\pom.xml spring-boot:run
```

方式二：执行仓库脚本

```powershell
.\start-platform.ps1
```

启动成功后默认监听：

- `http://localhost:8080`

### 3. 启动商户端 / POS 后端

方式一：直接执行 Maven 命令

```powershell
.\.tools\apache-maven-3.9.9\bin\mvn.cmd -f .\cloudpos-merchant\pom.xml spring-boot:run
```

方式二：执行仓库脚本

```powershell
.\start-merchant.ps1
```

启动成功后默认监听：

- `http://localhost:8081`

### 4. 启动前端
如果在项目文件cloudpos-web中打开指令行且本机可用npm指令，运行命令行：
```powershell
npm install
npm run dev
```
如果在新的 PowerShell 窗口中执行（在SaaS根目录启动，除cd指令外，前方加上nodejs的详细父目录路径 ）：

```powershell
cd .\cloudpos-web
\nodejs\npm.cmd install
\nodejs\npm.cmd run dev
```

前端默认监听：

- 前端控制台：`http://localhost:5173`

前端默认会直连：

- 平台接口：`http://localhost:8080`
- 商户 / POS 接口：`http://localhost:8081`

如果你要改前端接口地址，可以通过 Vite 环境变量覆盖：

```text
VITE_PLATFORM_API_BASE_URL
VITE_MERCHANT_API_BASE_URL
```

### 5. 启动成功判定

你可以按下面标准快速确认是否全部启动成功：

- 平台后端窗口出现 `Started`，并且 `8080` 端口可访问
- 商户后端窗口出现 `Started`，并且 `8081` 端口可访问
- 前端窗口出现 `VITE ready`，并显示 `http://localhost:5173`

也可以在 PowerShell 里检查端口：

```powershell
Get-NetTCPConnection -LocalPort 5173,8080,8081 -State Listen
```

## 前端入口说明

`http://localhost:5173` 当前是统一登录入口，登录后会按角色跳转：

- `platform_admin` -> 平台端控制台
- `merchant_admin` -> 商户管理端
- `cashier_*` -> POS 收银台

首次登录时建议这样填写：

- 平台端
  - 入口：`平台端`
  - 用户名：`platform_admin`
  - 密码：`Admin@123456`
  - 不需要填写租户 ID
- 商户端
  - 入口：`商户端`
  - 用户名：`merchant_admin`
  - 密码：`Admin@123456`
  - 租户 ID：`1`、`2` 或 `3`
- POS 收银台
  - 入口：`收银台`
  - 用户名：`cashier_01` / `cashier_02` / `cashier_03`
  - 密码：`Admin@123456`
  - 租户 ID：分别对应 `1` / `2` / `3`

如果页面空白，优先处理：

1. `Ctrl + F5` 强制刷新
2. 清除浏览器 `Local Storage` 中的 `cloudpos-auth`
3. 使用无痕窗口重新打开

如果后端报依赖缺失，例如 `cloudpos-framework` 找不到，先回到项目根目录重新执行一次：

```powershell
.\.tools\apache-maven-3.9.9\bin\mvn.cmd -DskipTests install
```

如果后端启动报数据库连接失败，优先检查：

1. MySQL 服务是否已启动
2. `application.yml` 中的账号、密码、库名是否与你本机一致
3. `cloudpos` 库是否已经执行过 `sql/init.sql` 和 `sql/data.sql`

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

完整接口清单见 [API_LIST.md](/SaaS/API_LIST.md)。

## 目前已验证的关键链路

- 平台管理员登录成功
- 商户管理员登录成功
- 收银员登录成功
- 角色返回 `roleCode`
- 商户端与 POS 收银台按角色、权限和套餐功能分流
- 商品 SKU 新增、编辑、导入、POS 选择与下单库存扣减链路通过构建校验
- 订单高级查询、导出、退款和日报表刷新链路通过后端测试
- `401/403` 返回语义符合规范
- 前端 `npm run build` 通过
- 后端 `mvn test` 通过

## 当前已知剩余事项

- JavaDoc 和注释规范已补到新增模块、核心控制器和安全链路，但还没有做到全仓 100% 覆盖
- 后续如果继续新增接口或页面，需要同步维护 `API_LIST.md`、论文和演示稿
