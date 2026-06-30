import { createRouter, createWebHistory, RouteRecordRaw } from "vue-router";
import { fetchCurrentUser } from "../api/cloudpos";
import { PACKAGE_FEATURES } from "../constants/packageFeatures";
import { resolveHomePath, useAuthStore, type AppRoleCode } from "../stores/auth";

declare module "vue-router" {
  interface RouteMeta {
    title?: string;
    caption?: string;
    scope?: "merchant" | "platform" | "pos";
    allowedRoleCodes?: AppRoleCode[];
    requiredAnyAuthorities?: string[];
    requiredAllAuthorities?: string[];
    requiredAnyPackageFeatures?: string[];
    requiredAllPackageFeatures?: string[];
    columns?: Array<{ prop: string; label: string }>;
    endpoint?: string;
    importTemplateEndpoint?: string;
    importEndpoint?: string;
    exportEndpoint?: string;
  }
}

const routes: RouteRecordRaw[] = [
  { path: "/login", name: "login", component: () => import("../views/LoginView.vue"), meta: { title: "登录" } },
  { path: "/", redirect: "/login" },
  {
    path: "/",
    component: () => import("../layouts/AppLayout.vue"),
    children: [
      {
        path: "merchant/dashboard",
        name: "merchant-dashboard",
        component: () => import("../views/MerchantDashboardView.vue"),
        meta: {
          title: "商户总览",
          scope: "merchant",
          allowedRoleCodes: ["merchant_admin"],
          requiredAllAuthorities: ["report:view"],
          requiredAllPackageFeatures: [PACKAGE_FEATURES.merchantDashboard]
        }
      },
      {
        path: "merchant/reports",
        name: "merchant-reports",
        component: () => import("../views/MerchantReportsView.vue"),
        meta: {
          title: "经营报表",
          scope: "merchant",
          allowedRoleCodes: ["merchant_admin"],
          requiredAllAuthorities: ["report:view"],
          requiredAllPackageFeatures: [PACKAGE_FEATURES.reportView]
        }
      },
      {
        path: "merchant/products",
        name: "merchant-products",
        component: () => import("../views/MerchantProductsView.vue"),
        meta: {
          title: "商品中心",
          scope: "merchant",
          allowedRoleCodes: ["merchant_admin"],
          requiredAllAuthorities: ["product:view"],
          requiredAllPackageFeatures: [PACKAGE_FEATURES.productManagement],
          caption: "维护商品、分类、条码、价格和库存。"
        }
      },
      {
        path: "merchant/members",
        name: "merchant-members",
        component: () => import("../views/MerchantMembersView.vue"),
        meta: {
          title: "会员中心",
          scope: "merchant",
          allowedRoleCodes: ["merchant_admin"],
          requiredAllAuthorities: ["member:view"],
          requiredAllPackageFeatures: [PACKAGE_FEATURES.memberManagement],
          endpoint: "/api/member/list",
          caption: "支持会员档案、等级、充值与积分跟踪。",
          columns: [
            { prop: "memberName", label: "会员名" },
            { prop: "phone", label: "手机号" },
            { prop: "points", label: "积分" },
            { prop: "balance", label: "余额" }
          ]
        }
      },
      {
        path: "merchant/employees",
        name: "merchant-employees",
        component: () => import("../views/MerchantEmployeesView.vue"),
        meta: {
          title: "员工管理",
          scope: "merchant",
          allowedRoleCodes: ["merchant_admin"],
          requiredAllAuthorities: ["employee:view"],
          requiredAllPackageFeatures: [PACKAGE_FEATURES.employeeManagement],
          caption: "门店员工即收银员，支持账号创建、状态维护和密码重置。"
        }
      },
      {
        path: "merchant/orders",
        name: "merchant-orders",
        component: () => import("../views/MerchantOrdersView.vue"),
        meta: {
          title: "订单中心",
          scope: "merchant",
          allowedRoleCodes: ["merchant_admin"],
          requiredAllAuthorities: ["order:view"],
          requiredAllPackageFeatures: [PACKAGE_FEATURES.orderManagement],
          caption: "查询收银订单、查看明细并核对支付流水。"
        }
      },
      {
        path: "merchant/marketing",
        name: "merchant-marketing",
        component: () => import("../views/MerchantMarketingView.vue"),
        meta: {
          title: "营销中心",
          scope: "merchant",
          allowedRoleCodes: ["merchant_admin"],
          requiredAnyAuthorities: ["coupon:view", "promotion:view"],
          requiredAllPackageFeatures: [PACKAGE_FEATURES.marketingManagement],
          caption: "聚合优惠券、促销活动和营销效果分析。"
        }
      },
      {
        path: "merchant/settings",
        name: "merchant-settings",
        component: () => import("../views/MerchantStoreSettingsView.vue"),
        meta: {
          title: "店铺设置",
          scope: "merchant",
          allowedRoleCodes: ["merchant_admin"],
          requiredAllAuthorities: ["store:setting"],
          requiredAllPackageFeatures: [PACKAGE_FEATURES.storeSetting],
          caption: "维护店铺信息、小票模板、支付方式和门店公告。"
        }
      },
      {
        path: "pos/checkout",
        name: "pos-checkout",
        component: () => import("../views/PosConsoleView.vue"),
        meta: {
          title: "POS 收银台",
          scope: "pos",
          allowedRoleCodes: ["cashier"],
          requiredAllAuthorities: ["order:create"],
          requiredAllPackageFeatures: [PACKAGE_FEATURES.posCheckout],
          caption: "收银员负责商品录入、会员识别、优惠核销和快速结算。"
        }
      },
      {
        path: "pos/shift",
        name: "pos-shift",
        component: () => import("../views/PosShiftView.vue"),
        meta: {
          title: "交班结算",
          scope: "pos",
          allowedRoleCodes: ["cashier"],
          requiredAllAuthorities: ["pos:shift"],
          requiredAllPackageFeatures: [PACKAGE_FEATURES.posShift],
          caption: "收银员交班时核对本班订单数、各支付方式金额和交班备注。"
        }
      },
      {
        path: "platform/dashboard",
        name: "platform-dashboard",
        component: () => import("../views/PlatformDashboardView.vue"),
        meta: { title: "平台总览", scope: "platform", allowedRoleCodes: ["platform_admin"], requiredAllAuthorities: ["platform:dashboard"] }
      },
      {
        path: "platform/tenants",
        name: "platform-tenants",
        component: () => import("../views/PlatformTenantsView.vue"),
        meta: {
          title: "租户管理",
          scope: "platform",
          allowedRoleCodes: ["platform_admin"],
          requiredAllAuthorities: ["tenant:view"],
          caption: "处理商户入驻审核、状态冻结/恢复和租户生命周期管理。"
        }
      },
      {
        path: "platform/packages",
        name: "platform-packages",
        component: () => import("../views/PlatformPackagesView.vue"),
        meta: {
          title: "套餐管理",
          scope: "platform",
          allowedRoleCodes: ["platform_admin"],
          requiredAnyAuthorities: ["package:view", "subscription:view"],
          caption: "维护套餐定义，并查看各租户订阅和升级降级情况。"
        }
      },
      {
        path: "platform/configs",
        name: "platform-configs",
        component: () => import("../views/PlatformConfigsView.vue"),
        meta: {
          title: "系统配置",
          scope: "platform",
          allowedRoleCodes: ["platform_admin"],
          requiredAllAuthorities: ["config:view"],
          caption: "统一维护平台级试用规则、支付开关和通知参数。"
        }
      },
      {
        path: "access-limited",
        name: "access-limited",
        component: () => import("../views/AccessLimitedView.vue"),
        meta: {
          title: "访问受限",
          caption: "当前账号暂无可进入模块，请刷新权限或重新登录。"
        }
      }
    ]
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

router.beforeEach(async (to) => {
  const auth = useAuthStore();
  if (auth.isLoggedIn && to.path !== "/login") {
    const refreshed = await refreshAuthSnapshot(auth);
    if (!refreshed) {
      return "/login";
    }
  }
  if (to.path !== "/login" && !auth.isLoggedIn) {
    return "/login";
  }
  if (to.path === "/login" && auth.isLoggedIn) {
    return resolveHomePath(auth.roleCode, auth.featureCodes);
  }
  if (to.name === "access-limited") {
    return true;
  }
  if (to.meta.allowedRoleCodes && !to.meta.allowedRoleCodes.includes(auth.roleCode)) {
    return fallbackPath(to.path, resolveHomePath(auth.roleCode, auth.featureCodes));
  }
  if (to.meta.requiredAnyAuthorities && !auth.hasAnyAuthority(to.meta.requiredAnyAuthorities)) {
    return fallbackPath(to.path, resolveHomePath(auth.roleCode, auth.featureCodes));
  }
  if (to.meta.requiredAllAuthorities && !auth.hasAllAuthorities(to.meta.requiredAllAuthorities)) {
    return fallbackPath(to.path, resolveHomePath(auth.roleCode, auth.featureCodes));
  }
  if (to.meta.requiredAnyPackageFeatures && !auth.hasAnyFeature(to.meta.requiredAnyPackageFeatures)) {
    return fallbackPath(to.path, resolveHomePath(auth.roleCode, auth.featureCodes));
  }
  if (to.meta.requiredAllPackageFeatures && !auth.hasAllFeatures(to.meta.requiredAllPackageFeatures)) {
    return fallbackPath(to.path, resolveHomePath(auth.roleCode, auth.featureCodes));
  }
  return true;
});

function fallbackPath(currentPath: string, nextPath: string) {
  return nextPath === currentPath ? "/access-limited" : nextPath;
}

async function refreshAuthSnapshot(auth: ReturnType<typeof useAuthStore>) {
  try {
    const currentUser = await fetchCurrentUser(auth.roleCode === "platform_admin" ? "platform" : "merchant");
    auth.setAuth({
      tenantId: currentUser.tenantId,
      username: currentUser.username,
      nickname: currentUser.nickname,
      roleCode: currentUser.roleCode,
      packageName: currentUser.packageName ?? "",
      packageCode: currentUser.packageCode ?? "",
      authorities: currentUser.authorities ?? [],
      featureCodes: currentUser.featureCodes ?? []
    });
    return true;
  } catch {
    auth.logout();
    return false;
  }
}

export default router;
