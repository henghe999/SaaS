<template>
  <div class="settings-layout">
    <section class="settings-panel settings-panel--hero">
      <div class="hero-copy">
        <div>
          <h3>店铺设置</h3>
          <p>维护门店展示信息、小票模板、支付方式和门店公告，为收银台和会员触点提供统一配置。</p>
        </div>
        <el-button type="primary" :loading="saving" @click="saveSettings">保存配置</el-button>
      </div>
      <div class="hero-preview">
        <article class="preview-card">
          <span>门店名称</span>
          <strong>{{ form.storeName || "未配置店铺" }}</strong>
          <small>当前租户在收银台和小票中的展示名称</small>
        </article>
        <article class="preview-card">
          <span>启用支付</span>
          <strong>{{ paymentMethodLabels.join(" / ") || "未配置" }}</strong>
          <small>直接影响收银台可选支付方式</small>
        </article>
        <article class="preview-card">
          <span>门店公告</span>
          <strong>{{ form.storeNotice || "欢迎光临" }}</strong>
          <small>可用于收银页提醒和小票尾部展示</small>
        </article>
      </div>
    </section>

    <section class="settings-panel">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <div class="form-grid">
          <el-form-item label="门店名称" prop="storeName">
            <el-input v-model="form.storeName" placeholder="输入门店展示名称" />
          </el-form-item>
          <el-form-item label="小票模板" prop="receiptTemplate">
            <el-select v-model="form.receiptTemplate">
              <el-option label="标准模板" value="STANDARD" />
              <el-option label="轻食模板" value="LIGHT" />
              <el-option label="便利店模板" value="CONVENIENCE" />
              <el-option label="自定义模板" value="CUSTOM" />
            </el-select>
          </el-form-item>
        </div>

        <el-form-item label="支付方式">
          <el-checkbox-group v-model="selectedPaymentMethods">
            <el-checkbox label="cash">现金</el-checkbox>
            <el-checkbox label="wechat">微信</el-checkbox>
            <el-checkbox label="alipay">支付宝</el-checkbox>
            <el-checkbox label="member">会员余额</el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="门店公告">
          <el-input v-model="form.storeNotice" type="textarea" :rows="3" placeholder="输入门店公告或欢迎语" />
        </el-form-item>
      </el-form>
    </section>

    <section class="settings-panel">
      <div class="section-head">
        <div>
          <h4>配置说明</h4>
          <p>这部分用于帮助门店管理员理解配置会影响哪些业务场景。</p>
        </div>
      </div>
      <div class="tips-grid">
        <article class="tip-card">
          <span>收银台</span>
          <strong>支付方式与门店名称</strong>
          <small>收银员登录 POS 后会直接读取这些配置，避免管理端与收银台口径不一致。</small>
        </article>
        <article class="tip-card">
          <span>会员触点</span>
          <strong>公告与模板统一</strong>
          <small>门店公告可作为会员识别、优惠核销和排队时的统一提醒内容。</small>
        </article>
        <article class="tip-card">
          <span>小票输出</span>
          <strong>预留定制能力</strong>
          <small>当前先存模板文本，后续可继续接打印模板变量与终端打印机配置。</small>
        </article>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { ElMessage } from "element-plus";
import type { FormInstance, FormRules } from "element-plus";
import { fetchStoreSetting, saveStoreSetting } from "../api/cloudpos";

interface StoreSettingFormState {
  storeName: string;
  receiptTemplate: string;
  storeNotice: string;
}

const loading = ref(false);
const saving = ref(false);
const formRef = ref<FormInstance>();
const form = ref<StoreSettingFormState>(createFormState());
const selectedPaymentMethods = ref<string[]>(["cash", "wechat", "alipay", "member"]);

const rules: FormRules<StoreSettingFormState> = {
  storeName: [{ required: true, message: "请输入门店名称", trigger: "blur" }],
  receiptTemplate: [{ required: true, message: "请选择小票模板", trigger: "change" }]
};

const paymentMethodLabels = computed(() =>
  selectedPaymentMethods.value.map((item) => paymentMethodLabel(item))
);

onMounted(() => {
  void loadSettings();
});

async function loadSettings() {
  loading.value = true;
  try {
    const data = await fetchStoreSetting();
    form.value = {
      storeName: String(data?.storeName ?? "未配置店铺"),
      receiptTemplate: String(data?.receiptTemplate ?? "STANDARD"),
      storeNotice: String(data?.storeNotice ?? "欢迎光临")
    };
    selectedPaymentMethods.value = parsePaymentConfig(String(data?.paymentConfig ?? "cash,wechat,alipay,member"));
  } catch {
    ElMessage.error("店铺设置加载失败，请确认商户端服务可用。");
  } finally {
    loading.value = false;
  }
}

async function saveSettings() {
  const currentForm = formRef.value;
  if (!currentForm) {
    return;
  }
  const valid = await currentForm.validate().catch(() => false);
  if (!valid) {
    return;
  }
  if (selectedPaymentMethods.value.length === 0) {
    ElMessage.warning("请至少保留一种支付方式。");
    return;
  }

  saving.value = true;
  try {
    await saveStoreSetting({
      storeName: form.value.storeName,
      receiptTemplate: form.value.receiptTemplate,
      paymentConfig: selectedPaymentMethods.value.join(","),
      storeNotice: form.value.storeNotice
    });
    ElMessage.success("店铺设置已保存。");
    await loadSettings();
  } catch {
    ElMessage.error("店铺设置保存失败，请检查后端校验与权限配置。");
  } finally {
    saving.value = false;
  }
}

function createFormState(): StoreSettingFormState {
  return {
    storeName: "",
    receiptTemplate: "STANDARD",
    storeNotice: "欢迎光临"
  };
}

function parsePaymentConfig(value: string) {
  return value
    .split(",")
    .map((item) => item.trim())
    .filter(Boolean);
}

function paymentMethodLabel(value: string) {
  if (value === "cash") {
    return "现金";
  }
  if (value === "wechat") {
    return "微信";
  }
  if (value === "alipay") {
    return "支付宝";
  }
  if (value === "member") {
    return "会员余额";
  }
  return value;
}
</script>

<style scoped>
.settings-layout {
  display: grid;
  gap: 18px;
}

.settings-panel {
  padding: 22px;
  border-radius: 24px;
  background: var(--panel);
  box-shadow: var(--shadow-soft);
}

.settings-panel--hero {
  display: grid;
  gap: 18px;
}

.hero-copy,
.section-head {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  align-items: flex-start;
}

.settings-panel h3,
.settings-panel h4 {
  margin: 0;
}

.settings-panel p {
  margin: 10px 0 0;
  color: var(--ink-soft);
  line-height: 1.7;
}

.hero-preview,
.tips-grid,
.form-grid {
  display: grid;
  gap: 14px;
}

.hero-preview,
.tips-grid {
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
}

.form-grid {
  grid-template-columns: 1fr 1fr;
}

.preview-card,
.tip-card {
  padding: 16px 18px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.88);
  border: 1px solid rgba(13, 111, 97, 0.08);
}

.preview-card span,
.preview-card strong,
.preview-card small,
.tip-card span,
.tip-card strong,
.tip-card small {
  display: block;
}

.preview-card strong,
.tip-card strong {
  margin: 8px 0;
  font-size: 24px;
  color: var(--brand-deep);
}

.preview-card small,
.tip-card small {
  color: var(--ink-soft);
  line-height: 1.6;
}

@media (max-width: 960px) {
  .hero-copy {
    flex-direction: column;
  }

  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
