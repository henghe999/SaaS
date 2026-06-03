<template>
  <div class="module-view">
    <section class="module-intro">
      <h3>{{ route.meta.title }}</h3>
      <p>{{ route.meta.caption }}</p>
      <code v-if="route.meta.endpoint">{{ route.meta.endpoint }}</code>
    </section>
    <section class="module-table">
      <el-table :data="rows" stripe>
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
import { computed } from "vue";
import { useRoute } from "vue-router";

const route = useRoute();

const columns = computed(() => route.meta.columns ?? []);
const rows = computed(() => route.meta.rows ?? []);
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
</style>
