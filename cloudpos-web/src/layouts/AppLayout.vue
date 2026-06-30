<template>
  <div class="shell">
    <aside class="shell__sidebar">
      <div class="brand">
        <div class="brand__mark">CP</div>
        <div>
          <div class="brand__name">CloudPOS</div>
          <div class="brand__sub">SaaS Console</div>
        </div>
      </div>
      <div class="sidebar__group">
        <RouterLink v-for="item in menuItems" :key="item.to" :to="item.to" class="menu-link" active-class="menu-link--active">
          <span>{{ item.label }}</span>
          <small>{{ item.desc }}</small>
        </RouterLink>
      </div>
    </aside>
    <main class="shell__content">
      <header class="topbar">
        <div>
          <h1>{{ route.meta.title }}</h1>
          <p>{{ route.meta.caption ?? "围绕收银、会员、营销与平台运营的统一控制台。" }}</p>
        </div>
        <div class="topbar__actions">
          <div class="identity">
            <strong>{{ auth.nickname || auth.username }}</strong>
            <span>{{ identityLabel }}</span>
          </div>
          <el-button type="primary" plain @click="handleLogout">退出</el-button>
        </div>
      </header>
      <section class="content-panel">
        <div v-if="routeError" class="route-error">
          <h3>页面加载异常</h3>
          <p>{{ routeError }}</p>
          <el-button type="primary" plain @click="clearRouteError">重新显示当前页面</el-button>
        </div>
        <RouterView v-else />
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, onErrorCaptured, ref, watch } from "vue";
import { useRoute, useRouter, RouterLink, RouterView } from "vue-router";
import { PACKAGE_FEATURES } from "../constants/packageFeatures";
import { useAuthStore } from "../stores/auth";

const auth = useAuthStore();
const route = useRoute();
const router = useRouter();
const routeError = ref("");

const merchantItems = [
  { to: "/merchant/dashboard", label: "商户总览", desc: "经营指标与看板", feature: PACKAGE_FEATURES.merchantDashboard, authorities: ["report:view"] },
  { to: "/merchant/products", label: "商品中心", desc: "商品与库存", feature: PACKAGE_FEATURES.productManagement, authorities: ["product:view"] },
  { to: "/merchant/employees", label: "员工管理", desc: "门店账号与状态", feature: PACKAGE_FEATURES.employeeManagement, authorities: ["employee:view"] },
  { to: "/merchant/members", label: "会员中心", desc: "等级、充值、积分", feature: PACKAGE_FEATURES.memberManagement, authorities: ["member:view"] },
  { to: "/merchant/orders", label: "订单中心", desc: "收银订单与退款", feature: PACKAGE_FEATURES.orderManagement, authorities: ["order:view"] },
  { to: "/merchant/marketing", label: "营销中心", desc: "优惠券与活动", feature: PACKAGE_FEATURES.marketingManagement, anyAuthorities: ["coupon:view", "promotion:view"] },
  { to: "/merchant/reports", label: "经营报表", desc: "趋势与排行", feature: PACKAGE_FEATURES.reportView, authorities: ["report:view"] },
  { to: "/merchant/settings", label: "店铺设置", desc: "收银配置与小票模板", feature: PACKAGE_FEATURES.storeSetting, authorities: ["store:setting"] }
];

const posItems = [
  { to: "/pos/checkout", label: "扫码收银", desc: "点单、会员识别、优惠核销", feature: PACKAGE_FEATURES.posCheckout, authorities: ["order:create"] },
  { to: "/pos/shift", label: "交班结算", desc: "班次统计与交班备注", feature: PACKAGE_FEATURES.posShift, authorities: ["pos:shift"] }
];

const platformItems = [
  { to: "/platform/dashboard", label: "平台总览", desc: "租户、套餐与配置总览", authorities: ["platform:dashboard"] },
  { to: "/platform/tenants", label: "租户审核", desc: "入驻审核与状态管理", authorities: ["tenant:view"] },
  { to: "/platform/packages", label: "套餐管理", desc: "套餐定义与订阅查看", anyAuthorities: ["package:view", "subscription:view"] },
  { to: "/platform/configs", label: "系统配置", desc: "试用、支付与通知参数", authorities: ["config:view"] }
];

const menuItems = computed(() => {
  if (auth.isPlatform) {
    return platformItems.filter((item) => hasMenuAuthorities(item));
  }
  if (auth.isCashier) {
    return posItems.filter((item) => auth.hasFeature(item.feature) && hasMenuAuthorities(item));
  }
  return merchantItems.filter((item) => auth.hasFeature(item.feature) && hasMenuAuthorities(item));
});

const identityLabel = computed(() => {
  if (auth.isPlatform) {
    return "超级管理员 / 平台控制台";
  }
  if (auth.isCashier) {
    return `${auth.packageName || "门店收银员套餐"} / 租户 ${auth.tenantId}`;
  }
  return `${auth.packageName || "商户套餐"} / 租户 ${auth.tenantId}`;
});

watch(
  () => route.fullPath,
  () => {
    routeError.value = "";
  }
);

onErrorCaptured((error) => {
  routeError.value = error instanceof Error && error.message
    ? error.message
    : "当前页面渲染失败，请先切换页面或重新显示。";
  return false;
});

function clearRouteError() {
  routeError.value = "";
}

function handleLogout() {
  auth.logout();
  router.push("/login");
}

function hasMenuAuthorities(item: { authorities?: string[]; anyAuthorities?: string[] }) {
  return auth.hasAllAuthorities(item.authorities) && auth.hasAnyAuthority(item.anyAuthorities);
}
</script>

<style scoped>
.shell {
  display: grid;
  grid-template-columns: 280px 1fr;
  min-height: 100vh;
}

.shell__sidebar {
  position: sticky;
  top: 0;
  align-self: start;
  height: 100vh;
  overflow-y: auto;
  padding: 28px 22px;
  background: linear-gradient(180deg, rgba(12, 77, 83, 0.97) 0%, rgba(8, 43, 61, 0.98) 100%);
  color: #f4f8fb;
}

.brand {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 30px;
}

.brand__mark {
  width: 52px;
  height: 52px;
  border-radius: 18px;
  display: grid;
  place-items: center;
  background: linear-gradient(145deg, #f2bd45, #f3982f);
  color: #25314f;
  font-weight: 700;
}

.brand__name {
  font-size: 22px;
  font-weight: 700;
}

.brand__sub {
  margin-top: 4px;
  color: rgba(244, 248, 251, 0.72);
  font-size: 13px;
}

.sidebar__group {
  display: grid;
  gap: 10px;
}

.menu-link {
  display: block;
  padding: 16px 16px 15px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.04);
  color: rgba(244, 248, 251, 0.8);
  transition: transform 0.18s ease, background 0.18s ease;
}

.menu-link span,
.menu-link small {
  display: block;
}

.menu-link span {
  font-weight: 600;
}

.menu-link small {
  margin-top: 6px;
  color: rgba(244, 248, 251, 0.55);
}

.menu-link:hover,
.menu-link--active {
  transform: translateX(3px);
  background: rgba(255, 255, 255, 0.12);
}

.shell__content {
  padding: 24px;
}

.topbar {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 18px;
  margin-bottom: 20px;
}

.topbar h1 {
  margin: 0;
  font-size: 30px;
}

.topbar p {
  margin: 8px 0 0;
  color: var(--ink-soft);
}

.topbar__actions {
  display: flex;
  gap: 14px;
  align-items: center;
}

.identity {
  padding: 12px 16px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.7);
  box-shadow: var(--shadow-soft);
}

.identity strong,
.identity span {
  display: block;
}

.identity span {
  margin-top: 4px;
  color: var(--ink-soft);
  font-size: 13px;
}

.content-panel {
  min-height: calc(100vh - 120px);
}

.route-error {
  padding: 28px;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.86);
  box-shadow: var(--shadow-soft);
  border: 1px solid rgba(189, 68, 52, 0.18);
}

.route-error h3 {
  margin: 0;
  color: #bd4434;
}

.route-error p {
  margin: 10px 0 20px;
  color: var(--ink-soft);
  line-height: 1.7;
}

@media (max-width: 960px) {
  .shell {
    grid-template-columns: 1fr;
  }

  .shell__sidebar {
    position: static;
    height: auto;
    overflow: visible;
    padding-bottom: 18px;
  }

  .topbar {
    flex-direction: column;
  }
}
</style>
