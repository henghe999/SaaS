<template>
  <div class="dashboard-grid">
    <div class="metric-card" v-for="card in cards" :key="card.label">
      <span>{{ card.label }}</span>
      <strong>{{ card.value }}</strong>
      <small>{{ card.note }}</small>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { ElMessage } from "element-plus";
import { fetchPlatformOverview } from "../api/cloudpos";

const overview = ref({
  tenantCount: 0,
  activeTenantCount: 0,
  pendingTenantCount: 0,
  frozenTenantCount: 0,
  expiringSoonTenantCount: 0,
  packageDefinitionCount: 0,
  systemConfigCount: 0,
  orderCount: 0,
  totalTradeAmount: 0
});

onMounted(async () => {
  try {
    overview.value = await fetchPlatformOverview();
  } catch {
    ElMessage.error("平台总览加载失败，请确认平台端后端服务可用。");
  }
});

const cards = computed(() => [
  { label: "租户总数", value: overview.value.tenantCount, note: "连接平台的有效商户数。" },
  { label: "活跃租户", value: overview.value.activeTenantCount, note: "状态正常且可继续运营。" },
  { label: "待审核租户", value: overview.value.pendingTenantCount, note: "等待超级管理员完成审核。" },
  { label: "冻结租户", value: overview.value.frozenTenantCount, note: "已暂停经营或待恢复的租户。" },
  { label: "即将到期", value: overview.value.expiringSoonTenantCount, note: "30 天内需要续费或回访。" },
  { label: "套餐定义", value: overview.value.packageDefinitionCount, note: "平台当前可维护的套餐版本数。" },
  { label: "系统配置", value: overview.value.systemConfigCount, note: "平台级配置项总量。" },
  { label: "平台订单", value: overview.value.orderCount, note: "跨租户平台级累计订单量。" },
  { label: "交易总额", value: `¥ ${overview.value.totalTradeAmount}`, note: "来自平台看板汇总接口。" }
]);
</script>

<style scoped>
.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 16px;
}

.metric-card {
  padding: 22px;
  border-radius: 24px;
  background: var(--panel);
  box-shadow: var(--shadow-soft);
}

.metric-card span,
.metric-card strong,
.metric-card small {
  display: block;
}

.metric-card span {
  color: var(--ink-soft);
}

.metric-card strong {
  margin: 10px 0 14px;
  font-size: 34px;
}

.metric-card small {
  color: var(--ink-soft);
  line-height: 1.6;
}
</style>
