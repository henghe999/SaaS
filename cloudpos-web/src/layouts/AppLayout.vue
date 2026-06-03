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
            <span>{{ auth.role === "platform" ? "平台管理员" : `商户管理员 / 租户 ${auth.tenantId}` }}</span>
          </div>
          <el-button type="primary" plain @click="handleLogout">退出</el-button>
        </div>
      </header>
      <section class="content-panel">
        <RouterView />
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed } from "vue";
import { useRoute, useRouter, RouterLink, RouterView } from "vue-router";
import { useAuthStore } from "../stores/auth";

const auth = useAuthStore();
const route = useRoute();
const router = useRouter();

const merchantItems = [
  { to: "/merchant/dashboard", label: "商户总览", desc: "经营指标与看板" },
  { to: "/merchant/pos", label: "POS 收银台", desc: "点单、会员、结算" },
  { to: "/merchant/products", label: "商品中心", desc: "商品与库存" },
  { to: "/merchant/employees", label: "员工管理", desc: "门店账号与状态" },
  { to: "/merchant/members", label: "会员中心", desc: "等级、充值、积分" },
  { to: "/merchant/orders", label: "订单中心", desc: "收银订单与退款" },
  { to: "/merchant/marketing", label: "营销中心", desc: "优惠券与活动" },
  { to: "/merchant/reports", label: "经营报表", desc: "趋势与排行" }
];

const platformItems = [
  { to: "/platform/dashboard", label: "平台总览", desc: "租户与交易视图" },
  { to: "/platform/tenants", label: "租户管理", desc: "商户生命周期" },
  { to: "/platform/subscriptions", label: "套餐管理", desc: "订阅与到期" }
];

const menuItems = computed(() => (auth.role === "platform" ? platformItems : merchantItems));

function handleLogout() {
  auth.logout();
  router.push("/login");
}
</script>

<style scoped>
.shell {
  display: grid;
  grid-template-columns: 280px 1fr;
  min-height: 100vh;
}

.shell__sidebar {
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

@media (max-width: 960px) {
  .shell {
    grid-template-columns: 1fr;
  }

  .shell__sidebar {
    padding-bottom: 18px;
  }

  .topbar {
    flex-direction: column;
  }
}
</style>
