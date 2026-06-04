<template>
  <div class="module-view">
    <section class="module-intro">
      <h3>{{ route.meta.title }}</h3>
      <p>{{ route.meta.caption }}</p>
      <code v-if="route.meta.endpoint">{{ route.meta.endpoint }}</code>
      <div v-if="hasActions" class="module-actions">
        <input
          v-if="route.meta.importEndpoint"
          ref="fileInput"
          class="hidden-input"
          type="file"
          accept=".xlsx,.xls"
          @change="handleImport"
        />
        <el-button v-if="route.meta.importTemplateEndpoint" plain :loading="downloadingTemplate" @click="handleTemplateDownload">
          下载模板
        </el-button>
        <el-button v-if="route.meta.importEndpoint" type="primary" plain :loading="importing" @click="triggerImport">
          导入 Excel
        </el-button>
        <el-button v-if="route.meta.exportEndpoint" type="success" plain :loading="exporting" @click="handleExport">
          导出 Excel
        </el-button>
      </div>
    </section>
    <section class="module-table">
      <div v-if="errorMessage" class="module-error">{{ errorMessage }}</div>
      <el-table v-loading="loading" :data="rows" stripe row-key="id">
        <el-table-column
          v-for="column in columns"
          :key="column.prop"
          :prop="column.prop"
          :label="column.label"
        />
      </el-table>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from "vue";
import { ElMessage } from "element-plus";
import { useRoute } from "vue-router";
import { resolveRequestClient } from "../utils/request";

const route = useRoute();

const columns = computed(() => route.meta.columns ?? []);
const hasActions = computed(() =>
  Boolean(route.meta.importTemplateEndpoint || route.meta.importEndpoint || route.meta.exportEndpoint)
);
const rows = ref<Array<Record<string, unknown>>>([]);
const loading = ref(false);
const downloadingTemplate = ref(false);
const importing = ref(false);
const exporting = ref(false);
const errorMessage = ref("");
const fileInput = ref<HTMLInputElement | null>(null);

async function loadRows() {
  const endpoint = route.meta.endpoint;
  if (!endpoint) {
    rows.value = [];
    errorMessage.value = "";
    return;
  }

  loading.value = true;
  errorMessage.value = "";
  try {
    const client = resolveRequestClient(route.meta.scope);
    const response = await client.get(String(endpoint));
    rows.value = Array.isArray(response.data?.data) ? response.data.data : [];
  } catch {
    rows.value = [];
    errorMessage.value = "接口数据加载失败，请确认对应后端服务和权限配置。";
  } finally {
    loading.value = false;
  }
}

watch(() => route.fullPath, () => {
  void loadRows();
}, { immediate: true });

function triggerImport() {
  fileInput.value?.click();
}

async function handleTemplateDownload() {
  if (!route.meta.importTemplateEndpoint) {
    return;
  }
  downloadingTemplate.value = true;
  try {
    const client = resolveRequestClient(route.meta.scope);
    const response = await client.get(String(route.meta.importTemplateEndpoint), {
      responseType: "blob"
    });
    const blob = new Blob([response.data], {
      type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    });
    const url = window.URL.createObjectURL(blob);
    const anchor = document.createElement("a");
    anchor.href = url;
    anchor.download = `${route.name ? String(route.name) : "cloudpos-import-template"}-template.xlsx`;
    anchor.click();
    window.URL.revokeObjectURL(url);
    ElMessage.success("模板下载完成。");
  } catch {
    ElMessage.error("模板下载失败，请检查后端服务和权限配置。");
  } finally {
    downloadingTemplate.value = false;
  }
}

async function handleImport(event: Event) {
  const target = event.target as HTMLInputElement;
  const file = target.files?.[0];
  if (!file || !route.meta.importEndpoint) {
    return;
  }

  importing.value = true;
  try {
    const client = resolveRequestClient(route.meta.scope);
    const formData = new FormData();
    formData.append("file", file);
    const response = await client.post(String(route.meta.importEndpoint), formData, {
      headers: { "Content-Type": "multipart/form-data" }
    });
    const result = response.data?.data;
    ElMessage.success(`导入完成：${result?.successCount ?? 0} / ${result?.totalCount ?? 0}`);
    await loadRows();
  } catch {
    ElMessage.error("导入失败，请检查文件格式和后端服务。");
  } finally {
    importing.value = false;
    target.value = "";
  }
}

async function handleExport() {
  if (!route.meta.exportEndpoint) {
    return;
  }
  exporting.value = true;
  try {
    const client = resolveRequestClient(route.meta.scope);
    const response = await client.get(String(route.meta.exportEndpoint), {
      responseType: "blob"
    });
    const blob = new Blob([response.data], {
      type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    });
    const url = window.URL.createObjectURL(blob);
    const anchor = document.createElement("a");
    anchor.href = url;
    anchor.download = `${route.name ? String(route.name) : "cloudpos-export"}.xlsx`;
    anchor.click();
    window.URL.revokeObjectURL(url);
    ElMessage.success("导出完成。");
  } catch {
    ElMessage.error("导出失败，请检查后端服务和权限配置。");
  } finally {
    exporting.value = false;
  }
}
</script>

<style scoped>
.module-view {
  display: grid;
  gap: 18px;
}

.module-intro,
.module-table {
  padding: 22px;
  border-radius: 24px;
  background: var(--panel);
  box-shadow: var(--shadow-soft);
}

.module-intro h3 {
  margin: 0;
}

.module-intro p {
  margin: 10px 0 14px;
  color: var(--ink-soft);
  line-height: 1.7;
}

.module-intro code {
  display: inline-block;
  padding: 8px 10px;
  border-radius: 12px;
  background: rgba(13, 111, 97, 0.08);
  color: var(--brand-deep);
}

.module-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 18px;
}

.hidden-input {
  display: none;
}

.module-error {
  margin-bottom: 14px;
  padding: 12px 14px;
  border-radius: 12px;
  background: rgba(193, 54, 54, 0.08);
  color: #b23636;
}
</style>
