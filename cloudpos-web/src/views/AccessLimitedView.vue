<template>
  <div class="limited-view">
    <section class="limited-card">
      <div class="limited-card__badge">权限受限</div>
      <h3>当前账号暂无可进入的功能模块</h3>
      <p>
        这通常是因为套餐已停用、套餐能力被调整，或当前账号角色没有分配到对应模块。页面不会再空白停住，
        你可以刷新权限快照或重新登录后再查看。
      </p>
      <div class="limited-card__meta">
        <span>角色：{{ auth.roleCode || "未识别" }}</span>
        <span>租户：{{ auth.tenantId }}</span>
        <span>套餐：{{ auth.packageName || "暂无套餐" }}</span>
      </div>
      <div class="limited-card__actions">
        <el-button type="primary" :loading="refreshing" @click="refreshPermission">刷新权限</el-button>
        <el-button plain @click="logout">重新登录</el-button>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";
import { ElMessage } from "element-plus";
import { useRouter } from "vue-router";
import { fetchCurrentUser } from "../api/cloudpos";
import { resolveHomePath, useAuthStore } from "../stores/auth";

const auth = useAuthStore();
const router = useRouter();
const refreshing = ref(false);

async function refreshPermission() {
  refreshing.value = true;
  try {
    const currentUser = await fetchCurrentUser(auth.roleCode === "platform_admin" ? "platform" : "merchant");
    auth.setAuth({
      tenantId: currentUser.tenantId,
      username: currentUser.username,
      nickname: currentUser.nickname,
      roleCode: currentUser.roleCode,
      packageName: currentUser.packageName ?? "",
      packageCode: currentUser.packageCode ?? "",
      authorities: currentUser.authorities ?? [],
      featureCodes: currentUser.featureCodes ?? []
    });
    const homePath = resolveHomePath(auth.roleCode, auth.featureCodes);
    if (homePath === "/access-limited") {
      ElMessage.warning("当前账号仍没有可用模块，请检查平台套餐或账号权限。");
      return;
    }
    await router.replace(homePath);
  } catch {
    ElMessage.error("权限刷新失败，请重新登录。");
    logout();
  } finally {
    refreshing.value = false;
  }
}

function logout() {
  auth.logout();
  router.replace("/login");
}
</script>

<style scoped>
.limited-view {
  min-height: calc(100vh - 150px);
  display: grid;
  place-items: center;
  padding: 28px;
}

.limited-card {
  width: min(680px, 100%);
  padding: 34px;
  border-radius: 30px;
  background:
    radial-gradient(circle at top right, rgba(241, 184, 59, 0.18), transparent 34%),
    var(--panel-strong);
  box-shadow: var(--shadow-soft);
  border: 1px solid var(--line-soft);
}

.limited-card__badge {
  display: inline-flex;
  padding: 7px 12px;
  border-radius: 999px;
  background: rgba(13, 111, 97, 0.1);
  color: var(--brand-deep);
  font-weight: 700;
}

.limited-card h3 {
  margin: 18px 0 12px;
  font-size: 28px;
}

.limited-card p {
  margin: 0;
  color: var(--ink-soft);
  line-height: 1.8;
}

.limited-card__meta {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin: 22px 0;
}

.limited-card__meta span {
  padding: 8px 12px;
  border-radius: 14px;
  background: rgba(13, 111, 97, 0.08);
  color: var(--brand-deep);
}

.limited-card__actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}
</style>
