import { createRouter, createWebHistory, RouteRecordRaw } from "vue-router";
import { useAuthStore } from "../stores/auth";

declare module "vue-router" {
  interface RouteMeta {
    title?: string;
    caption?: string;
    role?: "merchant" | "platform";
    columns?: Array<{ prop: string; label: string }>;
    rows?: Array<Record<string, string | number>>;
    endpoint?: string;
  }
}

const routes: RouteRecordRaw[] = [
  { path: "/login", name: "login", component: () => import("../views/LoginView.vue"), meta: { title: "登录" } },
  {
    path: "/",
    component: () => import("../layouts/AppLayout.vue"),
    redirect: "/merchant/dashboard",
    children: [
      { path: "merchant/dashboard", name: "merchant-dashboard", component: () => import("../views/MerchantDashboardView.vue"), meta: { title: "商户总览", role: "merchant" } },
      { path: "merchant/pos", name: "merchant-pos", component: () => import("../views/PosConsoleView.vue"), meta: { title: "POS 收银台", role: "merchant", caption: "用于扫码录入、购物车结算、会员识别和订单下发。" } },
      { path: "merchant/reports", name: "merchant-reports", component: () => import("../views/MerchantReportsView.vue"), meta: { title: "经营报表", role: "merchant" } },
      {
        path: "merchant/products",
        name: "merchant-products",
        component: () => import("../views/GenericModuleView.vue"),
        meta: {
          title: "商品中心",
          role: "merchant",
          endpoint: "/api/product/list",
          caption: "覆盖商品、分类、库存的基础运营入口。",
          columns: [
            { prop: "name", label: "商品名" },
            { prop: "barcode", label: "条码" },
            { prop: "price", label: "售价" },
            { prop: "stock", label: "库存" }
          ],
          rows: [
            { name: "美式咖啡", barcode: "690100000001", price: "18.00", stock: 100 },
            { name: "海盐薯片", barcode: "690100000002", price: "12.00", stock: 200 }
          ]
        }
      },
      {
        path: "merchant/members",
        name: "merchant-members",
        component: () => import("../views/GenericModuleView.vue"),
        meta: {
          title: "会员中心",
          role: "merchant",
          endpoint: "/api/member/list",
          caption: "支持会员档案、等级、充值与积分跟踪。",
          columns: [
            { prop: "name", label: "会员名" },
            { prop: "phone", label: "手机号" },
            { prop: "level", label: "等级" },
            { prop: "balance", label: "余额" }
          ],
          rows: [
            { name: "李会员", phone: "13700000001", level: "普通会员", balance: "100.00" }
          ]
        }
      },
      {
        path: "merchant/employees",
        name: "merchant-employees",
        component: () => import("../views/GenericModuleView.vue"),
        meta: {
          title: "员工管理",
          role: "merchant",
          endpoint: "/api/employee/list",
          caption: "门店账号、状态和基础信息维护入口。",
          columns: [
            { prop: "username", label: "账号" },
            { prop: "nickname", label: "昵称" },
            { prop: "phone", label: "手机号" },
            { prop: "status", label: "状态" }
          ],
          rows: [
            { username: "merchant_admin", nickname: "商户管理员", phone: "13900000002", status: "启用" }
          ]
        }
      },
      {
        path: "merchant/orders",
        name: "merchant-orders",
        component: () => import("../views/GenericModuleView.vue"),
        meta: {
          title: "订单中心",
          role: "merchant",
          endpoint: "/api/order/list",
          caption: "用于收银订单查询、退款与订单稽核。",
          columns: [
            { prop: "orderNo", label: "订单号" },
            { prop: "payAmount", label: "实付" },
            { prop: "payType", label: "支付方式" },
            { prop: "status", label: "状态" }
          ],
          rows: [
            { orderNo: "202606031700001234", payAmount: "30.00", payType: "微信", status: "已支付" }
          ]
        }
      },
      {
        path: "merchant/marketing",
        name: "merchant-marketing",
        component: () => import("../views/GenericModuleView.vue"),
        meta: {
          title: "营销中心",
          role: "merchant",
          endpoint: "/api/marketing/coupon-template/list",
          caption: "已接入优惠券模板、发券和促销活动配置。",
          columns: [
            { prop: "campaign", label: "活动" },
            { prop: "type", label: "类型" },
            { prop: "value", label: "优惠值" },
            { prop: "status", label: "状态" }
          ],
          rows: [
            { campaign: "满 50 减 10", type: "优惠券", value: "10.00", status: "进行中" },
            { campaign: "会员日 9 折", type: "促销活动", value: "0.90", status: "进行中" }
          ]
        }
      },
      { path: "platform/dashboard", name: "platform-dashboard", component: () => import("../views/PlatformDashboardView.vue"), meta: { title: "平台总览", role: "platform" } },
      {
        path: "platform/tenants",
        name: "platform-tenants",
        component: () => import("../views/GenericModuleView.vue"),
        meta: {
          title: "租户管理",
          role: "platform",
          endpoint: "/api/platform/tenant/list",
          caption: "平台管理员查看商户生命周期、状态与到期信息。",
          columns: [
            { prop: "tenantName", label: "租户" },
            { prop: "contact", label: "联系人" },
            { prop: "status", label: "状态" },
            { prop: "expireTime", label: "到期时间" }
          ],
          rows: [
            { tenantName: "演示商户", contact: "张店长", status: "正常", expireTime: "2027-12-31" }
          ]
        }
      },
      {
        path: "platform/subscriptions",
        name: "platform-subscriptions",
        component: () => import("../views/GenericModuleView.vue"),
        meta: {
          title: "套餐管理",
          role: "platform",
          endpoint: "/api/platform/subscription/list",
          caption: "平台套餐、订阅状态和续费到期视图。",
          columns: [
            { prop: "packageName", label: "套餐" },
            { prop: "packageCode", label: "编码" },
            { prop: "status", label: "状态" },
            { prop: "expireTime", label: "到期时间" }
          ],
          rows: [
            { packageName: "专业版", packageCode: "pro", status: "有效", expireTime: "2027-12-31" }
          ]
        }
      }
    ]
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

router.beforeEach((to) => {
  const auth = useAuthStore();
  if (to.path !== "/login" && !auth.isLoggedIn) {
    return "/login";
  }
  if (to.meta.role && to.meta.role !== auth.role && to.path !== "/login") {
    return auth.role === "platform" ? "/platform/dashboard" : "/merchant/dashboard";
  }
  return true;
});

export default router;
