<template>
  <div class="order-layout">
    <section class="order-hero">
      <div class="hero-copy">
        <div>
          <h3>订单中心</h3>
          <p>查询 POS 收银订单，核对支付方式、实付金额、优惠金额和商品明细。</p>
        </div>
        <el-button plain @click="loadOrders">刷新订单</el-button>
      </div>
      <div class="hero-stats">
        <article class="hero-card">
          <span>订单数量</span>
          <strong>{{ orders.length }}</strong>
          <small>当前查询结果</small>
        </article>
        <article class="hero-card">
          <span>实收金额</span>
          <strong>¥ {{ totalPaidAmount.toFixed(2) }}</strong>
          <small>已扣除优惠</small>
        </article>
        <article class="hero-card">
          <span>优惠金额</span>
          <strong>¥ {{ totalDiscountAmount.toFixed(2) }}</strong>
          <small>会员、活动和券优惠</small>
        </article>
        <article class="hero-card">
          <span>退款订单</span>
          <strong>{{ refundedCount }}</strong>
          <small>状态为已退款</small>
        </article>
      </div>
    </section>

    <section class="order-panel">
      <div class="panel-head">
        <div>
          <h4>订单查询</h4>
          <p>输入订单号可进行模糊查询，也可以按订单状态筛选。</p>
        </div>
        <div class="panel-actions">
          <el-input v-model="filters.orderNo" clearable placeholder="输入订单号" @keyup.enter="loadOrders" />
          <el-select v-model="filters.status" placeholder="订单状态">
            <el-option label="全部状态" value="all" />
            <el-option label="已支付" :value="1" />
            <el-option label="已退款" :value="2" />
          </el-select>
          <el-button type="primary" @click="loadOrders">查询</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="orders" stripe row-key="id">
        <el-table-column prop="orderNo" label="订单号" min-width="190" />
        <el-table-column label="会员" min-width="100">
          <template #default="{ row }">{{ row.memberId ? `#${row.memberId}` : "散客" }}</template>
        </el-table-column>
        <el-table-column label="原价" min-width="110">
          <template #default="{ row }">¥ {{ formatMoney(row.totalAmount) }}</template>
        </el-table-column>
        <el-table-column label="优惠" min-width="110">
          <template #default="{ row }">¥ {{ formatMoney(row.discountAmount) }}</template>
        </el-table-column>
        <el-table-column label="实付" min-width="120">
          <template #default="{ row }">
            <strong class="amount">¥ {{ formatMoney(row.payAmount) }}</strong>
          </template>
        </el-table-column>
        <el-table-column label="支付方式" min-width="120">
          <template #default="{ row }">{{ payTypeText(row.payType) }}</template>
        </el-table-column>
        <el-table-column label="状态" min-width="110">
          <template #default="{ row }">
            <el-tag :type="orderStatusTag(row.status)">{{ orderStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="下单时间" min-width="180">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" :loading="detailLoadingId === row.id" @click="openDetail(row.id)">
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog v-model="detailVisible" title="订单详情" width="760px">
      <div v-if="selectedDetail" class="detail-layout">
        <section class="detail-card">
          <div class="detail-card__head">
            <div>
              <span>订单号</span>
              <strong>{{ selectedDetail.order.orderNo }}</strong>
            </div>
            <el-tag :type="orderStatusTag(selectedDetail.order.status)">
              {{ orderStatusText(selectedDetail.order.status) }}
            </el-tag>
          </div>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="支付方式">{{ payTypeText(selectedDetail.order.payType) }}</el-descriptions-item>
            <el-descriptions-item label="下单时间">{{ formatDateTime(selectedDetail.order.createTime) }}</el-descriptions-item>
            <el-descriptions-item label="原价">¥ {{ formatMoney(selectedDetail.order.totalAmount) }}</el-descriptions-item>
            <el-descriptions-item label="优惠">¥ {{ formatMoney(selectedDetail.order.discountAmount) }}</el-descriptions-item>
            <el-descriptions-item label="实付">¥ {{ formatMoney(selectedDetail.order.payAmount) }}</el-descriptions-item>
            <el-descriptions-item label="收银员账号">{{ selectedDetail.cashierAccount || "-" }}</el-descriptions-item>
          </el-descriptions>
        </section>

        <section class="detail-card">
          <h4>会员信息</h4>
          <div v-if="selectedDetail.member" class="member-box">
            <span>{{ selectedDetail.member.memberName }}</span>
            <span>{{ selectedDetail.member.phone }}</span>
            <span>余额 ¥ {{ formatMoney(selectedDetail.member.balance) }}</span>
            <span>积分 {{ selectedDetail.member.points ?? 0 }}</span>
          </div>
          <div v-else class="empty-box">该订单未绑定会员。</div>
        </section>

        <section class="detail-card">
          <h4>商品明细</h4>
          <el-table :data="selectedDetail.items" stripe row-key="id">
            <el-table-column prop="productName" label="商品" min-width="180" />
            <el-table-column label="单价" width="110">
              <template #default="{ row }">¥ {{ formatMoney(row.price) }}</template>
            </el-table-column>
            <el-table-column prop="quantity" label="数量" width="90" />
            <el-table-column label="小计" width="120">
              <template #default="{ row }">¥ {{ formatMoney(row.subtotalAmount) }}</template>
            </el-table-column>
          </el-table>
        </section>
      </div>
      <div v-else class="empty-box">订单详情加载中。</div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { ElMessage } from "element-plus";
import { fetchOrderDetail, fetchOrders } from "../api/cloudpos";

interface OrderItem {
  id: number;
  orderNo: string;
  cashierId?: number;
  cashierUsername?: string;
  cashierAccount?: string;
  memberId?: number | null;
  totalAmount: number;
  discountAmount: number;
  payAmount: number;
  payType: number;
  status: number;
  createTime?: string;
}

interface OrderProductItem {
  id: number;
  productId: number;
  productName: string;
  price: number;
  quantity: number;
  subtotalAmount: number;
}

interface MemberItem {
  memberName: string;
  phone: string;
  balance: number;
  points: number;
}

interface OrderDetail {
  order: OrderItem;
  items: OrderProductItem[];
  member?: MemberItem | null;
  cashierUsername?: string;
  cashierAccount?: string;
}

const loading = ref(false);
const detailLoadingId = ref<number | null>(null);
const detailVisible = ref(false);
const orders = ref<OrderItem[]>([]);
const selectedDetail = ref<OrderDetail | null>(null);
const filters = ref<{ orderNo: string; status: number | "all" }>({
  orderNo: "",
  status: "all"
});

const totalPaidAmount = computed(() => orders.value.reduce((sum, item) => sum + Number(item.payAmount ?? 0), 0));
const totalDiscountAmount = computed(() => orders.value.reduce((sum, item) => sum + Number(item.discountAmount ?? 0), 0));
const refundedCount = computed(() => orders.value.filter((item) => item.status === 2).length);

onMounted(() => {
  void loadOrders();
});

async function loadOrders() {
  loading.value = true;
  try {
    const data = await fetchOrders({
      orderNo: filters.value.orderNo || undefined,
      status: filters.value.status === "all" ? undefined : filters.value.status
    });
    orders.value = Array.isArray(data) ? data.map(normalizeOrder) : [];
  } catch {
    orders.value = [];
    ElMessage.error("订单列表加载失败，请确认后端服务和权限配置。");
  } finally {
    loading.value = false;
  }
}

async function openDetail(id: number) {
  detailLoadingId.value = id;
  selectedDetail.value = null;
  try {
    const data = await fetchOrderDetail(id);
    selectedDetail.value = normalizeDetail(data);
    detailVisible.value = true;
  } catch {
    ElMessage.error("订单详情加载失败，请确认订单仍存在且当前账号有权限。");
  } finally {
    detailLoadingId.value = null;
  }
}

function normalizeDetail(data: Record<string, unknown>): OrderDetail {
  const order = normalizeOrder((data.order ?? {}) as Record<string, unknown>);
  const items = Array.isArray(data.items)
    ? data.items.map((item) => normalizeOrderItem(item as Record<string, unknown>))
    : [];
  const member = data.member && typeof data.member === "object"
    ? normalizeMember(data.member as Record<string, unknown>)
    : null;
  const cashierAccount = resolveCashierAccount(data, order);
  return {
    order,
    items,
    member,
    cashierUsername: cashierAccount,
    cashierAccount
  };
}

function normalizeOrder(item: Record<string, unknown>): OrderItem {
  return {
    id: Number(item.id ?? 0),
    orderNo: String(item.orderNo ?? ""),
    cashierId: item.cashierId == null ? undefined : Number(item.cashierId),
    cashierUsername: item.cashierUsername ? String(item.cashierUsername) : undefined,
    cashierAccount: item.cashierAccount ? String(item.cashierAccount) : undefined,
    memberId: item.memberId == null ? null : Number(item.memberId),
    totalAmount: Number(item.totalAmount ?? 0),
    discountAmount: Number(item.discountAmount ?? 0),
    payAmount: Number(item.payAmount ?? 0),
    payType: Number(item.payType ?? 0),
    status: Number(item.status ?? 0),
    createTime: item.createTime ? String(item.createTime) : ""
  };
}

function resolveCashierAccount(data: Record<string, unknown>, order: OrderItem) {
  const directAccount = data.cashierAccount ?? data.cashierUsername;
  if (directAccount) {
    return String(directAccount);
  }
  const orderAccount = order.cashierAccount ?? order.cashierUsername;
  if (orderAccount) {
    return orderAccount;
  }
  return "";
}

function normalizeOrderItem(item: Record<string, unknown>): OrderProductItem {
  return {
    id: Number(item.id ?? 0),
    productId: Number(item.productId ?? 0),
    productName: String(item.productName ?? ""),
    price: Number(item.price ?? 0),
    quantity: Number(item.quantity ?? 0),
    subtotalAmount: Number(item.subtotalAmount ?? 0)
  };
}

function normalizeMember(item: Record<string, unknown>): MemberItem {
  return {
    memberName: String(item.memberName ?? ""),
    phone: String(item.phone ?? ""),
    balance: Number(item.balance ?? 0),
    points: Number(item.points ?? 0)
  };
}

function payTypeText(type?: number) {
  if (type === 1) {
    return "现金";
  }
  if (type === 2) {
    return "微信";
  }
  if (type === 3) {
    return "支付宝";
  }
  if (type === 4) {
    return "会员余额";
  }
  return "未知";
}

function orderStatusText(status?: number) {
  if (status === 1) {
    return "已支付";
  }
  if (status === 2) {
    return "已退款";
  }
  return "未知";
}

function orderStatusTag(status?: number) {
  if (status === 1) {
    return "success";
  }
  if (status === 2) {
    return "warning";
  }
  return "info";
}

function formatDateTime(value?: string) {
  if (!value) {
    return "-";
  }
  return value.replace("T", " ").slice(0, 19);
}

function formatMoney(value: unknown) {
  const amount = Number(value);
  return Number.isFinite(amount) ? amount.toFixed(2) : "0.00";
}
</script>

<style scoped>
.order-layout {
  display: grid;
  gap: 18px;
}

.order-hero,
.order-panel,
.detail-card {
  padding: 22px;
  border-radius: 24px;
  background: var(--panel);
  box-shadow: var(--shadow-soft);
}

.order-hero {
  display: grid;
  gap: 18px;
}

.hero-copy,
.panel-head {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  align-items: flex-start;
}

.order-hero h3,
.order-panel h4,
.detail-card h4 {
  margin: 0;
}

.order-hero p,
.order-panel p {
  margin: 10px 0 0;
  color: var(--ink-soft);
  line-height: 1.7;
}

.hero-stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 14px;
}

.hero-card {
  padding: 16px 18px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.88);
  border: 1px solid rgba(13, 111, 97, 0.08);
}

.hero-card span,
.hero-card strong,
.hero-card small {
  display: block;
}

.hero-card strong {
  margin: 8px 0;
  font-size: 30px;
  color: var(--brand-deep);
}

.hero-card small {
  color: var(--ink-soft);
}

.panel-actions {
  display: grid;
  grid-template-columns: 220px 140px auto;
  gap: 12px;
  align-items: center;
}

.amount {
  color: var(--brand-deep);
}

.detail-layout {
  display: grid;
  gap: 16px;
}

.detail-card {
  box-shadow: none;
  border: 1px solid rgba(13, 111, 97, 0.08);
}

.detail-card__head {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.detail-card__head span,
.detail-card__head strong {
  display: block;
}

.detail-card__head span {
  color: var(--ink-soft);
}

.detail-card__head strong {
  margin-top: 6px;
  font-size: 20px;
}

.member-box {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 14px;
}

.member-box span {
  padding: 8px 12px;
  border-radius: 999px;
  background: rgba(13, 111, 97, 0.08);
  color: var(--brand-deep);
}

.empty-box {
  padding: 18px;
  border-radius: 18px;
  text-align: center;
  color: var(--ink-soft);
  background: rgba(255, 255, 255, 0.72);
}

@media (max-width: 960px) {
  .hero-copy,
  .panel-head {
    flex-direction: column;
  }

  .panel-actions {
    width: 100%;
    grid-template-columns: 1fr;
  }
}
</style>
