<template>
  <div class="tenant-layout">
    <section class="tenant-hero">
      <div class="hero-copy">
        <div>
          <h3>租户审核</h3>
          <p>超级管理员负责入驻审核、状态冻结恢复和套餐到期关注，确保租户生命周期与文档要求一致。</p>
        </div>
        <el-button plain @click="loadData">刷新租户数据</el-button>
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
          <el-button type="primary" plain @click="loadData">查询</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="tenants" stripe row-key="id">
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
            <el-button v-if="row.status === 0" text type="primary" @click="openAuditDialog(row, 1)">通过</el-button>
            <el-button v-if="row.status !== 2" text @click="openAuditDialog(row, 2)">冻结</el-button>
            <el-button v-if="row.status === 2" text type="primary" @click="openAuditDialog(row, 1)">恢复</el-button>
            <el-button text @click="openAuditDialog(row)">备注审核</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog v-model="dialogVisible" title="租户审核" width="560px">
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
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitAudit">提交审核</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { ElMessage } from "element-plus";
import type { FormInstance, FormRules } from "element-plus";
import { auditTenant, fetchSubscriptions, fetchTenants } from "../api/cloudpos";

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

interface TenantAuditFormState {
  status: number;
  auditRemark: string;
}

const loading = ref(false);
const saving = ref(false);
const keyword = ref("");
const statusFilter = ref<number | "all">("all");
const tenants = ref<TenantItem[]>([]);
const subscriptions = ref<SubscriptionItem[]>([]);
const dialogVisible = ref(false);
const currentTenantId = ref<number | null>(null);
const formRef = ref<FormInstance>();
const auditForm = ref<TenantAuditFormState>({
  status: 1,
  auditRemark: ""
});

const rules: FormRules<TenantAuditFormState> = {
  status: [{ required: true, message: "请选择审核结果", trigger: "change" }]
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
    const [tenantData, subscriptionData] = await Promise.all([
      fetchTenants({
        keyword: keyword.value || undefined,
        status: statusFilter.value === "all" ? undefined : statusFilter.value
      }),
      fetchSubscriptions()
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

async function submitAudit() {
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
    dialogVisible.value = false;
    currentTenantId.value = null;
    await loadData();
  } catch {
    ElMessage.error("租户审核失败，请检查权限或后端参数校验。");
  } finally {
    saving.value = false;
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
  return `${subscription.packageName} / ¥${subscription.subscriptionPrice.toFixed(2)}`;
}

function subscriptionExpireText(tenantId: number) {
  const subscription = subscriptionMap.value.get(tenantId);
  if (!subscription?.expireTime) {
    return "暂无到期信息";
  }
  return `到期：${formatDateTime(subscription.expireTime)}`;
}

function formatDateTime(value?: string) {
  return value ? value.replace("T", " ") : "-";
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

@media (max-width: 1100px) {
  .hero-copy,
  .panel-head {
    flex-direction: column;
  }

  .panel-actions {
    grid-template-columns: 1fr;
  }
}
</style>
