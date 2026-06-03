<template>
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
        <button
          v-for="product in filteredProducts"
          :key="product.id"
          class="product-card"
          type="button"
          @click="addToCart(product)"
        >
          <strong>{{ product.productName }}</strong>
          <span>条码 {{ product.barcode }}</span>
          <div class="product-card__meta">
            <small>库存 {{ product.stock }}</small>
            <b>¥ {{ product.price }}</b>
          </div>
        </button>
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
        <el-form-item label="支付方式">
          <el-segmented v-model="payType" :options="payTypeOptions" block />
        </el-form-item>
      </el-form>

      <div class="cart-list">
        <div v-if="cartItems.length === 0" class="empty">还没有加入商品。</div>
        <div v-for="item in cartItems" :key="item.id" class="cart-item">
          <div>
            <strong>{{ item.productName }}</strong>
            <span>¥ {{ item.price }} / 件</span>
          </div>
          <div class="cart-item__actions">
            <el-input-number v-model="item.quantity" :min="1" :max="Math.max(item.stock, 1)" />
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
          <span>优惠金额</span>
          <el-input-number v-model="discountAmount" :min="0" :step="1" :precision="2" />
        </div>
        <div class="settlement__line settlement__line--highlight">
          <span>应收金额</span>
          <strong>¥ {{ payableAmount }}</strong>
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
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { ElMessage } from "element-plus";
import { createOrder, fetchCategories, fetchMembers, fetchProducts } from "../api/cloudpos";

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
}

interface MemberItem {
  id: number;
  memberName: string;
  phone: string;
}

interface CartItem extends ProductItem {
  quantity: number;
}

const categories = ref<CategoryItem[]>([]);
const products = ref<ProductItem[]>([]);
const members = ref<MemberItem[]>([]);
const cartItems = ref<CartItem[]>([]);
const keyword = ref("");
const selectedCategory = ref<number | "all">("all");
const selectedMemberId = ref<number | null>(null);
const payType = ref(2);
const discountAmount = ref(0);
const submitting = ref(false);
const lastOrder = ref<any>(null);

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

const filteredProducts = computed(() =>
  products.value.filter((item) => {
    const matchCategory = selectedCategory.value === "all" || item.categoryId === selectedCategory.value;
    const content = `${item.productName}${item.barcode}`.toLowerCase();
    const matchKeyword = !keyword.value || content.includes(keyword.value.toLowerCase());
    return matchCategory && matchKeyword;
  })
);

const totalAmount = computed(() =>
  cartItems.value.reduce((sum, item) => sum + Number(item.price) * item.quantity, 0).toFixed(2)
);

const payableAmount = computed(() => Math.max(Number(totalAmount.value) - Number(discountAmount.value || 0), 0).toFixed(2));

onMounted(async () => {
  try {
    const [categoryData, productData, memberData] = await Promise.all([
      fetchCategories(),
      fetchProducts({ status: 1 }),
      fetchMembers({ status: 1 })
    ]);
    categories.value = categoryData;
    products.value = productData.map((item: any) => ({
      ...item,
      price: Number(item.price),
      stock: Number(item.stock)
    }));
    members.value = memberData;
  } catch {
    categories.value = [
      { id: 1, categoryName: "饮品" },
      { id: 2, categoryName: "零食" }
    ];
    products.value = [
      { id: 1, categoryId: 1, productName: "美式咖啡", barcode: "690100000001", price: 18, stock: 100 },
      { id: 2, categoryId: 2, productName: "海盐薯片", barcode: "690100000002", price: 12, stock: 200 }
    ];
    members.value = [{ id: 1, memberName: "李会员", phone: "13700000001" }];
    ElMessage.warning("POS 页面当前使用演示数据，后端未连通时也可继续走流程。");
  }
});

function addToCart(product: ProductItem) {
  const existing = cartItems.value.find((item) => item.id === product.id);
  if (existing) {
    if (existing.quantity < existing.stock) {
      existing.quantity += 1;
    }
    return;
  }
  cartItems.value.push({ ...product, quantity: 1 });
}

function clearCart() {
  cartItems.value = [];
  discountAmount.value = 0;
}

function lineAmount(item: CartItem) {
  return (Number(item.price) * item.quantity).toFixed(2);
}

async function submitOrder() {
  submitting.value = true;
  try {
    const payload = {
      memberId: selectedMemberId.value,
      payType: payType.value,
      discountAmount: Number(discountAmount.value || 0),
      items: cartItems.value.map((item) => ({
        productId: item.id,
        quantity: item.quantity
      }))
    };
    lastOrder.value = await createOrder(payload);
    ElMessage.success("订单已创建。");
    clearCart();
  } catch {
    lastOrder.value = {
      order: {
        orderNo: `MOCK${Date.now()}`,
        payAmount: payableAmount.value
      }
    };
    ElMessage.success("后端未连通，已生成一笔演示订单。");
    clearCart();
  } finally {
    submitting.value = false;
  }
}
</script>

<style scoped>
.pos-layout {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr;
  gap: 18px;
}

.pos-panel {
  padding: 22px;
  border-radius: 24px;
  background: var(--panel);
  box-shadow: var(--shadow-soft);
}

.panel-head {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: flex-start;
  margin-bottom: 18px;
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
  cursor: pointer;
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
}

.checkout-form {
  margin-top: 12px;
}

.settlement {
  display: grid;
  gap: 14px;
  margin-top: 20px;
  padding-top: 18px;
  border-top: 1px solid var(--line-soft);
}

.settlement__line {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: center;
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
  .pos-layout {
    grid-template-columns: 1fr;
  }
}
</style>
