<template>
  <div class="product-layout">
    <section class="product-hero">
      <div class="hero-copy">
        <div>
          <h3>商品中心</h3>
          <p>统一维护商品分类、条码、售价、成本和库存，POS 收银台会实时读取这里的商品数据。</p>
        </div>
        <div class="hero-actions">
          <el-button type="primary" @click="openProductDialog()">新增商品</el-button>
          <el-button plain @click="loadData">刷新数据</el-button>
        </div>
      </div>
      <div class="hero-stats">
        <article class="hero-card">
          <span>商品总数</span>
          <strong>{{ products.length }}</strong>
          <small>启用中 {{ enabledProductCount }}</small>
        </article>
        <article class="hero-card">
          <span>分类数</span>
          <strong>{{ categories.length }}</strong>
          <small>启用中 {{ enabledCategoryCount }}</small>
        </article>
        <article class="hero-card">
          <span>低库存</span>
          <strong>{{ lowStockCount }}</strong>
          <small>库存不足 10 件</small>
        </article>
      </div>
    </section>

    <section class="product-grid">
      <section class="product-panel category-panel">
        <div class="panel-head">
          <div>
            <h4>商品分类</h4>
            <p>分类直接写入数据库，商品新增时必须选择一个有效分类。</p>
          </div>
          <el-button type="primary" plain @click="openCategoryDialog()">新增分类</el-button>
        </div>
        <el-table v-loading="loading" :data="categories" stripe row-key="id">
          <el-table-column prop="categoryName" label="分类名称" min-width="130" />
          <el-table-column prop="sortOrder" label="排序" width="80" />
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'">
                {{ row.status === 1 ? "启用" : "停用" }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="130" fixed="right">
            <template #default="{ row }">
              <el-button text @click="openCategoryDialog(row)">编辑</el-button>
              <el-button text type="danger" @click="handleDeleteCategory(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </section>

      <section class="product-panel">
        <div class="panel-head">
          <div>
            <h4>商品列表</h4>
            <p>支持按商品名、条码、状态和分类检索，避免把接口信息暴露给商户。</p>
          </div>
          <div class="panel-actions">
            <el-input v-model="filters.keyword" clearable placeholder="商品名 / 条码" @keyup.enter="loadProducts" />
            <el-select v-model="filters.status" placeholder="状态">
              <el-option label="全部状态" value="all" />
              <el-option label="启用" :value="1" />
              <el-option label="停用" :value="0" />
            </el-select>
            <el-select v-model="selectedCategoryId" placeholder="分类">
              <el-option label="全部分类" :value="0" />
              <el-option
                v-for="category in categories"
                :key="category.id"
                :label="category.categoryName"
                :value="category.id"
              />
            </el-select>
            <el-button type="primary" plain @click="loadProducts">查询</el-button>
          </div>
        </div>

        <el-table v-loading="loadingProducts" :data="filteredProducts" stripe row-key="id">
          <el-table-column prop="productName" label="商品名" min-width="170" />
          <el-table-column label="分类" min-width="130">
            <template #default="{ row }">{{ categoryName(row.categoryId) }}</template>
          </el-table-column>
          <el-table-column prop="barcode" label="条码" min-width="150" />
          <el-table-column label="售价" min-width="100">
            <template #default="{ row }">¥ {{ formatMoney(row.price) }}</template>
          </el-table-column>
          <el-table-column label="成本" min-width="100">
            <template #default="{ row }">¥ {{ formatMoney(row.costPrice) }}</template>
          </el-table-column>
          <el-table-column label="库存" min-width="110">
            <template #default="{ row }">
              <el-tag :type="row.stock < 10 ? 'warning' : 'success'">{{ row.stock }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="状态" min-width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'">
                {{ row.status === 1 ? "上架" : "下架" }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="170" fixed="right">
            <template #default="{ row }">
              <el-button text @click="openProductDialog(row)">编辑</el-button>
              <el-button text type="danger" @click="handleDeleteProduct(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </section>
    </section>

    <el-dialog v-model="categoryDialogVisible" :title="editingCategoryId ? '编辑分类' : '新增分类'" width="480px">
      <el-form ref="categoryFormRef" :model="categoryForm" :rules="categoryRules" label-position="top">
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="categoryForm.categoryName" placeholder="例如：饮品 / 零食 / 日用品" />
        </el-form-item>
        <div class="form-grid">
          <el-form-item label="排序" prop="sortOrder">
            <el-input-number v-model="categoryForm.sortOrder" :min="0" :step="1" />
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="categoryForm.status">
              <el-option label="启用" :value="1" />
              <el-option label="停用" :value="0" />
            </el-select>
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="categoryDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="savingCategory" @click="submitCategory">
          {{ editingCategoryId ? "保存修改" : "创建分类" }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="productDialogVisible" :title="editingProductId ? '编辑商品' : '新增商品'" width="680px">
      <el-form ref="productFormRef" :model="productForm" :rules="productRules" label-position="top">
        <div class="form-grid">
          <el-form-item label="商品名称" prop="productName">
            <el-input v-model="productForm.productName" placeholder="例如：美式咖啡" />
          </el-form-item>
          <el-form-item label="商品分类" prop="categoryId">
            <el-select v-model="productForm.categoryId" placeholder="选择分类">
              <el-option
                v-for="category in enabledCategories"
                :key="category.id"
                :label="category.categoryName"
                :value="category.id"
              />
            </el-select>
          </el-form-item>
        </div>
        <div class="form-grid">
          <el-form-item label="条码" prop="barcode">
            <el-input v-model="productForm.barcode" placeholder="扫码枪或手动录入条码" />
          </el-form-item>
          <el-form-item label="图片地址">
            <el-input v-model="productForm.imageUrl" placeholder="可选，商品图片 URL" />
          </el-form-item>
        </div>
        <div class="form-grid">
          <el-form-item label="售价" prop="price">
            <el-input-number v-model="productForm.price" :min="0" :step="1" :precision="2" />
          </el-form-item>
          <el-form-item label="成本价">
            <el-input-number v-model="productForm.costPrice" :min="0" :step="1" :precision="2" />
          </el-form-item>
        </div>
        <div class="form-grid">
          <el-form-item label="库存" prop="stock">
            <el-input-number v-model="productForm.stock" :min="0" :step="1" />
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="productForm.status">
              <el-option label="上架" :value="1" />
              <el-option label="下架" :value="0" />
            </el-select>
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="productDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="savingProduct" @click="submitProduct">
          {{ editingProductId ? "保存修改" : "创建商品" }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import type { FormInstance, FormRules } from "element-plus";
import {
  createCategory,
  createProduct,
  deleteCategory,
  deleteProduct,
  fetchCategories,
  fetchProducts,
  updateCategory,
  updateProduct
} from "../api/cloudpos";

interface CategoryItem {
  id: number;
  categoryName: string;
  sortOrder: number;
  status: number;
}

interface ProductItem {
  id: number;
  categoryId: number;
  productName: string;
  barcode: string;
  price: number;
  costPrice: number;
  stock: number;
  imageUrl: string;
  status: number;
}

interface CategoryFormState {
  categoryName: string;
  sortOrder: number;
  status: number;
}

interface ProductFormState {
  categoryId: number | null;
  productName: string;
  barcode: string;
  price: number;
  costPrice: number;
  stock: number;
  imageUrl: string;
  status: number;
}

const loading = ref(false);
const loadingProducts = ref(false);
const savingCategory = ref(false);
const savingProduct = ref(false);
const categories = ref<CategoryItem[]>([]);
const products = ref<ProductItem[]>([]);
const selectedCategoryId = ref(0);
const filters = ref<{ keyword: string; status: number | "all" }>({
  keyword: "",
  status: "all"
});
const categoryDialogVisible = ref(false);
const productDialogVisible = ref(false);
const editingCategoryId = ref<number | null>(null);
const editingProductId = ref<number | null>(null);
const categoryFormRef = ref<FormInstance>();
const productFormRef = ref<FormInstance>();
const categoryForm = ref<CategoryFormState>(createCategoryFormState());
const productForm = ref<ProductFormState>(createEmptyProductFormState());

const categoryRules: FormRules<CategoryFormState> = {
  categoryName: [{ required: true, message: "请输入分类名称", trigger: "blur" }],
  sortOrder: [{ required: true, message: "请输入排序值", trigger: "change" }],
  status: [{ required: true, message: "请选择状态", trigger: "change" }]
};

const productRules: FormRules<ProductFormState> = {
  productName: [{ required: true, message: "请输入商品名称", trigger: "blur" }],
  categoryId: [{ required: true, message: "请选择商品分类", trigger: "change" }],
  barcode: [{ required: true, message: "请输入条码", trigger: "blur" }],
  price: [{ required: true, message: "请输入售价", trigger: "change" }],
  stock: [{ required: true, message: "请输入库存", trigger: "change" }],
  status: [{ required: true, message: "请选择状态", trigger: "change" }]
};

const enabledCategories = computed(() => categories.value.filter((item) => item.status === 1));
const enabledCategoryCount = computed(() => enabledCategories.value.length);
const enabledProductCount = computed(() => products.value.filter((item) => item.status === 1).length);
const lowStockCount = computed(() => products.value.filter((item) => item.stock < 10).length);
const categoryMap = computed(() => {
  const map = new Map<number, string>();
  categories.value.forEach((item) => map.set(item.id, item.categoryName));
  return map;
});
const filteredProducts = computed(() =>
  products.value.filter((item) => selectedCategoryId.value === 0 || item.categoryId === selectedCategoryId.value)
);

onMounted(() => {
  void loadData();
});

async function loadData() {
  loading.value = true;
  try {
    await Promise.all([loadCategories(), loadProducts()]);
  } finally {
    loading.value = false;
  }
}

async function loadCategories() {
  try {
    const data = await fetchCategories();
    categories.value = Array.isArray(data)
      ? data.map((item: Record<string, unknown>) => ({
          id: Number(item.id ?? 0),
          categoryName: String(item.categoryName ?? ""),
          sortOrder: Number(item.sortOrder ?? 0),
          status: Number(item.status ?? 0)
        }))
      : [];
  } catch {
    categories.value = [];
    ElMessage.error("商品分类加载失败，请确认后端服务可用。");
  }
}

async function loadProducts() {
  loadingProducts.value = true;
  try {
    const data = await fetchProducts({
      keyword: filters.value.keyword || undefined,
      status: filters.value.status === "all" ? undefined : filters.value.status
    });
    products.value = Array.isArray(data)
      ? data.map((item: Record<string, unknown>) => ({
          id: Number(item.id ?? 0),
          categoryId: Number(item.categoryId ?? 0),
          productName: String(item.productName ?? ""),
          barcode: String(item.barcode ?? ""),
          price: Number(item.price ?? 0),
          costPrice: Number(item.costPrice ?? 0),
          stock: Number(item.stock ?? 0),
          imageUrl: String(item.imageUrl ?? ""),
          status: Number(item.status ?? 0)
        }))
      : [];
  } catch {
    products.value = [];
    ElMessage.error("商品列表加载失败，请确认后端服务可用。");
  } finally {
    loadingProducts.value = false;
  }
}

function openCategoryDialog(item?: CategoryItem) {
  editingCategoryId.value = item?.id ?? null;
  categoryForm.value = item
    ? {
        categoryName: item.categoryName,
        sortOrder: item.sortOrder,
        status: item.status
      }
    : createCategoryFormState();
  categoryDialogVisible.value = true;
}

function openProductDialog(item?: ProductItem) {
  if (!item && enabledCategories.value.length === 0) {
    ElMessage.warning("请先创建并启用至少一个商品分类。");
    return;
  }
  editingProductId.value = item?.id ?? null;
  productForm.value = item
    ? {
        categoryId: item.categoryId,
        productName: item.productName,
        barcode: item.barcode,
        price: Number(item.price ?? 0),
        costPrice: Number(item.costPrice ?? 0),
        stock: Number(item.stock ?? 0),
        imageUrl: item.imageUrl ?? "",
        status: item.status
      }
    : createProductFormState();
  productDialogVisible.value = true;
}

async function submitCategory() {
  const form = categoryFormRef.value;
  if (!form) {
    return;
  }
  const valid = await form.validate().catch(() => false);
  if (!valid) {
    return;
  }
  savingCategory.value = true;
  try {
    if (editingCategoryId.value) {
      await updateCategory(editingCategoryId.value, { ...categoryForm.value });
      ElMessage.success("分类已更新。");
    } else {
      await createCategory({ ...categoryForm.value });
      ElMessage.success("分类已创建。");
    }
    categoryDialogVisible.value = false;
    await loadCategories();
  } catch {
    ElMessage.error("分类保存失败，请检查名称是否重复或权限是否完整。");
  } finally {
    savingCategory.value = false;
  }
}

async function submitProduct() {
  const form = productFormRef.value;
  if (!form) {
    return;
  }
  const valid = await form.validate().catch(() => false);
  if (!valid || productForm.value.categoryId == null) {
    return;
  }
  savingProduct.value = true;
  const payload = {
    categoryId: productForm.value.categoryId,
    productName: productForm.value.productName,
    barcode: productForm.value.barcode,
    price: Number(productForm.value.price ?? 0),
    costPrice: Number(productForm.value.costPrice ?? 0),
    stock: Number(productForm.value.stock ?? 0),
    imageUrl: productForm.value.imageUrl,
    status: productForm.value.status
  };
  try {
    if (editingProductId.value) {
      await updateProduct(editingProductId.value, payload);
      ElMessage.success("商品已更新。");
    } else {
      await createProduct(payload);
      ElMessage.success("商品已创建。");
    }
    productDialogVisible.value = false;
    await loadProducts();
  } catch {
    ElMessage.error("商品保存失败，请检查条码唯一性、分类和权限配置。");
  } finally {
    savingProduct.value = false;
  }
}

async function handleDeleteCategory(item: CategoryItem) {
  const confirmed = await ElMessageBox.confirm(`确认删除分类“${item.categoryName}”？若分类下仍有商品，后端会拒绝删除。`, "删除分类", {
    type: "warning",
    confirmButtonText: "删除",
    cancelButtonText: "取消"
  }).then(() => true).catch(() => false);
  if (!confirmed) {
    return;
  }
  try {
    await deleteCategory(item.id);
    ElMessage.success("分类已删除。");
    await loadCategories();
  } catch {
    ElMessage.error("分类删除失败，请先迁移或删除该分类下的商品。");
  }
}

async function handleDeleteProduct(item: ProductItem) {
  const confirmed = await ElMessageBox.confirm(`确认删除商品“${item.productName}”？`, "删除商品", {
    type: "warning",
    confirmButtonText: "删除",
    cancelButtonText: "取消"
  }).then(() => true).catch(() => false);
  if (!confirmed) {
    return;
  }
  try {
    await deleteProduct(item.id);
    ElMessage.success("商品已删除。");
    await loadProducts();
  } catch {
    ElMessage.error("商品删除失败，请检查权限或后端状态。");
  }
}

function categoryName(categoryId: number) {
  return categoryMap.value.get(categoryId) ?? `分类 #${categoryId}`;
}

function formatMoney(value: unknown) {
  const amount = Number(value);
  return Number.isFinite(amount) ? amount.toFixed(2) : "0.00";
}

function createCategoryFormState(): CategoryFormState {
  return {
    categoryName: "",
    sortOrder: categories.value.length + 1,
    status: 1
  };
}

function createProductFormState(): ProductFormState {
  return {
    categoryId: enabledCategories.value[0]?.id ?? null,
    productName: "",
    barcode: "",
    price: 0,
    costPrice: 0,
    stock: 0,
    imageUrl: "",
    status: 1
  };
}

function createEmptyProductFormState(): ProductFormState {
  return {
    categoryId: null,
    productName: "",
    barcode: "",
    price: 0,
    costPrice: 0,
    stock: 0,
    imageUrl: "",
    status: 1
  };
}
</script>

<style scoped>
.product-layout {
  display: grid;
  gap: 18px;
}

.product-hero,
.product-panel {
  padding: 22px;
  border-radius: 24px;
  background: var(--panel);
  box-shadow: var(--shadow-soft);
}

.product-hero {
  display: grid;
  gap: 18px;
}

.hero-copy,
.hero-actions,
.panel-head {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  align-items: flex-start;
}

.product-hero h3,
.product-panel h4 {
  margin: 0;
}

.product-hero p,
.product-panel p {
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

.product-grid {
  display: grid;
  grid-template-columns: minmax(360px, 0.42fr) minmax(0, 1fr);
  gap: 18px;
  align-items: start;
}

.category-panel {
  position: sticky;
  top: 18px;
}

.panel-actions {
  display: grid;
  grid-template-columns: minmax(180px, 1fr) 130px 150px auto;
  gap: 12px;
  align-items: center;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

@media (max-width: 1180px) {
  .product-grid,
  .panel-actions,
  .form-grid {
    grid-template-columns: 1fr;
  }

  .category-panel {
    position: static;
  }

  .hero-copy,
  .panel-head {
    flex-direction: column;
  }
}
</style>
