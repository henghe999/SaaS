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
        <p>优先尝试真实接口，接口不可用时自动回退到本地演示登录。</p>
      </div>
      <el-form :model="form" label-position="top" @submit.prevent>
        <el-form-item label="角色">
          <el-segmented v-model="form.role" :options="roleOptions" block />
        </el-form-item>
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="platform_admin / merchant_admin" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" show-password />
        </el-form-item>
        <el-form-item v-if="form.role === 'merchant'" label="租户 ID">
          <el-input-number v-model="form.tenantId" :min="1" :max="99999" />
        </el-form-item>
        <el-button type="primary" size="large" :loading="submitting" @click="handleLogin">进入控制台</el-button>
      </el-form>
    </section>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { login } from "../api/cloudpos";
import { useAuthStore } from "../stores/auth";

const router = useRouter();
const auth = useAuthStore();
const submitting = ref(false);

const form = reactive({
  role: "merchant" as "merchant" | "platform",
  username: "merchant_admin",
  password: "Admin@123456",
  tenantId: 1
});

const roleOptions = [
  { label: "商户端", value: "merchant" },
  { label: "平台端", value: "platform" }
];

async function handleLogin() {
  submitting.value = true;
  try {
    const result = await login({
      username: form.username,
      password: form.password,
      tenantId: form.role === "merchant" ? form.tenantId : 0
    });
    auth.setAuth({
      token: result.accessToken,
      refreshToken: result.refreshToken,
      username: result.username,
      nickname: result.nickname,
      tenantId: result.tenantId ?? form.tenantId,
      role: form.role
    });
  } catch (error) {
    auth.setAuth({
      token: `mock-token-${Date.now()}`,
      refreshToken: "mock-refresh-token",
      username: form.username,
      nickname: form.role === "platform" ? "平台管理员" : "商户管理员",
      tenantId: form.tenantId,
      role: form.role
    });
    ElMessage.warning("真实接口未连通，已回退到本地演示登录。");
  } finally {
    submitting.value = false;
  }
  router.push(form.role === "platform" ? "/platform/dashboard" : "/merchant/dashboard");
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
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
  background: var(--panel);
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
