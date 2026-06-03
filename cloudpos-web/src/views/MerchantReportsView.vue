<template>
  <div class="report-layout">
    <section class="report-panel">
      <h3>商品销量排行</h3>
      <el-table :data="ranking" stripe>
        <el-table-column prop="productName" label="商品" />
        <el-table-column prop="salesQuantity" label="销量" />
        <el-table-column prop="salesAmount" label="销售额" />
      </el-table>
    </section>
    <section class="report-panel report-panel--notes">
      <h3>当前统计能力</h3>
      <ul>
        <li>总览：`/api/report/overview`</li>
        <li>排行：`/api/report/product-ranking`</li>
        <li>趋势：`/api/report/daily-trend`</li>
        <li>会员：`/api/report/member-analysis`</li>
      </ul>
      <p>前端目前先提供数据观察视图，后续可以直接叠加图表与筛选器。</p>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { fetchProductRanking } from "../api/cloudpos";

const ranking = ref<Array<{ productName: string; salesQuantity: number; salesAmount: number | string }>>([]);

onMounted(async () => {
  try {
    ranking.value = await fetchProductRanking();
  } catch {
    ranking.value = [
      { productName: "美式咖啡", salesQuantity: 80, salesAmount: 1440 },
      { productName: "海盐薯片", salesQuantity: 62, salesAmount: 744 }
    ];
  }
});
</script>

<style scoped>
.report-layout {
  display: grid;
  grid-template-columns: 1.3fr 0.7fr;
  gap: 18px;
}

.report-panel {
  padding: 22px;
  border-radius: 24px;
  background: var(--panel);
  box-shadow: var(--shadow-soft);
}

.report-panel h3 {
  margin-top: 0;
}

.report-panel--notes ul {
  padding-left: 18px;
  color: var(--ink-soft);
}

.report-panel--notes p {
  color: var(--ink-soft);
  line-height: 1.7;
}

@media (max-width: 960px) {
  .report-layout {
    grid-template-columns: 1fr;
  }
}
</style>
