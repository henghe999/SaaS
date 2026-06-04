<template>
  <div class="login-page">
    <section class="hero">
      <div class="hero__copy">
        <p class="eyebrow">CloudPOS Control Center</p>
        <h1>把多租户收银、会员、营销和平台管理放进一个入口。</h1>
        <p class="body">
          当前前端壳已经接入商户端和平台端的主要导航。登录后可以直接切换到你要联调的业务域。
        </p>
      </div>
    </section>
    <section class="card">
      <div class="card__header">
        <h2>控制台登录</h2>
        <p>登录会直接请求真实后端，分别进入平台管理、商户管理或 POS 收银工作台。</p>
      </div>
      <el-form :model="form" label-position="top" @submit.prevent>
        <el-form-item label="入口">
          <el-segmented v-model="form.entry" :options="entryOptions" block />
        </el-form-item>
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="platform_admin / merchant_admin / cashier_01" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" show-password />
        </el-form-item>
        <el-form-item v-if="requiresTenantId" label="租户 ID">
          <el-input-number v-model="form.tenantId" :min="1" :max="99999" />
        </el-form-item>
        <el-button type="primary" size="large" :loading="submitting" @click="handleLogin">进入控制台</el-button>
      </el-form>
    </section>
  </div>
</template>

<script setup lang="ts">
import axios from "axios";
import { computed, reactive, ref, watch } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { login } from "../api/cloudpos";
import { resolveHomePath, useAuthStore } from "../stores/auth";

const router = useRouter();
const auth = useAuthStore();
const submitting = ref(false);

const form = reactive({
  entry: "merchant" as "merchant" | "platform" | "pos",
  username: "merchant_admin",
  password: "Admin@123456",
  tenantId: 1
});

const entryOptions = [
  { label: "商户端", value: "merchant" },
  { label: "收银台", value: "pos" },
  { label: "平台端", value: "platform" }
];

const requiresTenantId = computed(() => form.entry === "merchant" || form.entry === "pos");

watch(
  () => form.entry,
  (entry) => {
    if (entry === "platform") {
      form.username = "platform_admin";
      form.password = "Admin@123456";
      return;
    }
    if (entry === "pos") {
      form.username = "cashier_01";
      form.password = "Admin@123456";
      if (!form.tenantId || form.tenantId < 1) {
        form.tenantId = 1;
      }
      return;
    }
    form.username = "merchant_admin";
    form.password = "Admin@123456";
    if (!form.tenantId || form.tenantId < 1) {
      form.tenantId = 1;
    }
  }
);

async function handleLogin() {
  submitting.value = true;
  try {
    const result = await login({
      entry: form.entry,
      username: form.username,
      password: form.password,
      tenantId: requiresTenantId.value ? form.tenantId : 0
    });
    auth.setAuth({
      token: result.accessToken,
      refreshToken: result.refreshToken,
      username: result.username,
      nickname: result.nickname,
      tenantId: result.tenantId ?? form.tenantId,
      roleCode: result.roleCode,
      packageName: result.packageName ?? "",
      packageCode: result.packageCode ?? "",
      featureCodes: result.featureCodes ?? []
    });
    router.push(resolveHomePath(result.roleCode, result.featureCodes ?? []));
  } catch (error) {
    auth.logout();
    const message = axios.isAxiosError(error)
      ? error.response?.data?.message ?? error.message
      : "登录失败，请确认后端服务、数据库配置和账号权限。";
    ElMessage.error(String(message));
  } finally {
    submitting.value = false;
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
  background:
    radial-gradient(circle at top left, rgba(242, 189, 69, 0.18), transparent 32%),
    linear-gradient(135deg, #f5f1e8 0%, #d7e6df 48%, #edf4f8 100%);
}

.hero {
  padding: 68px;
  display: flex;
  align-items: center;
}

.hero__copy {
  max-width: 560px;
}

.eyebrow {
  margin: 0 0 12px;
  color: var(--brand);
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.hero h1 {
  margin: 0;
  font-size: 52px;
  line-height: 1.08;
}

.body {
  margin-top: 22px;
  color: var(--ink-soft);
  font-size: 18px;
  line-height: 1.7;
}

.card {
  margin: 40px;
  padding: 34px;
  border-radius: 28px;
  background: rgba(255, 255, 255, 0.84);
  box-shadow: var(--shadow-soft);
  backdrop-filter: blur(20px);
  align-self: center;
}

.card__header h2 {
  margin: 0;
}

.card__header p {
  margin: 8px 0 26px;
  color: var(--ink-soft);
}

.card :deep(.el-button) {
  width: 100%;
  margin-top: 10px;
}

@media (max-width: 960px) {
  .login-page {
    grid-template-columns: 1fr;
  }

  .hero {
    padding: 28px 24px 0;
  }

  .hero h1 {
    font-size: 38px;
  }

  .card {
    margin: 24px;
  }
}
</style>
