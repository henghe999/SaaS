import axios from "axios";
import { useAuthStore } from "../stores/auth";

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8081",
  timeout: 10000
});

request.interceptors.request.use((config) => {
  const auth = useAuthStore();
  if (auth.token) {
    config.headers.Authorization = `Bearer ${auth.token}`;
  }
  if (auth.tenantId) {
    config.headers["X-Tenant-Id"] = String(auth.tenantId);
  }
  return config;
});

export default request;
