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
      <div class="register-entry">
        <span>还没有商户账号？</span>
        <el-button type="success" plain :loading="registering" @click="openRegisterDialog">申请商户注册</el-button>
      </div>
    </section>

    <el-dialog v-model="registerDialogVisible" title="商户注册申请" width="620px">
      <el-form ref="registerFormRef" :model="registerForm" :rules="registerRules" label-position="top">
        <div class="form-grid">
          <el-form-item label="商户名称" prop="tenantName">
            <el-input v-model="registerForm.tenantName" placeholder="例如：云上便利店" />
          </el-form-item>
          <el-form-item label="负责人" prop="contactName">
            <el-input v-model="registerForm.contactName" placeholder="店长或企业联系人" />
          </el-form-item>
        </div>
        <div class="form-grid">
          <el-form-item label="联系电话" prop="contactPhone">
            <el-input
              v-model="registerForm.contactPhone"
              maxlength="11"
              inputmode="numeric"
              placeholder="请输入 11 位数字手机号"
              @input="updateRegisterPhone"
            />
          </el-form-item>
          <el-form-item label="门店地址">
            <el-input v-model="registerForm.address" placeholder="可选，门店经营地址" />
          </el-form-item>
        </div>
        <div class="form-grid">
          <el-form-item label="管理员账号" prop="adminUsername">
            <el-input v-model="registerForm.adminUsername" placeholder="审核通过后用于商户端登录" />
          </el-form-item>
          <el-form-item label="管理员密码" prop="adminPassword">
            <el-input v-model="registerForm.adminPassword" show-password placeholder="至少填写一个初始密码" />
          </el-form-item>
        </div>
        <p class="register-tip">提交后会进入平台“租户审核”，审核通过前账号会保持禁用，避免未审核商户直接进入系统。</p>
      </el-form>
      <template #footer>
        <el-button @click="registerDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="registering" @click="handleRegister">提交注册申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import axios from "axios";
import { computed, reactive, ref, watch } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import type { FormInstance, FormRules } from "element-plus";
import { login, registerTenant } from "../api/cloudpos";
import { resolveHomePath, useAuthStore } from "../stores/auth";
import { normalizePhoneInput, phoneRules } from "../utils/validators";

const router = useRouter();
const auth = useAuthStore();
const submitting = ref(false);
const registering = ref(false);
const registerDialogVisible = ref(false);
const registerFormRef = ref<FormInstance>();

interface RegisterFormState {
  tenantName: string;
  contactName: string;
  contactPhone: string;
  address: string;
  adminUsername: string;
  adminPassword: string;
}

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

const registerForm = reactive<RegisterFormState>({
  tenantName: "",
  contactName: "",
  contactPhone: "",
  address: "",
  adminUsername: "merchant_admin",
  adminPassword: "Admin@123456"
});

const registerRules: FormRules<RegisterFormState> = {
  tenantName: [{ required: true, message: "请输入商户名称", trigger: "blur" }],
  contactName: [{ required: true, message: "请输入负责人", trigger: "blur" }],
  contactPhone: phoneRules,
  adminUsername: [{ required: true, message: "请输入管理员账号", trigger: "blur" }],
  adminPassword: [{ required: true, message: "请输入管理员密码", trigger: "blur" }]
};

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
      authorities: result.authorities ?? [],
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

function openRegisterDialog() {
  registerDialogVisible.value = true;
}

function updateRegisterPhone(value: string) {
  registerForm.contactPhone = normalizePhoneInput(value);
}

async function handleRegister() {
  const currentForm = registerFormRef.value;
  if (!currentForm) {
    return;
  }
  const valid = await currentForm.validate().catch(() => false);
  if (!valid) {
    return;
  }
  registering.value = true;
  try {
    const result = await registerTenant({
      tenantName: registerForm.tenantName,
      contactName: registerForm.contactName,
      contactPhone: registerForm.contactPhone,
      address: registerForm.address,
      adminUsername: registerForm.adminUsername,
      adminPassword: registerForm.adminPassword
    });
    const tenantId = Number(result?.id ?? 0);
    ElMessage.success(tenantId > 0
      ? `注册申请已提交，租户 ID：${tenantId}。审核通过后即可登录商户端。`
      : "注册申请已提交，审核通过后即可登录商户端。");
    registerDialogVisible.value = false;
    resetRegisterForm();
  } catch (error) {
    const message = error instanceof Error && error.message
      ? error.message
      : "注册申请提交失败，请稍后再试或联系平台管理员。";
    ElMessage.error(message);
  } finally {
    registering.value = false;
  }
}

function resetRegisterForm() {
  registerForm.tenantName = "";
  registerForm.contactName = "";
  registerForm.contactPhone = "";
  registerForm.address = "";
  registerForm.adminUsername = "merchant_admin";
  registerForm.adminPassword = "Admin@123456";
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

.register-entry {
  display: grid;
  gap: 10px;
  margin-top: 18px;
  padding-top: 18px;
  border-top: 1px solid rgba(13, 111, 97, 0.12);
  color: var(--ink-soft);
  text-align: center;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

.register-tip {
  margin: 0;
  padding: 12px 14px;
  border-radius: 14px;
  background: rgba(13, 111, 97, 0.08);
  color: var(--brand-deep);
  line-height: 1.7;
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

  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
