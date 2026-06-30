<template>
  <div class="employee-layout">
    <section class="employee-hero">
      <div class="hero-copy">
        <div>
          <h3>员工管理</h3>
          <p>商户端只维护门店收银员账号。每个门店员工都是可登录 POS 收银台的收银员。</p>
        </div>
        <el-button type="primary" @click="openDialog()">新增收银员</el-button>
      </div>
      <div class="hero-stats">
        <article class="hero-card">
          <span>员工总数</span>
          <strong>{{ employees.length }}</strong>
          <small>当前租户所有收银员账号</small>
        </article>
        <article class="hero-card">
          <span>在岗员工</span>
          <strong>{{ activeCount }}</strong>
          <small>状态正常，可直接登录收银台</small>
        </article>
        <article class="hero-card">
          <span>停用员工</span>
          <strong>{{ disabledCount }}</strong>
          <small>可恢复但暂不允许登录</small>
        </article>
      </div>
    </section>

    <section class="employee-panel">
      <div class="panel-head">
        <div>
          <h4>收银员列表</h4>
          <p>支持按账号、姓名、手机号检索，并维护登录状态与初始密码。</p>
        </div>
        <div class="panel-actions">
          <el-input v-model="keyword" clearable placeholder="搜索账号 / 姓名 / 手机号" @keyup.enter="loadEmployees" />
          <el-select v-model="statusFilter">
            <el-option label="全部状态" value="all" />
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
          <el-button plain @click="loadEmployees">刷新</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="employees" stripe row-key="id" class="aligned-table">
        <el-table-column prop="username" label="登录账号" min-width="140" />
        <el-table-column prop="nickname" label="员工姓名" min-width="140" />
        <el-table-column prop="phone" label="手机号" min-width="150" />
        <el-table-column prop="roleName" label="角色" width="110" />
        <el-table-column label="状态" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? "启用" : "停用" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" min-width="180">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="340" fixed="right" align="right">
          <template #default="{ row }">
            <div class="table-actions table-actions--right">
              <el-button text @click="openDialog(row)">编辑</el-button>
              <el-button text type="primary" @click="openShiftDialog(row)">班次记录</el-button>
              <el-button text @click="toggleStatus(row)">
                {{ row.status === 1 ? "停用" : "启用" }}
              </el-button>
              <el-button text @click="resetPassword(row)">重置密码</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog v-model="dialogVisible" :title="editingEmployeeId ? '编辑收银员' : '新增收银员'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <div class="form-grid">
          <el-form-item label="登录账号" prop="username">
            <el-input v-model="form.username" placeholder="例如：cashier_11" />
          </el-form-item>
          <el-form-item label="员工姓名" prop="nickname">
            <el-input v-model="form.nickname" placeholder="输入员工展示名" />
          </el-form-item>
        </div>
        <div class="form-grid">
          <el-form-item label="手机号" prop="phone">
            <el-input
              v-model="form.phone"
              maxlength="11"
              inputmode="numeric"
              placeholder="请输入 11 位数字手机号"
              @input="updateEmployeePhone"
            />
          </el-form-item>
          <el-form-item label="账号状态" prop="status">
            <el-select v-model="form.status">
              <el-option label="启用" :value="1" />
              <el-option label="停用" :value="0" />
            </el-select>
          </el-form-item>
        </div>
        <el-form-item :label="editingEmployeeId ? '重置密码（留空则不修改）' : '初始密码'" prop="password">
          <el-input v-model="form.password" show-password placeholder="默认 Admin@123456" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">
          {{ editingEmployeeId ? "保存修改" : "创建账号" }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="shiftDialogVisible" :title="`${shiftDialogEmployeeName} 的近一周班次`" width="960px">
      <el-table v-loading="loadingShifts" :data="employeeShifts" stripe row-key="id" class="aligned-table">
        <el-table-column prop="shiftNo" label="班次号" min-width="190" />
        <el-table-column label="开始时间" min-width="170">
          <template #default="{ row }">{{ formatDateTime(row.startedAt) }}</template>
        </el-table-column>
        <el-table-column label="结束时间" min-width="170">
          <template #default="{ row }">{{ formatDateTime(row.endedAt) }}</template>
        </el-table-column>
        <el-table-column label="订单数" width="90" align="center">
          <template #default="{ row }">{{ row.orderCount }}</template>
        </el-table-column>
        <el-table-column label="营业额" width="120">
          <template #default="{ row }">¥ {{ row.totalAmount.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'warning'">
              {{ row.status === 1 ? "已交班" : "进行中" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="交班备注" min-width="220">
          <template #default="{ row }">{{ row.remark || "无备注" }}</template>
        </el-table-column>
      </el-table>
      <div v-if="!loadingShifts && employeeShifts.length === 0" class="empty-shifts">
        该员工近一周暂无班次记录。
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { ElMessage } from "element-plus";
import type { FormInstance, FormRules } from "element-plus";
import { createEmployee, fetchEmployeeShifts, fetchEmployees, updateEmployee } from "../api/cloudpos";
import { normalizePhoneInput, phoneRules } from "../utils/validators";

interface EmployeeItem {
  id: number;
  tenantId: number;
  username: string;
  nickname: string;
  phone: string;
  status: number;
  roleCode: string;
  roleName: string;
  createTime?: string;
}

interface EmployeeFormState {
  username: string;
  nickname: string;
  phone: string;
  password: string;
  status: number;
}

interface EmployeeShiftItem {
  id: number;
  shiftNo: string;
  startedAt?: string;
  endedAt?: string;
  orderCount: number;
  totalAmount: number;
  status: number;
  remark: string;
}

const loading = ref(false);
const saving = ref(false);
const keyword = ref("");
const statusFilter = ref<number | "all">("all");
const employees = ref<EmployeeItem[]>([]);
const employeeShifts = ref<EmployeeShiftItem[]>([]);
const dialogVisible = ref(false);
const shiftDialogVisible = ref(false);
const editingEmployeeId = ref<number | null>(null);
const loadingShifts = ref(false);
const shiftDialogEmployeeName = ref("");
const formRef = ref<FormInstance>();
const form = ref<EmployeeFormState>(createFormState());

const rules: FormRules<EmployeeFormState> = {
  username: [{ required: true, message: "请输入登录账号", trigger: "blur" }],
  nickname: [{ required: true, message: "请输入员工姓名", trigger: "blur" }],
  phone: phoneRules,
  status: [{ required: true, message: "请选择账号状态", trigger: "change" }]
};

const activeCount = computed(() => employees.value.filter((item) => item.status === 1).length);
const disabledCount = computed(() => employees.value.filter((item) => item.status !== 1).length);

onMounted(() => {
  void loadEmployees();
});

async function loadEmployees() {
  loading.value = true;
  try {
    const data = await fetchEmployees({
      keyword: keyword.value || undefined,
      status: statusFilter.value === "all" ? undefined : statusFilter.value
    });
    employees.value = Array.isArray(data)
      ? data.map((item: Record<string, unknown>) => ({
          id: Number(item.id ?? 0),
          tenantId: Number(item.tenantId ?? 0),
          username: String(item.username ?? ""),
          nickname: String(item.nickname ?? ""),
          phone: String(item.phone ?? ""),
          status: Number(item.status ?? 0),
          roleCode: String(item.roleCode ?? "cashier"),
          roleName: String(item.roleName ?? "收银员"),
          createTime: item.createTime ? String(item.createTime) : ""
        }))
      : [];
  } catch {
    ElMessage.error("员工列表加载失败，请确认商户端服务和权限配置。");
  } finally {
    loading.value = false;
  }
}

function openDialog(item?: EmployeeItem) {
  editingEmployeeId.value = item?.id ?? null;
  form.value = item
    ? {
        username: item.username,
        nickname: item.nickname,
        phone: item.phone,
        password: "",
        status: item.status
      }
    : createFormState();
  dialogVisible.value = true;
}

function updateEmployeePhone(value: string) {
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
    if (editingEmployeeId.value) {
      await updateEmployee(editingEmployeeId.value, { ...form.value });
      ElMessage.success("收银员信息已更新。");
    } else {
      await createEmployee({ ...form.value });
      ElMessage.success("收银员账号已创建。");
    }
    dialogVisible.value = false;
    editingEmployeeId.value = null;
    await loadEmployees();
  } catch {
    ElMessage.error("员工信息保存失败，请检查账号唯一性与后端校验。");
  } finally {
    saving.value = false;
  }
}

async function toggleStatus(item: EmployeeItem) {
  try {
    await updateEmployee(item.id, {
      username: item.username,
      nickname: item.nickname,
      phone: item.phone,
      password: "",
      status: item.status === 1 ? 0 : 1
    });
    ElMessage.success(item.status === 1 ? "员工已停用。" : "员工已启用。");
    await loadEmployees();
  } catch {
    ElMessage.error("员工状态更新失败。");
  }
}

async function resetPassword(item: EmployeeItem) {
  try {
    await updateEmployee(item.id, {
      username: item.username,
      nickname: item.nickname,
      phone: item.phone,
      password: "Admin@123456",
      status: item.status
    });
    ElMessage.success("密码已重置为 Admin@123456。");
    await loadEmployees();
  } catch {
    ElMessage.error("密码重置失败。");
  }
}

async function openShiftDialog(item: EmployeeItem) {
  shiftDialogEmployeeName.value = item.nickname || item.username;
  shiftDialogVisible.value = true;
  loadingShifts.value = true;
  employeeShifts.value = [];
  try {
    const data = await fetchEmployeeShifts(item.id);
    employeeShifts.value = Array.isArray(data) ? data.map(normalizeShift) : [];
  } catch {
    ElMessage.error("班次记录加载失败，请确认员工管理权限和后端服务。");
  } finally {
    loadingShifts.value = false;
  }
}

function createFormState(): EmployeeFormState {
  return {
    username: "",
    nickname: "",
    phone: "",
    password: "Admin@123456",
    status: 1
  };
}

function formatDateTime(value?: string) {
  if (!value) {
    return "-";
  }
  return value.replace("T", " ").slice(0, 19);
}

function normalizeShift(item: Record<string, unknown>): EmployeeShiftItem {
  return {
    id: Number(item.id ?? 0),
    shiftNo: String(item.shiftNo ?? ""),
    startedAt: item.startedAt ? String(item.startedAt) : "",
    endedAt: item.endedAt ? String(item.endedAt) : "",
    orderCount: Number(item.orderCount ?? 0),
    totalAmount: Number(item.totalAmount ?? 0),
    status: Number(item.status ?? 0),
    remark: item.remark ? String(item.remark) : ""
  };
}
</script>

<style scoped>
.employee-layout {
  display: grid;
  gap: 18px;
}

.employee-hero,
.employee-panel {
  padding: 22px;
  border-radius: 24px;
  background: var(--panel);
  box-shadow: var(--shadow-soft);
}

.employee-hero {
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

.employee-hero h3,
.employee-panel h4 {
  margin: 0;
}

.employee-hero p,
.employee-panel p {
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

.panel-actions,
.form-grid {
  display: grid;
  gap: 12px;
}

.empty-shifts {
  padding: 22px 0 4px;
  text-align: center;
  color: var(--ink-soft);
}

.panel-actions {
  grid-template-columns: 1.2fr 160px auto;
  align-items: center;
}

.form-grid {
  grid-template-columns: 1fr 1fr;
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
