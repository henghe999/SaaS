<template>
  <div class="shift-layout">
    <section class="shift-panel shift-panel--hero">
      <div class="hero-copy">
        <div>
          <h3>交班结算</h3>
          <p>收银员在本页完成班次开启、交班统计核对和交班备注填写，满足门店值班结算场景。</p>
        </div>
        <div class="hero-actions">
          <el-button plain @click="loadCurrentShift">刷新班次</el-button>
          <el-button v-if="!currentShift" type="primary" :loading="opening" @click="handleOpenShift">开始当班</el-button>
        </div>
      </div>

      <div class="hero-badge">
        <strong>{{ auth.nickname || auth.username }}</strong>
        <span>租户 {{ auth.tenantId }} 收银员</span>
      </div>
    </section>

    <section v-if="currentShift" class="shift-grid">
      <section class="shift-panel">
        <div class="section-head">
          <div>
            <h4>当前班次</h4>
            <p>订单与支付汇总来自当前收银员自开班以来的订单数据。</p>
          </div>
          <el-tag type="success">进行中</el-tag>
        </div>

        <div class="detail-grid">
          <article class="detail-card detail-card--shift-no">
            <span>班次号</span>
            <strong class="shift-no-text">{{ currentShift.shiftNo }}</strong>
          </article>
          <article class="detail-card">
            <span>开始时间</span>
            <strong>{{ formatDateTime(currentShift.startedAt) }}</strong>
          </article>
          <article class="detail-card">
            <span>订单数</span>
            <strong>{{ currentShift.orderCount }}</strong>
          </article>
          <article class="detail-card">
            <span>总营业额</span>
            <strong>¥ {{ currentShift.totalAmount.toFixed(2) }}</strong>
          </article>
        </div>
      </section>

      <section class="shift-panel">
        <div class="section-head">
          <div>
            <h4>支付汇总</h4>
            <p>用于收银员交班时快速核对现金、扫码和会员余额实收。</p>
          </div>
        </div>

        <div class="payment-grid">
          <article class="payment-card">
            <span>现金</span>
            <strong>¥ {{ currentShift.cashAmount.toFixed(2) }}</strong>
          </article>
          <article class="payment-card">
            <span>微信</span>
            <strong>¥ {{ currentShift.wechatAmount.toFixed(2) }}</strong>
          </article>
          <article class="payment-card">
            <span>支付宝</span>
            <strong>¥ {{ currentShift.alipayAmount.toFixed(2) }}</strong>
          </article>
          <article class="payment-card">
            <span>会员余额</span>
            <strong>¥ {{ currentShift.memberBalanceAmount.toFixed(2) }}</strong>
          </article>
        </div>
      </section>
    </section>

    <section v-if="currentShift" class="shift-panel">
      <div class="section-head">
        <div>
          <h4>结束交班</h4>
          <p>填写本班备注后可结束当前班次，系统会固化交班汇总数据。</p>
        </div>
      </div>
      <el-input
        v-model="closeRemark"
        type="textarea"
        :rows="4"
        placeholder="填写现金差异、异常订单、交接事项等备注"
      />
      <div class="close-actions">
        <el-button type="danger" :loading="closing" @click="handleCloseShift">确认交班</el-button>
      </div>
    </section>

    <section v-else class="shift-panel empty-panel">
      <strong>当前没有进行中的班次。</strong>
      <p>点击“开始当班”后，收银员即可进入正常收银、会员识别、优惠核销和交班统计流程。</p>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { ElMessage } from "element-plus";
import { closeShift, fetchCurrentShift, openShift } from "../api/cloudpos";
import { useAuthStore } from "../stores/auth";

interface ShiftItem {
  id: number;
  shiftNo: string;
  startedAt?: string;
  endedAt?: string;
  orderCount: number;
  totalAmount: number;
  cashAmount: number;
  wechatAmount: number;
  alipayAmount: number;
  memberBalanceAmount: number;
  status: number;
  remark?: string;
}

const auth = useAuthStore();
const loading = ref(false);
const opening = ref(false);
const closing = ref(false);
const closeRemark = ref("");
const currentShift = ref<ShiftItem | null>(null);

onMounted(() => {
  void loadCurrentShift();
});

async function loadCurrentShift() {
  loading.value = true;
  try {
    const data = await fetchCurrentShift();
    currentShift.value = data ? normalizeShift(data as Record<string, unknown>) : null;
    closeRemark.value = currentShift.value?.remark ?? "";
  } catch {
    currentShift.value = null;
    ElMessage.error("班次信息加载失败，请确认收银员权限和后端服务状态。");
  } finally {
    loading.value = false;
  }
}

async function handleOpenShift() {
  opening.value = true;
  try {
    const data = await openShift();
    currentShift.value = normalizeShift(data as Record<string, unknown>);
    ElMessage.success("班次已开启。");
  } catch {
    ElMessage.error("开启班次失败，请确认后端服务可用。");
  } finally {
    opening.value = false;
  }
}

async function handleCloseShift() {
  closing.value = true;
  try {
    await closeShift({ remark: closeRemark.value });
    currentShift.value = null;
    closeRemark.value = "";
    ElMessage.success("交班完成。");
  } catch {
    ElMessage.error("交班失败，请稍后重试。");
  } finally {
    closing.value = false;
  }
}

function normalizeShift(item: Record<string, unknown>): ShiftItem {
  return {
    id: Number(item.id ?? 0),
    shiftNo: String(item.shiftNo ?? ""),
    startedAt: item.startedAt ? String(item.startedAt) : "",
    endedAt: item.endedAt ? String(item.endedAt) : "",
    orderCount: Number(item.orderCount ?? 0),
    totalAmount: Number(item.totalAmount ?? 0),
    cashAmount: Number(item.cashAmount ?? 0),
    wechatAmount: Number(item.wechatAmount ?? 0),
    alipayAmount: Number(item.alipayAmount ?? 0),
    memberBalanceAmount: Number(item.memberBalanceAmount ?? 0),
    status: Number(item.status ?? 0),
    remark: item.remark ? String(item.remark) : ""
  };
}

function formatDateTime(value?: string) {
  if (!value) {
    return "-";
  }
  return value.replace("T", " ").slice(0, 19);
}
</script>

<style scoped>
.shift-layout {
  display: grid;
  gap: 18px;
}

.shift-panel {
  padding: 22px;
  border-radius: 24px;
  background: var(--panel);
  box-shadow: var(--shadow-soft);
}

.shift-panel--hero {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  align-items: flex-start;
}

.shift-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 18px;
}

.hero-copy,
.section-head {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  align-items: flex-start;
}

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.shift-panel h3,
.shift-panel h4 {
  margin: 0;
}

.shift-panel p {
  margin: 10px 0 0;
  color: var(--ink-soft);
  line-height: 1.7;
}

.hero-badge {
  min-width: 220px;
  padding: 16px 18px;
  border-radius: 18px;
  background: rgba(13, 111, 97, 0.08);
  color: var(--brand-deep);
}

.hero-badge strong,
.hero-badge span,
.detail-card span,
.detail-card strong,
.payment-card span,
.payment-card strong {
  display: block;
}

.hero-badge span {
  margin-top: 8px;
}

.detail-grid,
.payment-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 14px;
}

.detail-card,
.payment-card {
  padding: 16px 18px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.88);
  border: 1px solid rgba(13, 111, 97, 0.08);
  min-width: 0;
}

.detail-card strong,
.payment-card strong {
  margin-top: 8px;
  font-size: 24px;
  color: var(--brand-deep);
}

.detail-card--shift-no {
  grid-column: span 2;
}

.shift-no-text {
  font-family: "Consolas", "SFMono-Regular", "Liberation Mono", monospace;
  font-size: 20px;
  line-height: 1.5;
  letter-spacing: 0.03em;
  overflow-wrap: anywhere;
  word-break: break-word;
}

.close-actions {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

.empty-panel {
  text-align: center;
}

@media (max-width: 1100px) {
  .shift-panel--hero,
  .hero-copy,
  .section-head {
    flex-direction: column;
  }

  .shift-grid {
    grid-template-columns: 1fr;
  }

  .hero-badge {
    width: 100%;
  }
}

@media (max-width: 720px) {
  .detail-card--shift-no {
    grid-column: auto;
  }

  .shift-no-text {
    font-size: 18px;
  }
}
</style>
