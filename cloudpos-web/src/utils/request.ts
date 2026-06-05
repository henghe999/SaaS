import axios, { type AxiosInstance } from "axios";
import { useAuthStore } from "../stores/auth";

interface ApiEnvelope<T = unknown> {
  code: number;
  message: string;
  data: T;
}

function createRequestId() {
  if (typeof crypto !== "undefined" && typeof crypto.randomUUID === "function") {
    return crypto.randomUUID();
  }
  return `req-${Date.now()}-${Math.random().toString(36).slice(2, 10)}`;
}

function createRequest(baseURL: string, includeTenantHeader: boolean): AxiosInstance {
  const client = axios.create({
    baseURL,
    timeout: 10000
  });

  client.interceptors.request.use((config) => {
    const auth = useAuthStore();
    config.headers["X-Request-Id"] = config.headers["X-Request-Id"] ?? createRequestId();
    if (auth.token) {
      config.headers.Authorization = `Bearer ${auth.token}`;
    }
    if (includeTenantHeader && !config.headers["X-Tenant-Id"] && auth.tenantId) {
      config.headers["X-Tenant-Id"] = String(auth.tenantId);
    }
    return config;
  });

  client.interceptors.response.use(
    (response) => {
      if (response.config.responseType === "blob" || response.config.responseType === "arraybuffer") {
        return response;
      }
      const payload = response.data as Partial<ApiEnvelope> | undefined;
      if (payload && typeof payload === "object" && "code" in payload && payload.code !== 200) {
        throw new Error(payload.message ?? "request failed");
      }
      return response;
    },
    (error) => {
      const payload = error?.response?.data as Partial<ApiEnvelope> | undefined;
      if (payload && typeof payload === "object" && typeof payload.message === "string" && payload.message) {
        throw new Error(payload.message);
      }
      throw error;
    }
  );

  return client;
}

export const merchantRequest = createRequest(
  import.meta.env.VITE_MERCHANT_API_BASE_URL ?? "http://localhost:8081",
  true
);

export const platformRequest = createRequest(
  import.meta.env.VITE_PLATFORM_API_BASE_URL ?? "http://localhost:8080",
  false
);

export function resolveRequestClient(scope?: "merchant" | "platform" | "pos") {
  return scope === "platform" ? platformRequest : merchantRequest;
}
