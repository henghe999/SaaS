<template>
  <div class="tenant-layout">
    <section class="tenant-hero">
      <div class="hero-copy">
        <div>
          <h3>租户审核</h3>
          <p>超级管理员负责入驻审核、状态冻结恢复和套餐到期关注，确保租户生命周期与文档要求一致。</p>
        </div>
        <div class="hero-actions">
          <el-button type="primary" native-type="button" @click="openCreateDialog">新增租户</el-button>
          <el-button plain native-type="button" @click="loadData">刷新租户数据</el-button>
        </div>
      </div>
      <div class="hero-stats">
        <article class="hero-card">
          <span>租户总数</span>
          <strong>{{ tenants.length }}</strong>
          <small>平台已录入租户</small>
        </article>
        <article class="hero-card">
          <span>待审核</span>
          <strong>{{ pendingCount }}</strong>
          <small>需要人工审核通过</small>
        </article>
        <article class="hero-card">
          <span>正常租户</span>
          <strong>{{ activeCount }}</strong>
          <small>当前可正常经营</small>
        </article>
        <article class="hero-card">
          <span>冻结租户</span>
          <strong>{{ frozenCount }}</strong>
          <small>被暂停运营或待处理</small>
        </article>
      </div>
    </section>

    <section class="tenant-panel">
      <div class="panel-head">
        <div>
          <h4>租户列表</h4>
          <p>可按租户名、联系人或状态检索，并直接执行审核、冻结、恢复操作。</p>
        </div>
        <div class="panel-actions">
          <el-input v-model="keyword" clearable placeholder="搜索租户名 / 联系人" @keyup.enter="loadData" />
          <el-select v-model="statusFilter">
            <el-option label="全部状态" value="all" />
            <el-option label="待审核" :value="0" />
            <el-option label="正常" :value="1" />
            <el-option label="冻结" :value="2" />
          </el-select>
          <el-button type="primary" plain native-type="button" @click="loadData">查询</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="tenants" stripe row-key="id">
        <el-table-column prop="id" label="租户 ID" width="100" />
        <el-table-column prop="tenantName" label="租户名称" min-width="180" />
        <el-table-column label="联系人" min-width="180">
          <template #default="{ row }">
            <div class="stacked">
              <strong>{{ row.contactName }}</strong>
              <span>{{ row.contactPhone }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="套餐" min-width="180">
          <template #default="{ row }">
            <div class="stacked">
              <strong>{{ subscriptionLabel(row.id) }}</strong>
              <span>{{ subscriptionExpireText(row.id) }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="tenantStatusTag(row.status)">{{ tenantStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="到期时间" min-width="180">
          <template #default="{ row }">{{ formatDateTime(row.expireTime) }}</template>
        </el-table-column>
        <el-table-column label="审核信息" min-width="220">
          <template #default="{ row }">
            <div class="stacked">
              <strong>{{ row.auditRemark || "暂无备注" }}</strong>
              <span>{{ formatDateTime(row.auditTime) }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" text type="primary" native-type="button" @click.stop="openAuditDialog(row, 1)">通过</el-button>
            <el-button v-if="row.status !== 2" text native-type="button" @click.stop="openAuditDialog(row, 2)">冻结</el-button>
            <el-button v-if="row.status === 2" text type="primary" native-type="button" @click.stop="openAuditDialog(row, 1)">恢复</el-button>
            <el-button text native-type="button" @click.stop="openAuditDialog(row)">备注审核</el-button>
            <el-button v-if="row.status === 2" text type="danger" native-type="button" @click.stop="handleDeleteTenant(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog v-model="createDialogVisible" title="新增租户" width="640px" destroy-on-close @closed="resetCreateDialog">
      <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-position="top">
        <div class="form-grid">
          <el-form-item label="租户名称" prop="tenantName">
            <el-input v-model="createForm.tenantName" placeholder="例如：朝阳便利店" />
          </el-form-item>
          <el-form-item label="平台套餐" prop="packageDefinitionId">
            <el-select v-model="createForm.packageDefinitionId" placeholder="选择已有套餐">
              <el-option
                v-for="item in enabledPackages"
                :key="item.id"
                :label="`${item.packageName} / ¥${formatMoney(item.packagePrice)}`"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
        </div>
        <div class="form-grid">
          <el-form-item label="联系人" prop="contactName">
            <el-input v-model="createForm.contactName" placeholder="店长或负责人姓名" />
          </el-form-item>
          <el-form-item label="联系电话" prop="contactPhone">
            <el-input
              v-model="createForm.contactPhone"
              maxlength="11"
              inputmode="numeric"
              placeholder="请输入 11 位数字手机号"
              @input="updateCreatePhone"
            />
          </el-form-item>
        </div>
        <div class="form-grid">
          <el-form-item label="初始状态" prop="status">
            <el-select v-model="createForm.status">
              <el-option label="待审核" :value="0" />
              <el-option label="正常" :value="1" />
              <el-option label="冻结" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item label="到期时间" prop="expireTime">
            <el-date-picker
              v-model="createForm.expireTime"
              type="datetime"
              value-format="YYYY-MM-DDTHH:mm:ss"
              placeholder="选择套餐到期时间"
            />
          </el-form-item>
        </div>
        <el-form-item label="地址">
          <el-input v-model="createForm.address" placeholder="可选，门店经营地址" />
        </el-form-item>
        <div class="form-grid">
          <el-form-item label="默认管理员账号">
            <el-input v-model="createForm.adminUsername" placeholder="默认 merchant_admin" />
          </el-form-item>
          <el-form-item label="默认管理员密码">
            <el-input v-model="createForm.adminPassword" show-password placeholder="默认 Admin@123456" />
          </el-form-item>
        </div>
        <el-form-item label="审核/运营备注">
          <el-input
            v-model="createForm.auditRemark"
            type="textarea"
            :rows="3"
            placeholder="可填写开户来源、商务备注或审核说明"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button native-type="button" @click="closeCreateDialog">取消</el-button>
        <el-button type="primary" native-type="button" :loading="creatingTenant" @click="submitCreateTenant">创建租户</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="dialogVisible" title="租户审核" width="560px" destroy-on-close @closed="resetAuditDialog">
      <el-form ref="formRef" :model="auditForm" :rules="rules" label-position="top">
        <el-form-item label="目标状态" prop="status">
          <el-select v-model="auditForm.status">
            <el-option label="待审核" :value="0" />
            <el-option label="审核通过" :value="1" />
            <el-option label="冻结" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="审核备注">
          <el-input
            v-model="auditForm.auditRemark"
            type="textarea"
            :rows="4"
            placeholder="输入审核结论、冻结原因或运营备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button native-type="button" @click="closeAuditDialog">取消</el-button>
        <el-button type="primary" native-type="button" :loading="saving" @click="submitAudit">提交审核</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import type { FormInstance, FormRules } from "element-plus";
import { auditTenant, createTenant, deleteTenant, fetchPackageDefinitions, fetchSubscriptions, fetchTenants } from "../api/cloudpos";
import { normalizePhoneInput, phoneRules } from "../utils/validators";

interface TenantItem {
  id: number;
  tenantName: string;
  contactName: string;
  contactPhone: string;
  address?: string;
  status: number;
  expireTime?: string;
  auditRemark?: string;
  auditTime?: string;
}

interface SubscriptionItem {
  tenantId: number;
  packageName: string;
  packageCode: string;
  subscriptionPrice: number;
  featureSummary?: string;
  status: number;
  expireTime?: string;
}

interface PackageItem {
  id: number;
  packageName: string;
  packagePrice: number;
  status: number;
}

interface TenantAuditFormState {
  status: number;
  auditRemark: string;
}

interface TenantCreateFormState {
  tenantName: string;
  contactName: string;
  contactPhone: string;
  address: string;
  status: number;
  expireTime: string;
  auditRemark: string;
  packageDefinitionId: number | null;
  adminUsername: string;
  adminPassword: string;
}

const loading = ref(false);
const saving = ref(false);
const creatingTenant = ref(false);
const keyword = ref("");
const statusFilter = ref<number | "all">("all");
const tenants = ref<TenantItem[]>([]);
const subscriptions = ref<SubscriptionItem[]>([]);
const packages = ref<PackageItem[]>([]);
const enabledPackages = computed(() => packages.value.filter((item) => item.status === 1));
const dialogVisible = ref(false);
const createDialogVisible = ref(false);
const currentTenantId = ref<number | null>(null);
const formRef = ref<FormInstance>();
const createFormRef = ref<FormInstance>();
const auditForm = ref<TenantAuditFormState>({
  status: 1,
  auditRemark: ""
});
const createForm = ref<TenantCreateFormState>(createTenantFormState());

const rules: FormRules<TenantAuditFormState> = {
  status: [{ required: true, message: "请选择审核结果", trigger: "change" }]
};

const createRules: FormRules<TenantCreateFormState> = {
  tenantName: [{ required: true, message: "请输入租户名称", trigger: "blur" }],
  contactName: [{ required: true, message: "请输入联系人", trigger: "blur" }],
  contactPhone: phoneRules,
  status: [{ required: true, message: "请选择初始状态", trigger: "change" }],
  expireTime: [{ required: true, message: "请选择到期时间", trigger: "change" }],
  packageDefinitionId: [{ required: true, message: "请选择平台套餐", trigger: "change" }]
};

const subscriptionMap = computed(() => {
  const map = new Map<number, SubscriptionItem>();
  subscriptions.value.forEach((item) => {
    map.set(item.tenantId, item);
  });
  return map;
});

const pendingCount = computed(() => tenants.value.filter((item) => item.status === 0).length);
const activeCount = computed(() => tenants.value.filter((item) => item.status === 1).length);
const frozenCount = computed(() => tenants.value.filter((item) => item.status === 2).length);

onMounted(() => {
  void loadData();
});

async function loadData() {
  loading.value = true;
  try {
    const [tenantData, subscriptionData, packageData] = await Promise.all([
      fetchTenants({
        keyword: keyword.value || undefined,
        status: statusFilter.value === "all" ? undefined : statusFilter.value
      }),
      fetchSubscriptions(),
      fetchPackageDefinitions()
    ]);
    tenants.value = Array.isArray(tenantData)
      ? tenantData.map((item: Record<string, unknown>) => ({
          id: Number(item.id ?? 0),
          tenantName: String(item.tenantName ?? ""),
          contactName: String(item.contactName ?? ""),
          contactPhone: String(item.contactPhone ?? ""),
          address: item.address ? String(item.address) : "",
          status: Number(item.status ?? 0),
          expireTime: item.expireTime ? String(item.expireTime) : "",
          auditRemark: item.auditRemark ? String(item.auditRemark) : "",
          auditTime: item.auditTime ? String(item.auditTime) : ""
        }))
      : [];
    subscriptions.value = Array.isArray(subscriptionData)
      ? subscriptionData.map((item: Record<string, unknown>) => ({
          tenantId: Number(item.tenantId ?? 0),
          packageName: String(item.packageName ?? ""),
          packageCode: String(item.packageCode ?? ""),
          subscriptionPrice: Number(item.subscriptionPrice ?? 0),
          featureSummary: item.featureSummary ? String(item.featureSummary) : "",
          status: Number(item.status ?? 0),
          expireTime: item.expireTime ? String(item.expireTime) : ""
        }))
      : [];
    packages.value = Array.isArray(packageData)
      ? packageData.map((item: Record<string, unknown>) => ({
          id: Number(item.id ?? 0),
          packageName: String(item.packageName ?? ""),
          packagePrice: Number(item.packagePrice ?? 0),
          status: Number(item.status ?? 0)
        }))
      : [];
  } catch {
    ElMessage.error("租户数据加载失败，请确认平台端服务可用。");
  } finally {
    loading.value = false;
  }
}

function openAuditDialog(item: TenantItem, targetStatus?: number) {
  currentTenantId.value = item.id;
  auditForm.value = {
    status: targetStatus ?? item.status,
    auditRemark: item.auditRemark ?? ""
  };
  dialogVisible.value = true;
}

function openCreateDialog() {
  createForm.value = createTenantFormState();
  createDialogVisible.value = true;
}

function updateCreatePhone(value: string) {
  createForm.value.contactPhone = normalizePhoneInput(value);
}

function closeCreateDialog() {
  createDialogVisible.value = false;
}

function resetCreateDialog() {
  if (!creatingTenant.value) {
    createForm.value = createTenantFormState();
  }
}

async function submitCreateTenant() {
  if (creatingTenant.value) {
    return;
  }
  const currentForm = createFormRef.value;
  if (!currentForm) {
    return;
  }
  const valid = await currentForm.validate().catch(() => false);
  if (!valid) {
    return;
  }

  creatingTenant.value = true;
  try {
    await createTenant({ ...createForm.value });
    ElMessage.success("租户已创建，并已初始化套餐和默认管理员账号。");
    await loadData();
    closeCreateDialog();
  } catch (error) {
    ElMessage.error(error instanceof Error && error.message ? error.message : "租户创建失败，请检查套餐和账号配置。");
  } finally {
    creatingTenant.value = false;
  }
}

function closeAuditDialog() {
  dialogVisible.value = false;
}

function resetAuditDialog() {
  if (saving.value) {
    return;
  }
  currentTenantId.value = null;
  auditForm.value = {
    status: 1,
    auditRemark: ""
  };
}

async function submitAudit() {
  if (saving.value) {
    return;
  }
  const currentForm = formRef.value;
  if (!currentForm || currentTenantId.value == null) {
    return;
  }
  const valid = await currentForm.validate().catch(() => false);
  if (!valid) {
    return;
  }

  saving.value = true;
  try {
    await auditTenant(currentTenantId.value, { ...auditForm.value });
    ElMessage.success("租户审核结果已提交。");
    await loadData();
    closeAuditDialog();
  } catch {
    ElMessage.error("租户审核失败，请检查权限或后端参数校验。");
  } finally {
    saving.value = false;
  }
}

async function handleDeleteTenant(item: TenantItem) {
  const confirmed = await ElMessageBox.confirm(
    `确认彻底删除租户“${item.tenantName}”吗？该操作会清空该租户的账号、商品、会员、订单、营销和交班数据，且无法恢复。`,
    "删除租户",
    {
      type: "warning",
      confirmButtonText: "确认删除",
      cancelButtonText: "取消"
    }
  ).then(() => true).catch(() => false);
  if (!confirmed) {
    return;
  }

  try {
    await deleteTenant(item.id);
    ElMessage.success("冻结租户已删除。");
    await loadData();
  } catch (error) {
    ElMessage.error(error instanceof Error && error.message ? error.message : "租户删除失败，请检查权限和后端状态。");
  }
}

function tenantStatusText(status: number) {
  if (status === 1) {
    return "正常";
  }
  if (status === 2) {
    return "冻结";
  }
  return "待审核";
}

function tenantStatusTag(status: number) {
  if (status === 1) {
    return "success";
  }
  if (status === 2) {
    return "danger";
  }
  return "warning";
}

function subscriptionLabel(tenantId: number) {
  const subscription = subscriptionMap.value.get(tenantId);
  if (!subscription) {
    return "未订阅套餐";
  }
  return `${subscription.packageName || "未命名套餐"} / ¥${formatMoney(subscription.subscriptionPrice)}`;
}

function subscriptionExpireText(tenantId: number) {
  const subscription = subscriptionMap.value.get(tenantId);
  if (!subscription?.expireTime) {
    return "暂无到期信息";
  }
  return `到期：${formatDateTime(subscription.expireTime)}`;
}

function formatDateTime(value?: string) {
  if (!value) {
    return "-";
  }
  return String(value).replace("T", " ").slice(0, 19);
}

function formatMoney(value: unknown) {
  const amount = Number(value);
  return Number.isFinite(amount) ? amount.toFixed(2) : "0.00";
}

function createTenantFormState(): TenantCreateFormState {
  return {
    tenantName: "",
    contactName: "",
    contactPhone: "",
    address: "",
    status: 1,
    expireTime: defaultDateTime(365),
    auditRemark: "",
    packageDefinitionId: enabledPackages.value[0]?.id ?? null,
    adminUsername: "merchant_admin",
    adminPassword: "Admin@123456"
  };
}

function defaultDateTime(daysToAdd: number) {
  const date = new Date();
  date.setDate(date.getDate() + daysToAdd);
  date.setSeconds(0, 0);
  return formatDateToInput(date);
}

function formatDateToInput(date: Date) {
  const year = date.getFullYear();
  const month = `${date.getMonth() + 1}`.padStart(2, "0");
  const day = `${date.getDate()}`.padStart(2, "0");
  const hours = `${date.getHours()}`.padStart(2, "0");
  const minutes = `${date.getMinutes()}`.padStart(2, "0");
  const seconds = `${date.getSeconds()}`.padStart(2, "0");
  return `${year}-${month}-${day}T${hours}:${minutes}:${seconds}`;
}
</script>

<style scoped>
.tenant-layout {
  display: grid;
  gap: 18px;
}

.tenant-hero,
.tenant-panel {
  padding: 22px;
  border-radius: 24px;
  background: var(--panel);
  box-shadow: var(--shadow-soft);
}

.tenant-hero {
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

.tenant-hero h3,
.tenant-panel h4 {
  margin: 0;
}

.tenant-hero p,
.tenant-panel p {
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

.panel-actions {
  display: grid;
  grid-template-columns: 1.2fr 160px auto;
  gap: 12px;
  align-items: center;
}

:deep(.el-table .cell .el-button + .el-button) {
  margin-left: 8px;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

@media (max-width: 1100px) {
  .hero-copy,
  .panel-head {
    flex-direction: column;
  }

  .panel-actions,
  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
