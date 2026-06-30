<template>
  <div class="pos-page">
    <section class="pos-banner">
      <div>
        <h3>{{ auth.nickname || auth.username }} 的收银工作台</h3>
        <p>当前租户 {{ auth.tenantId }}。收银员负责扫码收银、会员识别、优惠核销和班次结算。</p>
      </div>
      <div class="banner-actions">
        <div class="shift-badge" :class="{ 'shift-badge--idle': !currentShift }">
          <strong>{{ currentShift ? "班次进行中" : "未开启班次" }}</strong>
          <span>{{ currentShift ? currentShift.shiftNo : "请先开启班次再进入标准交班流程" }}</span>
        </div>
        <el-button v-if="!currentShift" type="primary" plain :loading="openingShift" @click="handleOpenShift">
          开启班次
        </el-button>
        <el-button v-else plain @click="goShiftPage">查看交班</el-button>
      </div>
    </section>

    <div class="pos-layout">
      <section class="pos-panel pos-panel--menu">
        <div class="panel-head">
          <div>
            <h3>商品选择</h3>
            <p>支持按分类筛选和关键字检索，后续可继续接扫码枪输入。</p>
          </div>
          <el-input v-model="keyword" placeholder="输入商品名或条码" clearable />
        </div>
        <div class="category-tabs">
          <el-tag
            v-for="item in categoryTabs"
            :key="item.value"
            :effect="selectedCategory === item.value ? 'dark' : 'plain'"
            class="category-tag"
            @click="selectedCategory = item.value"
          >
            {{ item.label }}
          </el-tag>
        </div>
        <div class="product-grid">
          <article
            v-for="product in filteredProducts"
            :key="product.id"
            class="product-card"
          >
            <strong>{{ product.productName }}</strong>
            <span>条码 {{ product.barcode }}</span>
            <div class="product-card__meta">
              <small>库存 {{ product.stock }}</small>
              <b>¥ {{ Number(product.price).toFixed(2) }}</b>
            </div>
            <div class="sku-list">
              <button
                v-for="sku in enabledSkus(product)"
                :key="sku.id"
                type="button"
                class="sku-chip"
                :disabled="sku.stock <= 0"
                @click="addToCart(product, sku)"
              >
                <span>{{ sku.skuName }}</span>
                <small>¥ {{ sku.price.toFixed(2) }} / 库存 {{ sku.stock }}</small>
              </button>
            </div>
          </article>
        </div>
      </section>

      <section class="pos-panel pos-panel--cart">
        <div class="panel-head">
          <div>
            <h3>购物车</h3>
            <p>已接订单创建接口，可真实下发收银订单。</p>
          </div>
          <el-button text @click="clearCart">清空</el-button>
        </div>

      <el-form label-position="top" class="checkout-form">
        <el-form-item label="会员">
          <el-select v-model="selectedMemberId" clearable filterable placeholder="可选，用于会员折扣和积分">
            <el-option
              v-for="member in members"
              :key="member.id"
              :label="`${member.memberName} / ${member.phone}`"
              :value="member.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item v-if="selectedMember" label="可用优惠券">
          <el-select
            v-model="selectedCouponId"
            clearable
            filterable
            placeholder="可选，满足门槛时由后端核算"
          >
            <el-option
              v-for="coupon in eligibleCoupons"
              :key="coupon.couponId"
              :label="`${coupon.templateName} / 满${coupon.thresholdAmount}减${coupon.discountAmount}`"
              :value="coupon.couponId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="支付方式">
          <el-segmented v-model="payType" :options="payTypeOptions" block />
        </el-form-item>
      </el-form>

      <div v-if="selectedMember" class="member-tip">
        <span>当前会员：{{ selectedMember.memberName }}</span>
        <span>余额 ¥ {{ selectedMember.balance.toFixed(2) }}</span>
        <span>积分 {{ selectedMember.points }}</span>
      </div>

      <div class="cart-list">
        <div v-if="cartItems.length === 0" class="empty">还没有加入商品。</div>
        <div v-for="item in cartItems" :key="item.cartKey" class="cart-item">
          <div>
            <strong>{{ item.productName }}</strong>
            <span>{{ item.skuName }} · ¥ {{ item.price }} / 件</span>
          </div>
          <div class="cart-item__actions">
            <el-input-number
              :model-value="item.quantity"
              :min="0"
              :max="Math.max(item.stock, 0)"
              @update:model-value="updateCartQuantity(item, $event)"
            />
            <b>¥ {{ lineAmount(item) }}</b>
          </div>
        </div>
      </div>

      <div class="settlement">
        <div class="settlement__line">
          <span>商品总额</span>
          <strong>¥ {{ totalAmount }}</strong>
        </div>
        <div class="settlement__line">
          <span>手工优惠</span>
          <el-input-number v-model="discountAmount" :min="0" :step="1" :precision="2" />
        </div>
        <div v-if="previewSummary" class="preview-card">
          <div class="preview-card__head">
            <strong>优惠试算</strong>
            <span>{{ previewSummary.bestAutoDiscountLabel }}</span>
          </div>
          <div class="preview-grid">
            <div>
              <span>会员优惠</span>
              <b>¥ {{ previewSummary.memberDiscountAmount.toFixed(2) }}</b>
            </div>
            <div>
              <span>促销优惠</span>
              <b>¥ {{ previewSummary.promotionDiscountAmount.toFixed(2) }}</b>
            </div>
            <div>
              <span>自动择优</span>
              <b>¥ {{ previewSummary.bestAutoDiscountAmount.toFixed(2) }}</b>
            </div>
            <div>
              <span>优惠券</span>
              <b>¥ {{ previewSummary.couponDiscountAmount.toFixed(2) }}</b>
            </div>
            <div>
              <span>手工优惠</span>
              <b>¥ {{ previewSummary.manualDiscountAmount.toFixed(2) }}</b>
            </div>
            <div>
              <span>预计积分</span>
              <b>{{ previewSummary.estimatedRewardPoints }}</b>
            </div>
          </div>
        </div>
        <div class="settlement__line settlement__line--highlight">
          <span>应收金额</span>
          <strong>¥ {{ payableAmountText }}</strong>
        </div>
        <el-button type="primary" size="large" :loading="submitting" :disabled="cartItems.length === 0" @click="submitOrder">
          提交订单
        </el-button>
      </div>

        <div v-if="lastOrder" class="order-result">
          <h4>最近一单</h4>
          <p>订单号：{{ lastOrder.order.orderNo }}</p>
          <p>实付金额：¥ {{ lastOrder.order.payAmount }}</p>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from "vue";
import { ElMessage } from "element-plus";
import { useRouter } from "vue-router";
import {
  createOrder,
  fetchCategories,
  fetchCurrentShift,
  fetchMemberCoupons,
  fetchMembers,
  fetchProducts,
  openShift,
  previewOrder
} from "../api/cloudpos";
import { useAuthStore } from "../stores/auth";

interface CategoryItem {
  id: number;
  categoryName: string;
}

interface ProductItem {
  id: number;
  categoryId: number;
  productName: string;
  barcode: string;
  price: number;
  stock: number;
  skus: ProductSkuItem[];
}

interface ProductSkuItem {
  id: number;
  skuCode: string;
  skuName: string;
  price: number;
  stock: number;
  status: number;
}

interface MemberItem {
  id: number;
  memberName: string;
  phone: string;
  balance: number;
  points: number;
}

interface CouponItem {
  couponId: number;
  templateName: string;
  thresholdAmount: number;
  discountAmount: number;
}

interface CartItem {
  cartKey: string;
  id: number;
  categoryId: number;
  productName: string;
  barcode: string;
  skuId: number;
  skuCode: string;
  skuName: string;
  price: number;
  stock: number;
  quantity: number;
}

interface OrderPreviewSummary {
  totalAmount: number;
  memberDiscountAmount: number;
  promotionDiscountAmount: number;
  bestAutoDiscountAmount: number;
  bestAutoDiscountLabel: string;
  couponDiscountAmount: number;
  manualDiscountAmount: number;
  totalDiscountAmount: number;
  payableAmount: number;
  estimatedRewardPoints: number;
}

interface ShiftItem {
  id: number;
  shiftNo: string;
  status: number;
}

const router = useRouter();
const auth = useAuthStore();
const categories = ref<CategoryItem[]>([]);
const products = ref<ProductItem[]>([]);
const members = ref<MemberItem[]>([]);
const coupons = ref<CouponItem[]>([]);
const cartItems = ref<CartItem[]>([]);
const keyword = ref("");
const selectedCategory = ref<number | "all">("all");
const selectedMemberId = ref<number | null>(null);
const selectedCouponId = ref<number | null>(null);
const payType = ref(2);
const discountAmount = ref(0);
const submitting = ref(false);
const lastOrder = ref<any>(null);
const previewSummary = ref<OrderPreviewSummary | null>(null);
const previewLoading = ref(false);
const currentShift = ref<ShiftItem | null>(null);
const openingShift = ref(false);

const payTypeOptions = [
  { label: "现金", value: 1 },
  { label: "微信", value: 2 },
  { label: "支付宝", value: 3 },
  { label: "会员余额", value: 4 }
];

const categoryTabs = computed(() => [
  { label: "全部", value: "all" as const },
  ...categories.value.map((item) => ({ label: item.categoryName, value: item.id }))
]);

const selectedMember = computed(() => members.value.find((item) => item.id === selectedMemberId.value) ?? null);
const eligibleCoupons = computed(() => coupons.value.filter((item) => isCouponEligible(item)));

const filteredProducts = computed(() =>
  products.value.filter((item) => {
    const matchCategory = selectedCategory.value === "all" || item.categoryId === selectedCategory.value;
    const skuContent = item.skus.map((sku) => `${sku.skuCode}${sku.skuName}`).join("");
    const content = `${item.productName}${item.barcode}${skuContent}`.toLowerCase();
    const matchKeyword = !keyword.value || content.includes(keyword.value.toLowerCase());
    return matchCategory && matchKeyword;
  })
);

const totalAmount = computed(() =>
  cartItems.value.reduce((sum, item) => sum + Number(item.price) * item.quantity, 0).toFixed(2)
);

const payableAmountText = computed(() => {
  if (previewSummary.value) {
    return previewSummary.value.payableAmount.toFixed(2);
  }
  return Math.max(Number(totalAmount.value) - Number(discountAmount.value || 0), 0).toFixed(2);
});

onMounted(async () => {
  try {
    const [categoryData, productData, memberData] = await Promise.all([
      fetchCategories(),
      fetchProducts({ status: 1 }),
      fetchMembers({ status: 1 })
    ]);
    categories.value = categoryData;
    updateProducts(productData);
    updateMembers(memberData);
    await loadCurrentShift();
  } catch {
    categories.value = [];
    products.value = [];
    members.value = [];
    ElMessage.error("POS 数据加载失败，请确认后端服务、登录状态和租户信息。");
  }
});

watch(selectedMemberId, async (memberId) => {
  selectedCouponId.value = null;
  coupons.value = [];
  previewSummary.value = null;
  if (!memberId) {
    if (payType.value === 4) {
      payType.value = 2;
    }
    void refreshPreview();
    return;
  }
  try {
    const data = await fetchMemberCoupons(memberId, 1);
    coupons.value = normalizeCoupons(data);
    syncSelectedCouponEligibility();
  } catch {
    coupons.value = [];
    selectedCouponId.value = null;
  } finally {
    void refreshPreview();
  }
});

watch(payType, (value) => {
  if (value === 4 && !selectedMember.value) {
    ElMessage.warning("会员余额支付需要先选择会员。");
    payType.value = 2;
  }
});

watch(
  [cartItems, selectedCouponId, discountAmount],
  () => {
    syncSelectedCouponEligibility();
    void refreshPreview();
  },
  { deep: true }
);

function normalizeCoupons(data: any): CouponItem[] {
  return Array.isArray(data)
    ? data.map((item: any) => ({
        ...item,
        couponId: Number(item.couponId ?? 0),
        thresholdAmount: Number(item.thresholdAmount ?? 0),
        discountAmount: Number(item.discountAmount ?? 0)
      }))
    : [];
}

function isCouponEligible(coupon: CouponItem) {
  return Number(totalAmount.value) >= Number(coupon.thresholdAmount ?? 0);
}

function syncSelectedCouponEligibility() {
  if (!selectedCouponId.value) {
    return;
  }
  const stillEligible = eligibleCoupons.value.some((item) => item.couponId === selectedCouponId.value);
  if (!stillEligible) {
    selectedCouponId.value = null;
  }
}

function enabledSkus(product: ProductItem) {
  return product.skus.filter((sku) => sku.status === 1);
}

function addToCart(product: ProductItem, sku: ProductSkuItem) {
  if (sku.stock <= 0) {
    ElMessage.warning("该规格库存为 0，无法加入购物车。");
    return;
  }
  const existing = cartItems.value.find((item) => item.id === product.id && item.skuId === sku.id);
  if (existing) {
    if (existing.quantity < existing.stock) {
      existing.quantity += 1;
    }
    void refreshPreview();
    return;
  }
  cartItems.value.push({
    cartKey: `${product.id}-${sku.id}`,
    id: product.id,
    categoryId: product.categoryId,
    productName: product.productName,
    barcode: product.barcode,
    skuId: sku.id,
    skuCode: sku.skuCode,
    skuName: sku.skuName,
    price: sku.price,
    stock: sku.stock,
    quantity: 1
  });
  void refreshPreview();
}

function updateProducts(productData: any[]) {
  products.value = productData.map((item: any) => ({
    ...item,
    price: Number(item.price),
    stock: Number(item.stock),
    skus: normalizeProductSkus(item)
  }));
  syncCartStockLimits();
}

function normalizeProductSkus(item: any): ProductSkuItem[] {
  const skus = Array.isArray(item.skus) && item.skus.length > 0
    ? item.skus
    : [{
        id: item.id,
        skuCode: item.barcode,
        skuName: "默认规格",
        price: item.price,
        stock: item.stock,
        status: item.status
      }];
  return skus.map((sku: any) => ({
    id: Number(sku.id ?? 0),
    skuCode: String(sku.skuCode ?? item.barcode ?? ""),
    skuName: String(sku.skuName ?? "默认规格"),
    price: Number(sku.price ?? item.price ?? 0),
    stock: Number(sku.stock ?? 0),
    status: Number(sku.status ?? 1)
  }));
}

async function refreshProducts() {
  const productData = await fetchProducts({ status: 1 });
  updateProducts(productData);
}

function updateMembers(memberData: any[]) {
  members.value = memberData.map(normalizeMember);
}

async function refreshMembers() {
  const memberData = await fetchMembers({ status: 1 });
  updateMembers(memberData);
}

function normalizeMember(item: any): MemberItem {
  return {
    ...item,
    id: Number(item.id ?? 0),
    balance: Number(item.balance ?? 0),
    points: Number(item.points ?? 0)
  };
}

function upsertMember(memberData: any) {
  const member = normalizeMember(memberData);
  const index = members.value.findIndex((item) => item.id === member.id);
  if (index >= 0) {
    members.value.splice(index, 1, member);
  } else {
    members.value.unshift(member);
  }
}

function applyMemberCheckoutResult(memberId: number, orderResponse: any, paidByMemberBalance: boolean) {
  if (orderResponse?.member?.id) {
    upsertMember(orderResponse.member);
    return;
  }

  const member = members.value.find((item) => item.id === memberId);
  if (!member) {
    return;
  }
  const payAmount = Number(orderResponse?.order?.payAmount ?? 0);
  if (paidByMemberBalance) {
    member.balance = Math.max(member.balance - payAmount, 0);
  }
  member.points += Math.floor(payAmount);
}

function applySoldStock(items: Array<{ productId: number; skuId?: number; quantity: number }>) {
  items.forEach((item) => {
    const product = products.value.find((candidate) => candidate.id === item.productId);
    if (product) {
      const sku = product.skus.find((candidate) => candidate.id === item.skuId);
      if (sku) {
        sku.stock = Math.max(Number(sku.stock) - item.quantity, 0);
      }
      product.stock = product.skus
        .filter((candidate) => candidate.status === 1)
        .reduce((sum, candidate) => sum + Number(candidate.stock ?? 0), 0);
    }
  });
  syncCartStockLimits();
}

function syncCartStockLimits() {
  const syncedItems: CartItem[] = [];
  cartItems.value.forEach((item) => {
    const latestProduct = products.value.find((product) => product.id === item.id);
    if (!latestProduct) {
      return;
    }
    const latestSku = latestProduct.skus.find((sku) => sku.id === item.skuId);
    if (!latestSku) {
      return;
    }
    const stock = Math.max(Number(latestSku.stock ?? 0), 0);
    const quantity = Math.min(Math.max(Math.floor(Number(item.quantity ?? 0)), 0), stock);
    if (quantity > 0) {
      syncedItems.push({
        ...item,
        productName: latestProduct.productName,
        barcode: latestProduct.barcode,
        skuCode: latestSku.skuCode,
        skuName: latestSku.skuName,
        price: latestSku.price,
        stock,
        quantity
      });
    }
  });
  cartItems.value = syncedItems;
}

function updateCartQuantity(item: CartItem, value: number | undefined) {
  const quantity = Math.floor(Number(value ?? 0));
  if (!Number.isFinite(quantity) || quantity <= 0) {
    removeCartItem(item.id, item.skuId);
    return;
  }
  item.quantity = Math.min(quantity, Math.max(Number(item.stock ?? 0), 0));
  if (item.quantity <= 0) {
    removeCartItem(item.id, item.skuId);
  }
}

function removeCartItem(productId: number, skuId?: number) {
  cartItems.value = cartItems.value.filter((item) => item.id !== productId || (skuId != null && item.skuId !== skuId));
}

function clearCart() {
  cartItems.value = [];
  discountAmount.value = 0;
  selectedCouponId.value = null;
  previewSummary.value = null;
}

function lineAmount(item: CartItem) {
  return (Number(item.price) * item.quantity).toFixed(2);
}

async function submitOrder() {
  if (!currentShift.value) {
    ElMessage.warning("请先开启班次后再开始正式收银。");
    return;
  }
  submitting.value = true;
  try {
    syncSelectedCouponEligibility();
    const orderItems = cartItems.value
      .filter((item) => item.quantity > 0)
      .map((item) => ({
        productId: item.id,
        skuId: item.skuId,
        quantity: item.quantity
      }));
    if (orderItems.length === 0) {
      ElMessage.warning("购物车为空，请先选择商品。");
      return;
    }
    const payload = {
      memberId: selectedMemberId.value,
      couponId: selectedCouponId.value,
      payType: payType.value,
      discountAmount: Number(discountAmount.value || 0),
      items: orderItems
    };
    const checkoutMemberId = selectedMemberId.value;
    const checkoutPayType = payType.value;
    lastOrder.value = await createOrder(payload);
    applySoldStock(orderItems);
    if (checkoutMemberId) {
      applyMemberCheckoutResult(checkoutMemberId, lastOrder.value, checkoutPayType === 4);
    }
    ElMessage.success("订单已创建。");
    clearCart();
    void refreshProducts().catch(() => {
      ElMessage.warning("库存已按本单更新，后台校准库存失败，可稍后刷新商品列表。");
    });
    if (checkoutMemberId) {
      void refreshMembers().catch(() => {
        ElMessage.warning("会员余额已按本单更新，后台校准会员数据失败，可稍后刷新 POS。");
      });
    }
  } catch (error) {
    ElMessage.error(error instanceof Error && error.message
      ? error.message
      : "订单创建失败，请检查库存、权限和后端服务状态。");
  } finally {
    submitting.value = false;
  }
}

async function refreshPreview() {
  if (cartItems.value.length === 0) {
    previewSummary.value = null;
    return;
  }
  const previewItems = cartItems.value
    .filter((item) => item.quantity > 0)
    .map((item) => ({
      productId: item.id,
      skuId: item.skuId,
      quantity: item.quantity
    }));
  if (previewItems.length === 0) {
    previewSummary.value = null;
    return;
  }

  previewLoading.value = true;
  try {
    const data = await previewOrder({
      memberId: selectedMemberId.value,
      couponId: selectedCouponId.value,
      payType: payType.value,
      discountAmount: Number(discountAmount.value || 0),
      items: previewItems
    });
    previewSummary.value = {
      totalAmount: Number(data.totalAmount ?? 0),
      memberDiscountAmount: Number(data.memberDiscountAmount ?? 0),
      promotionDiscountAmount: Number(data.promotionDiscountAmount ?? 0),
      bestAutoDiscountAmount: Number(data.bestAutoDiscountAmount ?? 0),
      bestAutoDiscountLabel: data.bestAutoDiscountLabel ?? "无自动优惠",
      couponDiscountAmount: Number(data.couponDiscountAmount ?? 0),
      manualDiscountAmount: Number(data.manualDiscountAmount ?? 0),
      totalDiscountAmount: Number(data.totalDiscountAmount ?? 0),
      payableAmount: Number(data.payableAmount ?? 0),
      estimatedRewardPoints: Number(data.estimatedRewardPoints ?? 0)
    };
  } catch {
    previewSummary.value = null;
  } finally {
    previewLoading.value = false;
  }
}

async function loadCurrentShift() {
  try {
    const data = await fetchCurrentShift();
    currentShift.value = data
      ? {
          id: Number(data.id ?? 0),
          shiftNo: String(data.shiftNo ?? ""),
          status: Number(data.status ?? 0)
        }
      : null;
  } catch {
    currentShift.value = null;
  }
}

async function handleOpenShift() {
  openingShift.value = true;
  try {
    const data = await openShift();
    currentShift.value = {
      id: Number(data.id ?? 0),
      shiftNo: String(data.shiftNo ?? ""),
      status: Number(data.status ?? 0)
    };
    ElMessage.success("班次已开启，可以开始收银。");
  } catch {
    ElMessage.error("开启班次失败，请确认收银员权限与后端服务状态。");
  } finally {
    openingShift.value = false;
  }
}

function goShiftPage() {
  void router.push("/pos/shift");
}
</script>

<style scoped>
.pos-page {
  display: grid;
  gap: 18px;
}

.pos-banner {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  align-items: flex-start;
  padding: 22px;
  border-radius: 24px;
  background: var(--panel);
  box-shadow: var(--shadow-soft);
}

.pos-banner h3 {
  margin: 0;
}

.pos-banner p {
  margin: 10px 0 0;
  color: var(--ink-soft);
  line-height: 1.7;
}

.banner-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.shift-badge {
  min-width: 240px;
  padding: 14px 16px;
  border-radius: 18px;
  background: rgba(13, 111, 97, 0.1);
  color: var(--brand-deep);
}

.shift-badge--idle {
  background: rgba(197, 127, 44, 0.1);
  color: #9c5e12;
}

.shift-badge strong,
.shift-badge span {
  display: block;
}

.shift-badge span {
  margin-top: 6px;
}

.pos-panel {
  padding: 22px;
  border-radius: 24px;
  background: var(--panel);
  box-shadow: var(--shadow-soft);
}

.pos-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.55fr) minmax(340px, 0.95fr);
  gap: 18px;
  align-items: start;
}

.pos-panel--menu,
.pos-panel--cart {
  min-width: 0;
}

.pos-panel--cart {
  display: grid;
  align-content: start;
}

.panel-head {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: flex-start;
  margin-bottom: 18px;
}

.pos-panel--menu .panel-head :deep(.el-input) {
  width: min(280px, 100%);
  flex-shrink: 0;
}

.panel-head h3 {
  margin: 0;
}

.panel-head p {
  margin: 8px 0 0;
  color: var(--ink-soft);
}

.category-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 18px;
}

.category-tag {
  cursor: pointer;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 14px;
}

.product-card {
  padding: 18px;
  text-align: left;
  border: 1px solid var(--line-soft);
  border-radius: 20px;
  background: #fff;
  transition: transform 0.18s ease, box-shadow 0.18s ease;
}

.product-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-soft);
}

.product-card strong,
.product-card span,
.product-card small,
.product-card b {
  display: block;
}

.product-card span {
  margin-top: 8px;
  color: var(--ink-soft);
}

.product-card__meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 14px;
}

.sku-list {
  display: grid;
  gap: 8px;
  margin-top: 14px;
}

.sku-chip {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid rgba(13, 111, 97, 0.14);
  border-radius: 14px;
  background: rgba(13, 111, 97, 0.06);
  color: var(--brand-deep);
  text-align: left;
  cursor: pointer;
}

.sku-chip:disabled {
  cursor: not-allowed;
  opacity: 0.48;
}

.sku-chip span,
.sku-chip small {
  display: block;
}

.cart-list {
  display: grid;
  gap: 12px;
  margin: 18px 0;
}

.cart-item {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  padding: 14px 16px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.9);
  align-items: center;
}

.cart-item strong,
.cart-item span {
  display: block;
}

.cart-item span {
  margin-top: 6px;
  color: var(--ink-soft);
}

.cart-item__actions {
  display: flex;
  gap: 14px;
  align-items: center;
  justify-content: flex-end;
  flex-wrap: wrap;
}

.checkout-form {
  margin-top: 12px;
}

.checkout-form :deep(.el-form-item) {
  margin-bottom: 16px;
}

.checkout-form :deep(.el-select),
.checkout-form :deep(.el-segmented),
.settlement :deep(.el-input-number) {
  width: 100%;
}

.settlement {
  display: grid;
  gap: 14px;
  margin-top: 20px;
  padding-top: 18px;
  border-top: 1px solid var(--line-soft);
}

.preview-card {
  display: grid;
  gap: 12px;
  padding: 14px 16px;
  border-radius: 18px;
  background: rgba(13, 111, 97, 0.08);
}

.preview-card__head {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  color: var(--brand-deep);
}

.preview-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.preview-grid span,
.preview-grid b {
  display: block;
}

.preview-grid span {
  color: var(--ink-soft);
}

.member-tip {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 4px;
  padding: 12px 14px;
  border-radius: 14px;
  background: rgba(13, 111, 97, 0.08);
  color: var(--brand-deep);
}

.settlement__line {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: center;
}

.settlement__line :deep(.el-input-number) {
  max-width: 160px;
}

.settlement__line--highlight strong {
  font-size: 28px;
  color: var(--brand-deep);
}

.empty {
  padding: 18px;
  text-align: center;
  color: var(--ink-soft);
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.72);
}

.order-result {
  margin-top: 18px;
  padding: 16px;
  border-radius: 18px;
  background: rgba(13, 111, 97, 0.08);
  color: var(--brand-deep);
}

.order-result h4 {
  margin: 0 0 10px;
}

.order-result p {
  margin: 6px 0;
}

@media (max-width: 1100px) {
  .pos-banner {
    flex-direction: column;
  }

  .pos-layout {
    grid-template-columns: 1fr;
  }

  .preview-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 820px) {
  .panel-head,
  .settlement__line,
  .preview-card__head,
  .cart-item {
    flex-direction: column;
    align-items: stretch;
  }

  .pos-panel--menu .panel-head :deep(.el-input) {
    width: 100%;
  }

  .cart-item__actions {
    justify-content: space-between;
  }

  .settlement__line :deep(.el-input-number) {
    max-width: none;
  }
}
</style>
