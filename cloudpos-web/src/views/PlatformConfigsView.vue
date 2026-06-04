<template>
  <div class="config-layout">
    <section class="config-hero">
      <div class="hero-copy">
        <div>
          <h3>系统配置</h3>
          <p>集中管理试用规则、支付开关、通知参数等平台级配置，补齐超级管理员的系统配置能力。</p>
        </div>
        <el-button type="primary" @click="openDialog()">新增配置</el-button>
      </div>
      <div class="hero-stats">
        <article class="hero-card">
          <span>配置总数</span>
          <strong>{{ configs.length }}</strong>
          <small>平台配置项总量</small>
        </article>
        <article class="hero-card">
          <span>启用项</span>
          <strong>{{ enabledCount }}</strong>
          <small>当前生效配置</small>
        </article>
        <article class="hero-card">
          <span>配置分组</span>
          <strong>{{ groupCount }}</strong>
          <small>用于区分系统域</small>
        </article>
      </div>
    </section>

    <section class="config-panel">
      <div class="panel-head">
        <div>
          <h4>配置列表</h4>
          <p>支持按分组过滤，并维护配置值、状态和备注说明。</p>
        </div>
        <div class="panel-actions">
          <el-select v-model="groupFilter">
            <el-option label="全部分组" value="all" />
            <el-option v-for="group in groups" :key="group" :label="group" :value="group" />
          </el-select>
          <el-button plain @click="loadConfigs">刷新</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="filteredConfigs" stripe row-key="id">
        <el-table-column prop="configGroup" label="分组" width="140" />
        <el-table-column prop="configKey" label="配置键" min-width="180" />
        <el-table-column prop="configName" label="配置名称" min-width="180" />
        <el-table-column prop="configValue" label="配置值" min-width="220" show-overflow-tooltip />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? "启用" : "停用" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="200" show-overflow-tooltip />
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

    <el-dialog v-model="dialogVisible" :title="editingConfigId ? '编辑配置' : '新增配置'" width="620px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <div class="form-grid">
          <el-form-item label="配置分组" prop="configGroup">
            <el-input v-model="form.configGroup" placeholder="例如：system / payment / notify" />
          </el-form-item>
          <el-form-item label="配置键" prop="configKey">
            <el-input v-model="form.configKey" placeholder="例如：trial.days" />
          </el-form-item>
        </div>
        <el-form-item label="配置名称" prop="configName">
          <el-input v-model="form.configName" placeholder="例如：试用天数" />
        </el-form-item>
        <el-form-item label="配置值">
          <el-input v-model="form.configValue" type="textarea" :rows="3" placeholder="输入配置内容" />
        </el-form-item>
        <div class="form-grid">
          <el-form-item label="状态" prop="status">
            <el-select v-model="form.status">
              <el-option label="启用" :value="1" />
              <el-option label="停用" :value="0" />
            </el-select>
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="form.remark" placeholder="补充配置用途说明" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">
          {{ editingConfigId ? "保存修改" : "创建配置" }}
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
  createSystemConfig,
  fetchSystemConfigs,
  updateSystemConfig
} from "../api/cloudpos";

interface ConfigItem {
  id: number;
  configGroup: string;
  configKey: string;
  configName: string;
  configValue: string;
  status: number;
  remark: string;
}

interface ConfigFormState {
  configGroup: string;
  configKey: string;
  configName: string;
  configValue: string;
  status: number;
  remark: string;
}

const loading = ref(false);
const saving = ref(false);
const configs = ref<ConfigItem[]>([]);
const groupFilter = ref<string | "all">("all");
const dialogVisible = ref(false);
const editingConfigId = ref<number | null>(null);
const formRef = ref<FormInstance>();
const form = ref<ConfigFormState>(createFormState());

const rules: FormRules<ConfigFormState> = {
  configGroup: [{ required: true, message: "请输入配置分组", trigger: "blur" }],
  configKey: [{ required: true, message: "请输入配置键", trigger: "blur" }],
  configName: [{ required: true, message: "请输入配置名称", trigger: "blur" }],
  status: [{ required: true, message: "请选择状态", trigger: "change" }]
};

const groups = computed(() => Array.from(new Set(configs.value.map((item) => item.configGroup))).filter(Boolean));
const filteredConfigs = computed(() =>
  configs.value.filter((item) => groupFilter.value === "all" || item.configGroup === groupFilter.value)
);
const enabledCount = computed(() => configs.value.filter((item) => item.status === 1).length);
const groupCount = computed(() => groups.value.length);

onMounted(() => {
  void loadConfigs();
});

async function loadConfigs() {
  loading.value = true;
  try {
    const data = await fetchSystemConfigs();
    configs.value = Array.isArray(data)
      ? data.map((item: Record<string, unknown>) => ({
          id: Number(item.id ?? 0),
          configGroup: String(item.configGroup ?? ""),
          configKey: String(item.configKey ?? ""),
          configName: String(item.configName ?? ""),
          configValue: String(item.configValue ?? ""),
          status: Number(item.status ?? 0),
          remark: String(item.remark ?? "")
        }))
      : [];
  } catch {
    ElMessage.error("系统配置加载失败，请确认平台端服务可用。");
  } finally {
    loading.value = false;
  }
}

function openDialog(item?: ConfigItem) {
  editingConfigId.value = item?.id ?? null;
  form.value = item
    ? {
        configGroup: item.configGroup,
        configKey: item.configKey,
        configName: item.configName,
        configValue: item.configValue,
        status: item.status,
        remark: item.remark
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

  saving.value = true;
  try {
    if (editingConfigId.value) {
      await updateSystemConfig(editingConfigId.value, { ...form.value });
      ElMessage.success("系统配置已更新。");
    } else {
      await createSystemConfig({ ...form.value });
      ElMessage.success("系统配置已创建。");
    }
    dialogVisible.value = false;
    editingConfigId.value = null;
    await loadConfigs();
  } catch {
    ElMessage.error("系统配置保存失败，请检查配置键唯一性与后端校验。");
  } finally {
    saving.value = false;
  }
}

async function toggleStatus(item: ConfigItem) {
  try {
    await updateSystemConfig(item.id, {
      configGroup: item.configGroup,
      configKey: item.configKey,
      configName: item.configName,
      configValue: item.configValue,
      status: item.status === 1 ? 0 : 1,
      remark: item.remark
    });
    ElMessage.success(item.status === 1 ? "配置已停用。" : "配置已启用。");
    await loadConfigs();
  } catch {
    ElMessage.error("配置状态更新失败。");
  }
}

function createFormState(): ConfigFormState {
  return {
    configGroup: "system",
    configKey: "",
    configName: "",
    configValue: "",
    status: 1,
    remark: ""
  };
}
</script>

<style scoped>
.config-layout {
  display: grid;
  gap: 18px;
}

.config-hero,
.config-panel {
  padding: 22px;
  border-radius: 24px;
  background: var(--panel);
  box-shadow: var(--shadow-soft);
}

.config-hero {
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

.config-hero h3,
.config-panel h4 {
  margin: 0;
}

.config-hero p,
.config-panel p {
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

.panel-actions {
  grid-template-columns: 180px auto;
  align-items: center;
}

.form-grid {
  grid-template-columns: 1fr 1fr;
}

@media (max-width: 960px) {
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
