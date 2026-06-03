import { defineConfig } from "vite";
import vue from "@vitejs/plugin-vue";

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    host: "0.0.0.0"
  },
  build: {
    rollupOptions: {
      output: {
        manualChunks: {
          "vendor-vue": ["vue", "vue-router", "pinia"],
          "vendor-ui": ["element-plus", "@element-plus/icons-vue"],
          "vendor-chart": ["echarts"],
          "vendor-http": ["axios"]
        }
      }
    }
  }
});
