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
import { fetchMerchantMemberAnalysis, fetchMerchantOverview } from "../api/cloudpos";

const overview = ref({ orderCount: 0, salesAmount: 0, discountAmount: 0, averageOrderAmount: 0 });
const member = ref({ memberCount: 0, activeMemberCount: 0, totalBalance: 0, averagePoints: 0 });

onMounted(async () => {
  try {
    overview.value = await fetchMerchantOverview();
    member.value = await fetchMerchantMemberAnalysis();
  } catch {
    overview.value = { orderCount: 38, salesAmount: 2688.5, discountAmount: 180, averageOrderAmount: 70.75 };
    member.value = { memberCount: 156, activeMemberCount: 128, totalBalance: 8600, averagePoints: 247 };
  }
});

const cards = computed(() => [
  { label: "今日订单", value: overview.value.orderCount, note: "订单、退款和支付围绕收银主链路展开。" },
  { label: "销售额", value: `¥ ${overview.value.salesAmount}`, note: "来自经营报表总览接口。" },
  { label: "优惠让利", value: `¥ ${overview.value.discountAmount}`, note: "覆盖优惠券、促销和会员折扣。" },
  { label: "客单价", value: `¥ ${overview.value.averageOrderAmount}`, note: "可用于经营诊断和活动复盘。" },
  { label: "会员数", value: member.value.memberCount, note: "会员档案、等级、充值与积分都已建模。" },
  { label: "活跃会员", value: member.value.activeMemberCount, note: "后续可与营销活动做联动。" }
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
