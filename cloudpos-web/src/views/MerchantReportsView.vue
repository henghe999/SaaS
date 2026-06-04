<template>
  <div class="report-layout">
    <section class="report-panel report-panel--hero">
      <div class="hero-head">
        <div>
          <h3>经营报表</h3>
          <p>按时间窗口查看订单、销售、让利、会员和商品表现，帮助门店快速复盘经营结果。</p>
        </div>
        <div class="hero-actions">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            unlink-panels
          />
          <el-select v-model="rankingLimit" class="limit-select">
            <el-option label="Top 5" :value="5" />
            <el-option label="Top 10" :value="10" />
            <el-option label="Top 20" :value="20" />
          </el-select>
          <el-button type="primary" :loading="loading" @click="loadReports">刷新数据</el-button>
        </div>
      </div>
      <div class="overview-cards">
        <article class="overview-card">
          <span>订单总数</span>
          <strong>{{ overview.orderCount }}</strong>
          <small>统计区间内成交订单</small>
        </article>
        <article class="overview-card">
          <span>销售额</span>
          <strong>¥ {{ overview.salesAmount.toFixed(2) }}</strong>
          <small>平均客单 ¥ {{ overview.averageOrderAmount.toFixed(2) }}</small>
        </article>
        <article class="overview-card">
          <span>优惠让利</span>
          <strong>¥ {{ overview.discountAmount.toFixed(2) }}</strong>
          <small>覆盖会员折扣、促销和优惠券</small>
        </article>
        <article class="overview-card">
          <span>活跃会员</span>
          <strong>{{ memberAnalysis.activeMemberCount }}</strong>
          <small>会员总数 {{ memberAnalysis.memberCount }}</small>
        </article>
      </div>
    </section>

    <section class="report-panel">
      <div class="section-head">
        <div>
          <h4>本期对比上期</h4>
          <p>基于相同天数窗口对比订单、销售和让利变化，帮助快速判断经营波动。</p>
        </div>
      </div>
      <div class="compare-grid">
        <article class="compare-card">
          <span>订单变化</span>
          <strong>{{ compareDelta(overview.orderCount, previousOverview.orderCount) }}</strong>
          <small>上期 {{ previousOverview.orderCount }} 单</small>
        </article>
        <article class="compare-card">
          <span>销售变化</span>
          <strong>{{ compareDelta(overview.salesAmount, previousOverview.salesAmount, true) }}</strong>
          <small>上期 ¥ {{ previousOverview.salesAmount.toFixed(2) }}</small>
        </article>
        <article class="compare-card">
          <span>优惠变化</span>
          <strong>{{ compareDelta(overview.discountAmount, previousOverview.discountAmount, true) }}</strong>
          <small>上期 ¥ {{ previousOverview.discountAmount.toFixed(2) }}</small>
        </article>
        <article class="compare-card">
          <span>客单变化</span>
          <strong>{{ compareDelta(overview.averageOrderAmount, previousOverview.averageOrderAmount, true) }}</strong>
          <small>上期 ¥ {{ previousOverview.averageOrderAmount.toFixed(2) }}</small>
        </article>
      </div>
    </section>

    <section class="report-grid">
      <section class="report-panel">
        <div class="section-head">
          <div>
            <h4>销售趋势</h4>
            <p>同时观察日销售额和订单量，判断促销窗口是否有效带动成交。</p>
          </div>
        </div>
        <div v-if="dailyTrend.length === 0" class="empty-box">当前时间范围内暂无趋势数据。</div>
        <div v-else ref="trendChartRef" class="trend-chart"></div>
      </section>

      <section class="report-panel">
        <div class="section-head">
          <div>
            <h4>会员分析</h4>
            <p>关注会员规模、储值和积分水平，辅助设计复购策略。</p>
          </div>
        </div>
        <div class="member-grid">
          <article class="member-card">
            <span>会员总数</span>
            <strong>{{ memberAnalysis.memberCount }}</strong>
          </article>
          <article class="member-card">
            <span>活跃会员</span>
            <strong>{{ memberAnalysis.activeMemberCount }}</strong>
          </article>
          <article class="member-card">
            <span>会员储值</span>
            <strong>¥ {{ memberAnalysis.totalBalance.toFixed(2) }}</strong>
          </article>
          <article class="member-card">
            <span>平均积分</span>
            <strong>{{ memberAnalysis.averagePoints.toFixed(1) }}</strong>
          </article>
        </div>
        <div class="member-note">
          <span>会员活跃率</span>
          <b>{{ activeMemberRate }}%</b>
        </div>
      </section>
    </section>

    <section class="report-grid">
      <section class="report-panel">
        <div class="section-head">
          <div>
            <h4>商品销量排行</h4>
            <p>根据销量和销售额识别核心爆品。</p>
          </div>
        </div>
        <el-table :data="ranking" stripe>
          <el-table-column label="排名" width="80">
            <template #default="{ $index }">#{{ $index + 1 }}</template>
          </el-table-column>
          <el-table-column prop="productName" label="商品" min-width="180" />
          <el-table-column prop="salesQuantity" label="销量" width="100" />
          <el-table-column label="销售额" width="140">
            <template #default="{ row }">¥ {{ Number(row.salesAmount ?? 0).toFixed(2) }}</template>
          </el-table-column>
        </el-table>
      </section>

      <section class="report-panel">
        <div class="section-head">
          <div>
            <h4>经营提示</h4>
            <p>结合当前报表给出简短运营信号，方便值班时快速判断。</p>
          </div>
        </div>
        <div class="insight-list">
          <article class="insight-card">
            <span>客单表现</span>
            <strong>{{ averageOrderSignal }}</strong>
            <small>当前平均客单为 ¥ {{ overview.averageOrderAmount.toFixed(2) }}</small>
          </article>
          <article class="insight-card">
            <span>让利水平</span>
            <strong>{{ discountRate }}%</strong>
            <small>优惠占销售额比例，可用于评估活动成本。</small>
          </article>
          <article class="insight-card">
            <span>爆品贡献</span>
            <strong>{{ topProductLabel }}</strong>
            <small>排行榜第一名，用于备货与主推陈列。</small>
          </article>
        </div>
      </section>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from "vue";
import { ElMessage } from "element-plus";
import {
  fetchMerchantDailyTrend,
  fetchMerchantMemberAnalysis,
  fetchMerchantOverview,
  fetchProductRanking
} from "../api/cloudpos";

type TrendItem = { reportDate: string; orderCount: number; salesAmount: number };
type RankingItem = { productName: string; salesQuantity: number; salesAmount: number };

const dateRange = ref<[string, string]>(createDefaultRange());
const rankingLimit = ref(10);
const loading = ref(false);
const trendChartRef = ref<HTMLDivElement | null>(null);

const overview = ref({
  orderCount: 0,
  salesAmount: 0,
  discountAmount: 0,
  averageOrderAmount: 0
});
const previousOverview = ref({
  orderCount: 0,
  salesAmount: 0,
  discountAmount: 0,
  averageOrderAmount: 0
});
const memberAnalysis = ref({
  memberCount: 0,
  activeMemberCount: 0,
  totalBalance: 0,
  averagePoints: 0
});
const dailyTrend = ref<TrendItem[]>([]);
const ranking = ref<RankingItem[]>([]);

let chartModule: any;
let trendChart: any;

const activeMemberRate = computed(() => {
  if (!memberAnalysis.value.memberCount) {
    return "0.0";
  }
  return ((memberAnalysis.value.activeMemberCount / memberAnalysis.value.memberCount) * 100).toFixed(1);
});

const discountRate = computed(() => {
  if (!overview.value.salesAmount) {
    return "0.0";
  }
  return ((overview.value.discountAmount / overview.value.salesAmount) * 100).toFixed(1);
});

const averageOrderSignal = computed(() => {
  if (overview.value.averageOrderAmount >= 80) {
    return "高客单";
  }
  if (overview.value.averageOrderAmount >= 40) {
    return "稳态客单";
  }
  return "可提升";
});

const topProductLabel = computed(() => ranking.value[0]?.productName ?? "暂无数据");

onMounted(async () => {
  await loadReports();
  if (typeof window !== "undefined") {
    window.addEventListener("resize", resizeChart);
  }
});

onBeforeUnmount(() => {
  if (typeof window !== "undefined") {
    window.removeEventListener("resize", resizeChart);
  }
  trendChart?.dispose?.();
});

watch(dailyTrend, async () => {
  await nextTick();
  await renderTrendChart();
});

async function loadReports() {
  loading.value = true;
  try {
    const [startDate, endDate] = dateRange.value;
    const previousRange = createPreviousRange(startDate, endDate);
    const [overviewData, trendData, rankingData, memberData, previousOverviewData] = await Promise.all([
      fetchMerchantOverview({ startDate, endDate }),
      fetchMerchantDailyTrend({ startDate, endDate }),
      fetchProductRanking({ startDate, endDate, limit: rankingLimit.value }),
      fetchMerchantMemberAnalysis(),
      fetchMerchantOverview(previousRange)
    ]);

    overview.value = {
      orderCount: Number(overviewData.orderCount ?? 0),
      salesAmount: Number(overviewData.salesAmount ?? 0),
      discountAmount: Number(overviewData.discountAmount ?? 0),
      averageOrderAmount: Number(overviewData.averageOrderAmount ?? 0)
    };
    previousOverview.value = {
      orderCount: Number(previousOverviewData.orderCount ?? 0),
      salesAmount: Number(previousOverviewData.salesAmount ?? 0),
      discountAmount: Number(previousOverviewData.discountAmount ?? 0),
      averageOrderAmount: Number(previousOverviewData.averageOrderAmount ?? 0)
    };
    dailyTrend.value = Array.isArray(trendData)
      ? trendData.map((item: any) => ({
          reportDate: item.reportDate,
          orderCount: Number(item.orderCount ?? 0),
          salesAmount: Number(item.salesAmount ?? 0)
        }))
      : [];
    ranking.value = Array.isArray(rankingData)
      ? rankingData.map((item: any) => ({
          productName: item.productName,
          salesQuantity: Number(item.salesQuantity ?? 0),
          salesAmount: Number(item.salesAmount ?? 0)
        }))
      : [];
    memberAnalysis.value = {
      memberCount: Number(memberData.memberCount ?? 0),
      activeMemberCount: Number(memberData.activeMemberCount ?? 0),
      totalBalance: Number(memberData.totalBalance ?? 0),
      averagePoints: Number(memberData.averagePoints ?? 0)
    };
  } catch {
    ElMessage.error("报表加载失败，请确认商户端报表接口可用。");
  } finally {
    loading.value = false;
  }
}

async function renderTrendChart() {
  if (!trendChartRef.value || dailyTrend.value.length === 0) {
    trendChart?.dispose?.();
    trendChart = null;
    return;
  }

  if (!chartModule) {
    chartModule = await import("echarts");
  }

  if (!trendChart) {
    trendChart = chartModule.init(trendChartRef.value);
  }

  trendChart.setOption({
    tooltip: {
      trigger: "axis"
    },
    legend: {
      data: ["销售额", "订单量"]
    },
    grid: {
      left: 36,
      right: 24,
      top: 48,
      bottom: 28,
      containLabel: true
    },
    xAxis: {
      type: "category",
      boundaryGap: false,
      data: dailyTrend.value.map((item) => item.reportDate)
    },
    yAxis: [
      {
        type: "value",
        name: "销售额"
      },
      {
        type: "value",
        name: "订单量"
      }
    ],
    series: [
      {
        name: "销售额",
        type: "line",
        smooth: true,
        areaStyle: {
          opacity: 0.15
        },
        data: dailyTrend.value.map((item) => item.salesAmount),
        color: "#0d6f61"
      },
      {
        name: "订单量",
        type: "bar",
        yAxisIndex: 1,
        data: dailyTrend.value.map((item) => item.orderCount),
        color: "#c57f2c",
        barMaxWidth: 28
      }
    ]
  });
}

function resizeChart() {
  trendChart?.resize?.();
}

function createDefaultRange(): [string, string] {
  const end = new Date();
  const start = new Date();
  start.setDate(end.getDate() - 6);
  return [formatDate(start), formatDate(end)];
}

function createPreviousRange(startDate: string, endDate: string) {
  const start = new Date(startDate);
  const end = new Date(endDate);
  const duration = Math.max(1, Math.round((end.getTime() - start.getTime()) / (24 * 60 * 60 * 1000)) + 1);
  const previousEnd = new Date(start);
  previousEnd.setDate(previousEnd.getDate() - 1);
  const previousStart = new Date(previousEnd);
  previousStart.setDate(previousStart.getDate() - duration + 1);
  return {
    startDate: formatDate(previousStart),
    endDate: formatDate(previousEnd)
  };
}

function compareDelta(current: number, previous: number, currency = false) {
  const diff = current - previous;
  const prefix = diff > 0 ? "+" : "";
  if (currency) {
    return `${prefix}¥ ${diff.toFixed(2)}`;
  }
  return `${prefix}${diff.toFixed(0)}`;
}

function formatDate(date: Date) {
  const year = date.getFullYear();
  const month = `${date.getMonth() + 1}`.padStart(2, "0");
  const day = `${date.getDate()}`.padStart(2, "0");
  return `${year}-${month}-${day}`;
}
</script>

<style scoped>
.report-layout {
  display: grid;
  gap: 18px;
}

.report-grid {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr;
  gap: 18px;
}

.report-panel {
  padding: 22px;
  border-radius: 24px;
  background: var(--panel);
  box-shadow: var(--shadow-soft);
}

.report-panel--hero {
  display: grid;
  gap: 20px;
}

.hero-head,
.section-head {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  align-items: flex-start;
}

.report-panel h3,
.report-panel h4 {
  margin: 0;
}

.report-panel p {
  margin: 10px 0 0;
  color: var(--ink-soft);
  line-height: 1.7;
}

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.limit-select {
  width: 110px;
}

.overview-cards,
.compare-grid,
.member-grid,
.insight-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 14px;
}

.overview-card,
.compare-card,
.member-card,
.insight-card {
  padding: 16px 18px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.88);
  border: 1px solid rgba(13, 111, 97, 0.08);
}

.overview-card span,
.overview-card strong,
.overview-card small,
.compare-card span,
.compare-card strong,
.compare-card small,
.member-card span,
.member-card strong,
.insight-card span,
.insight-card strong,
.insight-card small {
  display: block;
}

.overview-card strong,
.compare-card strong,
.member-card strong,
.insight-card strong {
  margin: 8px 0;
  font-size: 28px;
  color: var(--brand-deep);
}

.overview-card small,
.compare-card small,
.insight-card small {
  color: var(--ink-soft);
}

.trend-chart {
  width: 100%;
  height: 360px;
}

.member-note {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  padding: 14px 16px;
  border-radius: 16px;
  background: rgba(13, 111, 97, 0.08);
  color: var(--brand-deep);
}

.member-note b {
  font-size: 24px;
}

.empty-box {
  padding: 18px;
  border-radius: 18px;
  text-align: center;
  color: var(--ink-soft);
  background: rgba(255, 255, 255, 0.72);
}

@media (max-width: 1100px) {
  .report-grid {
    grid-template-columns: 1fr;
  }

  .hero-head,
  .section-head {
    flex-direction: column;
  }

  .hero-actions {
    width: 100%;
  }

  .limit-select {
    width: 100%;
  }
}
</style>
