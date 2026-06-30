<template>
  <div class="member-layout">
    <section class="member-hero">
      <div class="hero-copy">
        <div>
          <h3>会员中心</h3>
          <p>维护会员档案、储值余额和积分状态。停用会员会从 POS 会员识别列表中移除，但保留历史订单和积分流水。</p>
        </div>
        <el-button type="primary" @click="openDialog()">新增会员</el-button>
      </div>
      <div class="hero-stats">
        <article class="hero-card">
          <span>会员数</span>
          <strong>{{ members.length }}</strong>
          <small>当前筛选范围内会员</small>
        </article>
        <article class="hero-card">
          <span>可用会员</span>
          <strong>{{ activeCount }}</strong>
          <small>可用于 POS 识别和余额支付</small>
        </article>
        <article class="hero-card">
          <span>储值余额</span>
          <strong>¥ {{ totalBalance.toFixed(2) }}</strong>
          <small>列表会员累计可用余额</small>
        </article>
        <article class="hero-card">
          <span>累计积分</span>
          <strong>{{ totalPoints }}</strong>
          <small>用于营销分层和发券筛选</small>
        </article>
      </div>
    </section>

    <section class="member-panel">
      <div class="panel-head">
        <div>
          <h4>会员档案</h4>
          <p>支持搜索、新增、编辑、充值和停用。停用等同业务删除，不会破坏历史交易追溯。</p>
        </div>
        <div class="panel-actions">
          <el-input v-model="keyword" clearable placeholder="搜索姓名 / 手机号" @keyup.enter="loadMembers" />
          <el-select v-model="statusFilter">
            <el-option label="全部状态" value="all" />
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
          <el-button plain @click="loadMembers">刷新</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="members" stripe row-key="id" class="aligned-table">
        <el-table-column prop="memberName" label="会员名" min-width="150" />
        <el-table-column prop="phone" label="手机号" min-width="150" />
        <el-table-column label="等级 ID" width="110" align="center">
          <template #default="{ row }">{{ row.levelId ?? "-" }}</template>
        </el-table-column>
        <el-table-column label="余额" min-width="120">
          <template #default="{ row }">¥ {{ Number(row.balance ?? 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="points" label="积分" min-width="110" align="center" />
        <el-table-column label="状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? "启用" : "停用" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" min-width="180">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="230" fixed="right" align="right">
          <template #default="{ row }">
            <div class="table-actions table-actions--right">
              <el-button text @click="openDialog(row)">编辑</el-button>
              <el-button text :disabled="row.status !== 1" @click="openRechargeDialog(row)">充值</el-button>
              <el-button text @click="toggleStatus(row)">
                {{ row.status === 1 ? "停用" : "启用" }}
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog v-model="dialogVisible" :title="editingMemberId ? '编辑会员' : '新增会员'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <div class="form-grid">
          <el-form-item label="会员姓名" prop="memberName">
            <el-input v-model="form.memberName" placeholder="例如：李会员" />
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input
              v-model="form.phone"
              maxlength="11"
              inputmode="numeric"
              placeholder="请输入 11 位数字手机号"
              @input="updateMemberPhone"
            />
          </el-form-item>
        </div>
        <div class="form-grid">
          <el-form-item label="等级 ID" prop="levelId">
            <el-input-number v-model="form.levelId" :min="1" :step="1" :precision="0" placeholder="可为空" />
            <small class="form-tip">暂未配置等级时可留空，会员仍可充值和积分。</small>
          </el-form-item>
          <el-form-item label="会员状态" prop="status">
            <el-select v-model="form.status">
              <el-option label="启用" :value="1" />
              <el-option label="停用" :value="0" />
            </el-select>
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">
          {{ editingMemberId ? "保存修改" : "创建会员" }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="rechargeDialogVisible" title="会员充值" width="460px">
      <div v-if="rechargeTarget" class="recharge-summary">
        <strong>{{ rechargeTarget.memberName }}</strong>
        <span>{{ rechargeTarget.phone }}</span>
        <small>当前余额 ¥ {{ rechargeTarget.balance.toFixed(2) }}，积分 {{ rechargeTarget.points }}</small>
      </div>
      <el-form label-position="top">
        <el-form-item label="充值金额">
          <el-input-number v-model="rechargeAmount" :min="0.01" :step="50" :precision="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rechargeDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="recharging" @click="submitRecharge">确认充值</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import type { FormInstance, FormRules } from "element-plus";
import { createMember, fetchMembers, rechargeMember, updateMember } from "../api/cloudpos";
import { normalizePhoneInput, phoneRules } from "../utils/validators";

interface MemberItem {
  id: number;
  memberName: string;
  phone: string;
  levelId: number | null;
  balance: number;
  points: number;
  status: number;
  createTime?: string;
}

interface MemberFormState {
  memberName: string;
  phone: string;
  levelId: number | null;
  status: number;
}

const loading = ref(false);
const saving = ref(false);
const recharging = ref(false);
const keyword = ref("");
const statusFilter = ref<number | "all">("all");
const members = ref<MemberItem[]>([]);
const dialogVisible = ref(false);
const rechargeDialogVisible = ref(false);
const editingMemberId = ref<number | null>(null);
const rechargeTarget = ref<MemberItem | null>(null);
const rechargeAmount = ref(100);
const formRef = ref<FormInstance>();
const form = ref<MemberFormState>(createFormState());

const rules: FormRules<MemberFormState> = {
  memberName: [{ required: true, message: "请输入会员姓名", trigger: "blur" }],
  phone: phoneRules,
  status: [{ required: true, message: "请选择会员状态", trigger: "change" }]
};

const activeCount = computed(() => members.value.filter((item) => item.status === 1).length);
const totalBalance = computed(() => members.value.reduce((sum, item) => sum + item.balance, 0));
const totalPoints = computed(() => members.value.reduce((sum, item) => sum + item.points, 0));

onMounted(() => {
  void loadMembers();
});

async function loadMembers() {
  loading.value = true;
  try {
    const data = await fetchMembers({
      keyword: keyword.value || undefined,
      status: statusFilter.value === "all" ? undefined : statusFilter.value
    });
    members.value = Array.isArray(data) ? data.map(normalizeMember) : [];
  } catch {
    ElMessage.error("会员列表加载失败，请确认后端服务、套餐权限和账号权限。");
  } finally {
    loading.value = false;
  }
}

function openDialog(item?: MemberItem) {
  editingMemberId.value = item?.id ?? null;
  form.value = item
    ? {
        memberName: item.memberName,
        phone: item.phone,
        levelId: item.levelId,
        status: item.status
      }
    : createFormState();
  dialogVisible.value = true;
}

function updateMemberPhone(value: string) {
  form.value.phone = normalizePhoneInput(value);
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

  saving.value = true;
  try {
    const payload = toMemberPayload(form.value);
    if (editingMemberId.value) {
      await updateMember(editingMemberId.value, payload);
      ElMessage.success("会员信息已更新。");
    } else {
      await createMember(payload);
      ElMessage.success("会员已创建。");
    }
    dialogVisible.value = false;
    editingMemberId.value = null;
    await loadMembers();
  } catch {
    ElMessage.error("会员保存失败，请检查手机号唯一性、等级 ID 和权限配置。");
  } finally {
    saving.value = false;
  }
}

function openRechargeDialog(item: MemberItem) {
  rechargeTarget.value = item;
  rechargeAmount.value = 100;
  rechargeDialogVisible.value = true;
}

async function submitRecharge() {
  if (!rechargeTarget.value) {
    return;
  }
  if (Number(rechargeAmount.value) <= 0) {
    ElMessage.warning("充值金额需要大于 0。");
    return;
  }

  recharging.value = true;
  try {
    await rechargeMember(rechargeTarget.value.id, { amount: Number(rechargeAmount.value) });
    ElMessage.success("会员充值成功。");
    rechargeDialogVisible.value = false;
    rechargeTarget.value = null;
    await loadMembers();
  } catch {
    ElMessage.error("会员充值失败，请检查账号权限和后端校验。");
  } finally {
    recharging.value = false;
  }
}

async function toggleStatus(item: MemberItem) {
  if (item.status === 1) {
    const confirmed = await ElMessageBox.confirm(
      "停用后该会员不会出现在 POS 会员识别列表中，但历史订单会保留。",
      "停用会员",
      { type: "warning" }
    ).catch(() => false);
    if (!confirmed) {
      return;
    }
  }

  try {
    await updateMember(item.id, {
      memberName: item.memberName,
      phone: item.phone,
      levelId: item.levelId,
      status: item.status === 1 ? 0 : 1
    });
    ElMessage.success(item.status === 1 ? "会员已停用。" : "会员已启用。");
    await loadMembers();
  } catch {
    ElMessage.error("会员状态更新失败。");
  }
}

function normalizeMember(item: Record<string, unknown>): MemberItem {
  const rawLevelId = item.levelId;
  return {
    id: Number(item.id ?? 0),
    memberName: String(item.memberName ?? ""),
    phone: String(item.phone ?? ""),
    levelId: rawLevelId == null ? null : Number(rawLevelId),
    balance: Number(item.balance ?? 0),
    points: Number(item.points ?? 0),
    status: Number(item.status ?? 0),
    createTime: item.createTime ? String(item.createTime) : ""
  };
}

function toMemberPayload(state: MemberFormState) {
  return {
    memberName: state.memberName.trim(),
    phone: state.phone.trim(),
    levelId: state.levelId ?? null,
    status: state.status
  };
}

function createFormState(): MemberFormState {
  return {
    memberName: "",
    phone: "",
    levelId: null,
    status: 1
  };
}

function formatDateTime(value?: string) {
  return value ? value.replace("T", " ") : "-";
}
</script>

<style scoped>
.member-layout {
  display: grid;
  gap: 18px;
}

.member-hero,
.member-panel {
  padding: 22px;
  border-radius: 24px;
  background: var(--panel);
  box-shadow: var(--shadow-soft);
}

.member-hero {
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

.member-hero h3,
.member-panel h4 {
  margin: 0;
}

.member-hero p,
.member-panel p {
  margin: 10px 0 0;
  color: var(--ink-soft);
  line-height: 1.7;
}

.hero-stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(170px, 1fr));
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
  font-size: 28px;
  color: var(--brand-deep);
}

.hero-card small,
.form-tip,
.recharge-summary small {
  color: var(--ink-soft);
}

.panel-actions,
.form-grid {
  display: grid;
  gap: 12px;
}

.panel-actions {
  grid-template-columns: 1.2fr 160px auto;
  align-items: center;
}

.form-grid {
  grid-template-columns: 1fr 1fr;
}

.form-grid :deep(.el-input-number),
.recharge-summary + .el-form :deep(.el-input-number) {
  width: 100%;
}

.form-tip {
  display: block;
  margin-top: 8px;
  line-height: 1.6;
}

.recharge-summary {
  display: grid;
  gap: 6px;
  margin-bottom: 16px;
  padding: 14px 16px;
  border-radius: 16px;
  background: rgba(13, 111, 97, 0.08);
  color: var(--brand-deep);
}

.recharge-summary strong,
.recharge-summary span,
.recharge-summary small {
  display: block;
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
