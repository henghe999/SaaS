import { defineStore } from "pinia";
import { PACKAGE_FEATURES, splitFeatureCodes, type PackageFeatureCode } from "../constants/packageFeatures";

export type AppRoleCode = "" | "platform_admin" | "merchant_admin" | "cashier";

interface AuthState {
  token: string;
  refreshToken: string;
  username: string;
  nickname: string;
  roleCode: AppRoleCode;
  tenantId: number;
  packageName: string;
  packageCode: string;
  authorities: string[];
  featureCodes: PackageFeatureCode[];
}

const STORAGE_KEY = "cloudpos-auth";
const VALID_ROLE_CODES: AppRoleCode[] = ["", "platform_admin", "merchant_admin", "cashier"];

function createEmptyState(): AuthState {
  return {
    token: "",
    refreshToken: "",
    username: "",
    nickname: "",
    roleCode: "",
    tenantId: 1,
    packageName: "",
    packageCode: "",
    authorities: [],
    featureCodes: []
  };
}

export function resolveHomePath(roleCode: AppRoleCode, featureCodes: PackageFeatureCode[] = []) {
  switch (roleCode) {
    case "platform_admin":
      return "/platform/dashboard";
    case "cashier":
      if (featureCodes.includes(PACKAGE_FEATURES.posCheckout)) {
        return "/pos/checkout";
      }
      if (featureCodes.includes(PACKAGE_FEATURES.posShift)) {
        return "/pos/shift";
      }
      return "/access-limited";
    case "merchant_admin":
      if (featureCodes.includes(PACKAGE_FEATURES.merchantDashboard)) {
        return "/merchant/dashboard";
      }
      if (featureCodes.includes(PACKAGE_FEATURES.productManagement)) {
        return "/merchant/products";
      }
      if (featureCodes.includes(PACKAGE_FEATURES.memberManagement)) {
        return "/merchant/members";
      }
      if (featureCodes.includes(PACKAGE_FEATURES.employeeManagement)) {
        return "/merchant/employees";
      }
      if (featureCodes.includes(PACKAGE_FEATURES.orderManagement)) {
        return "/merchant/orders";
      }
      if (featureCodes.includes(PACKAGE_FEATURES.marketingManagement)) {
        return "/merchant/marketing";
      }
      if (featureCodes.includes(PACKAGE_FEATURES.reportView)) {
        return "/merchant/reports";
      }
      if (featureCodes.includes(PACKAGE_FEATURES.storeSetting)) {
        return "/merchant/settings";
      }
      return "/access-limited";
    default:
      return "/login";
  }
}

function persistState(state: AuthState) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch {
    // Ignore storage write failures so the app can keep running in restricted browsers.
  }
}

function normalizeState(payload: unknown): AuthState {
  if (!payload || typeof payload !== "object") {
    return createEmptyState();
  }

  const candidate = payload as Partial<AuthState>;
  const roleCode = VALID_ROLE_CODES.includes(candidate.roleCode ?? "")
    ? (candidate.roleCode ?? "")
    : "";
  const tenantId = Number.isFinite(candidate.tenantId) && Number(candidate.tenantId) > 0
    ? Number(candidate.tenantId)
    : 1;
  const token = typeof candidate.token === "string" ? candidate.token : "";
  const refreshToken = typeof candidate.refreshToken === "string" ? candidate.refreshToken : "";
  const username = typeof candidate.username === "string" ? candidate.username : "";
  const nickname = typeof candidate.nickname === "string" ? candidate.nickname : "";
  const packageName = typeof candidate.packageName === "string" ? candidate.packageName : "";
  const packageCode = typeof candidate.packageCode === "string" ? candidate.packageCode : "";
  const authorities = Array.isArray(candidate.authorities)
    ? candidate.authorities.filter((item): item is string => typeof item === "string" && item.trim().length > 0)
    : [];
  const featureCodes = splitFeatureCodes(candidate.featureCodes);

  if (token && !roleCode) {
    return createEmptyState();
  }

  return {
    token,
    refreshToken,
    username,
    nickname,
    roleCode,
    tenantId,
    packageName,
    packageCode,
    authorities,
    featureCodes
  };
}

function loadState(): AuthState {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) {
      return createEmptyState();
    }
    const normalized = normalizeState(JSON.parse(raw));
    persistState(normalized);
    return normalized;
  } catch {
    persistState(createEmptyState());
    return createEmptyState();
  }
}

export const useAuthStore = defineStore("auth", {
  state: (): AuthState => loadState(),
  getters: {
    isLoggedIn: (state) => Boolean(state.token && state.roleCode),
    isPlatform: (state) => state.roleCode === "platform_admin",
    isMerchantAdmin: (state) => state.roleCode === "merchant_admin",
    isCashier: (state) => state.roleCode === "cashier",
    hasFeature: (state) => (featureCode: string) => state.featureCodes.includes(featureCode as PackageFeatureCode),
    hasAnyFeature: (state) => (featureCodes?: string[]) =>
      !featureCodes?.length || featureCodes.some((item) => state.featureCodes.includes(item as PackageFeatureCode)),
    hasAllFeatures: (state) => (featureCodes?: string[]) =>
      !featureCodes?.length || featureCodes.every((item) => state.featureCodes.includes(item as PackageFeatureCode)),
    hasAuthority: (state) => (authority: string) => state.authorities.includes(authority),
    hasAnyAuthority: (state) => (authorities?: string[]) =>
      !authorities?.length || authorities.some((item) => state.authorities.includes(item)),
    hasAllAuthorities: (state) => (authorities?: string[]) =>
      !authorities?.length || authorities.every((item) => state.authorities.includes(item))
  },
  actions: {
    setAuth(payload: Partial<AuthState>) {
      Object.assign(this, normalizeState({ ...this.$state, ...payload }));
      persistState(this.$state);
    },
    logout() {
      Object.assign(this, createEmptyState());
      persistState(this.$state);
    }
  }
});
