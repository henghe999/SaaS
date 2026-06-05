<template>
  <div class="package-layout">
    <section class="package-hero">
      <div class="hero-copy">
        <div>
          <h3>套餐管理</h3>
          <p>维护平台套餐定义，并对照租户订阅使用情况，补齐超级管理员的套餐管理能力。</p>
        </div>
        <el-button type="primary" :disabled="loading" @click="openDialog()">新增套餐</el-button>
      </div>
      <div class="hero-stats">
        <article class="hero-card">
          <span>套餐数</span>
          <strong>{{ packages.length }}</strong>
          <small>平台可售套餐版本</small>
        </article>
        <article class="hero-card">
          <span>启用套餐</span>
          <strong>{{ enabledCount }}</strong>
          <small>当前允许租户订阅</small>
        </article>
        <article class="hero-card">
          <span>订阅租户</span>
          <strong>{{ subscriptions.length }}</strong>
          <small>套餐订阅记录总数</small>
        </article>
        <article class="hero-card">
          <span>均价</span>
          <strong>¥ {{ averagePrice }}</strong>
          <small>套餐价格平均水平</small>
        </article>
      </div>
    </section>

    <section class="package-grid">
      <section class="package-panel">
        <div class="panel-head">
          <div>
            <h4>套餐定义</h4>
            <p>配置套餐代码、价格、排序和功能模块，并支持启停状态维护。</p>
          </div>
          <el-button plain @click="loadData">刷新</el-button>
        </div>

        <el-table v-loading="loading" :data="packages" stripe row-key="id">
          <el-table-column prop="packageName" label="套餐名称" min-width="140" />
          <el-table-column prop="packageCode" label="套餐编码" min-width="140" />
          <el-table-column label="价格" width="120">
            <template #default="{ row }">¥ {{ row.packagePrice.toFixed(2) }}</template>
          </el-table-column>
          <el-table-column prop="sortOrder" label="排序" width="100" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'">
                {{ row.status === 1 ? "启用" : "停用" }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="套餐能力" min-width="260">
            <template #default="{ row }">
              <div class="feature-stack">
                <div class="feature-tags">
                  <el-tag v-for="code in row.featureCodes" :key="code" size="small" effect="plain">
                    {{ featureLabel(code) }}
                  </el-tag>
                </div>
                <small>{{ row.featureSummary }}</small>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button text @click="openDialog(row)">编辑</el-button>
              <el-button text @click="toggleStatus(row)">
                {{ row.status === 1 ? "停用" : "启用" }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </section>

      <section class="package-panel">
        <div class="panel-head">
          <div>
            <h4>租户订阅概览</h4>
            <p>帮助平台了解各套餐被哪些租户使用，为续费、升级和审核提供依据。</p>
          </div>
        </div>

        <el-table v-loading="loading" :data="subscriptions" stripe row-key="id">
          <el-table-column prop="tenantId" label="租户 ID" width="90" />
          <el-table-column label="订阅套餐" min-width="170">
            <template #default="{ row }">
              <div class="stacked">
                <strong>{{ row.packageName }}</strong>
                <span>{{ row.packageCode }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="订阅价格" width="120">
            <template #default="{ row }">¥ {{ row.subscriptionPrice.toFixed(2) }}</template>
          </el-table-column>
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'warning'">
                {{ row.status === 1 ? "生效中" : "待生效" }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="到期时间" min-width="180">
            <template #default="{ row }">{{ formatDateTime(row.expireTime) }}</template>
          </el-table-column>
        </el-table>
      </section>
    </section>

    <el-dialog v-model="dialogVisible" :title="editingPackageId ? '编辑套餐' : '新增套餐'" width="620px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <div class="form-grid">
          <el-form-item label="套餐名称" prop="packageName">
            <el-input v-model="form.packageName" placeholder="例如：专业版" />
          </el-form-item>
          <el-form-item label="套餐编码" prop="packageCode">
            <el-input v-model="form.packageCode" placeholder="例如：pro" />
          </el-form-item>
        </div>
        <div class="form-grid">
          <el-form-item label="套餐价格" prop="packagePrice">
            <el-input-number v-model="form.packagePrice" :min="0" :precision="2" :step="10" />
          </el-form-item>
          <el-form-item label="排序" prop="sortOrder">
            <el-input-number v-model="form.sortOrder" :min="0" :step="1" />
          </el-form-item>
        </div>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status">
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="套餐能力" prop="featureCodes">
          <el-checkbox-group v-model="form.featureCodes" class="feature-option-grid">
            <el-checkbox v-for="option in featureOptions" :key="option.code" :label="option.code">
              {{ option.label }}
            </el-checkbox>
          </el-checkbox-group>
          <div class="feature-tip">勾选后会同步影响商户端菜单显示和后端接口拦截。</div>
        </el-form-item>
        <el-form-item label="功能摘要">
          <div class="summary-preview">{{ featureSummaryText }}</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">
          {{ editingPackageId ? "保存修改" : "创建套餐" }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { ElMessage } from "element-plus";
import type { FormInstance, FormRules } from "element-plus";
import {
  createPackageDefinition,
  fetchPackageFeatureOptions,
  fetchPackageDefinitions,
  fetchSubscriptions,
  updatePackageDefinition
} from "../api/cloudpos";
import { PACKAGE_FEATURES, splitFeatureCodes } from "../constants/packageFeatures";

interface PackageItem {
  id: number;
  packageName: string;
  packageCode: string;
  packagePrice: number;
  featureCodes: string[];
  featureSummary: string;
  sortOrder: number;
  status: number;
}

interface PackageFeatureOption {
  code: string;
  label: string;
}

interface SubscriptionItem {
  id: number;
  tenantId: number;
  packageName: string;
  packageCode: string;
  subscriptionPrice: number;
  status: number;
  expireTime?: string;
}

interface PackageFormState {
  packageName: string;
  packageCode: string;
  packagePrice: number;
  featureCodes: string[];
  sortOrder: number;
  status: number;
}

const loading = ref(false);
const saving = ref(false);
const packages = ref<PackageItem[]>([]);
const subscriptions = ref<SubscriptionItem[]>([]);
const featureOptions = ref<PackageFeatureOption[]>([]);
const dialogVisible = ref(false);
const editingPackageId = ref<number | null>(null);
const formRef = ref<FormInstance>();
const form = ref<PackageFormState>(createFormState());

const rules: FormRules<PackageFormState> = {
  packageName: [{ required: true, message: "请输入套餐名称", trigger: "blur" }],
  packageCode: [{ required: true, message: "请输入套餐编码", trigger: "blur" }],
  packagePrice: [{ required: true, message: "请输入套餐价格", trigger: "change" }],
  featureCodes: [{ required: true, message: "请至少选择一个套餐能力", trigger: "change" }],
  sortOrder: [{ required: true, message: "请输入排序值", trigger: "change" }],
  status: [{ required: true, message: "请选择状态", trigger: "change" }]
};

const enabledCount = computed(() => packages.value.filter((item) => item.status === 1).length);
const featureSummaryText = computed(() => {
  if (form.value.featureCodes.length === 0) {
    return "请先选择套餐能力。";
  }
  return form.value.featureCodes.map((code) => featureLabel(code)).join("、");
});
const averagePrice = computed(() => {
  if (packages.value.length === 0) {
    return "0.00";
  }
  const total = packages.value.reduce((sum, item) => sum + item.packagePrice, 0);
  return (total / packages.value.length).toFixed(2);
});

onMounted(() => {
  void loadData();
});

async function loadData() {
  loading.value = true;
  try {
    const [packageData, subscriptionData, featureOptionData] = await Promise.all([
      fetchPackageDefinitions(),
      fetchSubscriptions(),
      fetchPackageFeatureOptions()
    ]);
    packages.value = Array.isArray(packageData)
      ? packageData.map((item: Record<string, unknown>) => ({
          id: Number(item.id ?? 0),
          packageName: String(item.packageName ?? ""),
          packageCode: String(item.packageCode ?? ""),
          packagePrice: Number(item.packagePrice ?? 0),
          featureCodes: splitFeatureCodes(item.featureCodes),
          featureSummary: String(item.featureSummary ?? ""),
          sortOrder: Number(item.sortOrder ?? 0),
          status: Number(item.status ?? 0)
        }))
      : [];
    subscriptions.value = Array.isArray(subscriptionData)
      ? subscriptionData.map((item: Record<string, unknown>) => ({
          id: Number(item.id ?? 0),
          tenantId: Number(item.tenantId ?? 0),
          packageName: String(item.packageName ?? ""),
          packageCode: String(item.packageCode ?? ""),
          subscriptionPrice: Number(item.subscriptionPrice ?? 0),
          status: Number(item.status ?? 0),
          expireTime: item.expireTime ? String(item.expireTime) : ""
        }))
      : [];
    featureOptions.value = Array.isArray(featureOptionData)
      ? featureOptionData.map((item: Record<string, unknown>) => ({
          code: String(item.code ?? ""),
          label: String(item.label ?? "")
        }))
      : [];
  } catch {
    ElMessage.error("套餐数据加载失败，请确认平台端服务可用。");
  } finally {
    loading.value = false;
  }
}

function openDialog(item?: PackageItem) {
  editingPackageId.value = item?.id ?? null;
  form.value = item
      ? {
        packageName: item.packageName,
        packageCode: item.packageCode,
        packagePrice: item.packagePrice,
        featureCodes: [...item.featureCodes],
        sortOrder: item.sortOrder,
        status: item.status
      }
    : createFormState();
  dialogVisible.value = true;
}

async function submitForm() {
  const currentForm = formRef.value;
  if (!currentForm) {
    return;
  }
  const valid = await currentForm.validate().catch(() => false);
  if (!valid) {
    return;
  }
  form.value.packageName = form.value.packageName.trim();
  form.value.packageCode = normalizePackageCode(form.value.packageCode);
  if (!validatePackageCode()) {
    return;
  }
  if (!validateSortOrder()) {
    return;
  }
  if (!validatePosFeaturePair()) {
    return;
  }

  saving.value = true;
  try {
    if (editingPackageId.value) {
      await updatePackageDefinition(editingPackageId.value, { ...form.value });
      ElMessage.success("套餐已更新。");
    } else {
      await createPackageDefinition({ ...form.value });
      ElMessage.success("套餐已创建。");
    }
    dialogVisible.value = false;
    editingPackageId.value = null;
    await loadData();
  } catch (error) {
    ElMessage.error(requestErrorMessage(error, "套餐保存失败，请检查编码唯一性与后端校验。"));
  } finally {
    saving.value = false;
  }
}

async function toggleStatus(item: PackageItem) {
  try {
    await updatePackageDefinition(item.id, {
      packageName: item.packageName,
      packageCode: item.packageCode,
      packagePrice: item.packagePrice,
      featureCodes: [...item.featureCodes],
      sortOrder: item.sortOrder,
      status: item.status === 1 ? 0 : 1
    });
    ElMessage.success(item.status === 1 ? "套餐已停用。" : "套餐已启用。");
    await loadData();
  } catch (error) {
    ElMessage.error(requestErrorMessage(error, "套餐状态更新失败。"));
  }
}

function createFormState(): PackageFormState {
  return {
    packageName: "",
    packageCode: "",
    packagePrice: 199,
    featureCodes: [],
    sortOrder: nextSortOrder(),
    status: 1
  };
}

function nextSortOrder() {
  if (packages.value.length === 0) {
    return 1;
  }
  return Math.max(...packages.value.map((item) => Number(item.sortOrder ?? 0))) + 1;
}

function validateSortOrder() {
  const duplicated = packages.value.some(
    (item) => item.sortOrder === form.value.sortOrder && item.id !== editingPackageId.value
  );
  if (duplicated) {
    ElMessage.warning("套餐排序不能与已有套餐重复，请选择一个新的排序值。");
    return false;
  }
  return true;
}

function validatePosFeaturePair() {
  const hasCheckout = form.value.featureCodes.includes(PACKAGE_FEATURES.posCheckout);
  const hasShift = form.value.featureCodes.includes(PACKAGE_FEATURES.posShift);
  if (hasCheckout !== hasShift) {
    ElMessage.warning("POS 收银和交班结算需要同时勾选或同时取消。");
    return false;
  }
  return true;
}

function validatePackageCode() {
  if (!form.value.packageCode) {
    ElMessage.warning("请输入套餐编码。");
    return false;
  }
  const duplicated = packages.value.some(
    (item) => normalizePackageCode(item.packageCode) === form.value.packageCode && item.id !== editingPackageId.value
  );
  if (duplicated) {
    ElMessage.warning("套餐编码不能与已有套餐重复。");
    return false;
  }
  return true;
}

function normalizePackageCode(value: string) {
  return value.trim().toLowerCase();
}

function requestErrorMessage(error: unknown, fallback: string) {
  if (error instanceof Error && error.message) {
    return error.message;
  }
  return fallback;
}

function featureLabel(code: string) {
  return featureOptions.value.find((item) => item.code === code)?.label ?? code;
}

function formatDateTime(value?: string) {
  return value ? value.replace("T", " ") : "-";
}
</script>

<style scoped>
.package-layout {
  display: grid;
  gap: 18px;
}

.package-hero,
.package-panel {
  padding: 22px;
  border-radius: 24px;
  background: var(--panel);
  box-shadow: var(--shadow-soft);
}

.package-hero {
  display: grid;
  gap: 18px;
}

.package-grid {
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
  gap: 18px;
}

.hero-copy,
.panel-head {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  align-items: flex-start;
}

.package-hero h3,
.package-panel h4 {
  margin: 0;
}

.package-hero p,
.package-panel p {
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
.hero-card small,
.stacked strong,
.stacked span {
  display: block;
}

.hero-card strong {
  margin: 8px 0;
  font-size: 30px;
  color: var(--brand-deep);
}

.hero-card small,
.stacked span {
  color: var(--ink-soft);
}

.feature-stack small,
.feature-tip {
  color: var(--ink-soft);
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

.feature-stack {
  display: grid;
  gap: 10px;
}

.feature-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.feature-option-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px 14px;
}

.feature-tip {
  margin-top: 10px;
  line-height: 1.6;
}

.summary-preview {
  min-height: 56px;
  padding: 12px 14px;
  border-radius: 16px;
  background: rgba(13, 111, 97, 0.08);
  color: var(--brand-deep);
  line-height: 1.7;
}

@media (max-width: 1100px) {
  .package-grid,
  .form-grid {
    grid-template-columns: 1fr;
  }

  .feature-option-grid {
    grid-template-columns: 1fr;
  }

  .hero-copy,
  .panel-head {
    flex-direction: column;
  }
}
</style>
