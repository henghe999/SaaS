import axios from "axios";
import { merchantRequest, platformRequest } from "../utils/request";

const publicPlatformRequest = axios.create({
  baseURL: import.meta.env.VITE_PLATFORM_API_BASE_URL ?? "http://localhost:8080",
  timeout: 10000
});

export async function login(payload: { username: string; password: string; tenantId?: number; entry: "merchant" | "platform" | "pos" }) {
  const client = payload.entry === "platform"
    ? publicPlatformRequest
    : axios.create({
        baseURL: import.meta.env.VITE_MERCHANT_API_BASE_URL ?? "http://localhost:8081",
        timeout: 10000,
        headers: {
          "X-Tenant-Id": String(payload.tenantId ?? 1),
          "X-Request-Id": `login-${Date.now()}-${Math.random().toString(36).slice(2, 10)}`
        }
      });
  const response = await client.post("/api/auth/login", {
    username: payload.username,
    password: payload.password,
    tenantId: payload.tenantId
  });
  if (response.data?.code !== 200) {
    throw new Error(response.data?.message ?? "登录失败");
  }
  return response.data.data;
}

export async function fetchCurrentUser(scope: "merchant" | "platform" | "pos" = "merchant") {
  const client = scope === "platform" ? platformRequest : merchantRequest;
  const response = await client.get("/api/auth/info");
  return response.data.data;
}

export async function fetchMerchantOverview(params?: { startDate?: string; endDate?: string }) {
  const response = await merchantRequest.get("/api/report/overview", { params });
  return response.data.data;
}

export async function fetchCategories() {
  const response = await merchantRequest.get("/api/category/list");
  return response.data.data;
}

export async function createCategory(payload: {
  categoryName: string;
  sortOrder: number;
  status: number;
}) {
  const response = await merchantRequest.post("/api/category", payload);
  return response.data.data;
}

export async function updateCategory(id: number, payload: {
  categoryName: string;
  sortOrder: number;
  status: number;
}) {
  const response = await merchantRequest.put(`/api/category/${id}`, payload);
  return response.data.data;
}

export async function deleteCategory(id: number) {
  const response = await merchantRequest.delete(`/api/category/${id}`);
  return response.data.data;
}

export async function fetchProducts(params?: { keyword?: string; status?: number }) {
  const response = await merchantRequest.get("/api/product/list", { params });
  return response.data.data;
}

export interface ProductSkuPayload {
  id?: number;
  skuCode: string;
  skuName: string;
  price: number;
  stock: number;
  status: number;
}

export async function createProduct(payload: {
  categoryId: number;
  productName: string;
  barcode: string;
  price: number;
  costPrice?: number;
  stock: number;
  imageUrl?: string;
  status: number;
  skus?: ProductSkuPayload[];
}) {
  const response = await merchantRequest.post("/api/product", payload);
  return response.data.data;
}

export async function updateProduct(id: number, payload: {
  categoryId: number;
  productName: string;
  barcode: string;
  price: number;
  costPrice?: number;
  stock: number;
  imageUrl?: string;
  status: number;
  skus?: ProductSkuPayload[];
}) {
  const response = await merchantRequest.put(`/api/product/${id}`, payload);
  return response.data.data;
}

export async function deleteProduct(id: number) {
  const response = await merchantRequest.delete(`/api/product/${id}`);
  return response.data.data;
}

export async function downloadProductImportTemplate() {
  const response = await merchantRequest.get("/api/product/import-template", { responseType: "blob" });
  downloadBlob(response.data, "cloudpos-product-import-template.xlsx");
}

export async function importProducts(file: File) {
  const formData = new FormData();
  formData.append("file", file);
  const response = await merchantRequest.post("/api/product/import", formData, {
    headers: { "Content-Type": "multipart/form-data" }
  });
  return response.data.data;
}

export interface OrderQueryParams {
  orderNo?: string;
  status?: number;
  payType?: number;
  startDate?: string;
  endDate?: string;
  memberKeyword?: string;
  cashierKeyword?: string;
}

export async function fetchOrders(params?: OrderQueryParams) {
  const response = await merchantRequest.get("/api/order/list", { params });
  return response.data.data;
}

export async function fetchOrderDetail(id: number) {
  const response = await merchantRequest.get(`/api/order/${id}`);
  return response.data.data;
}

export async function refundOrder(id: number, payload: { refundAmount: number; reason: string }) {
  const response = await merchantRequest.post(`/api/order/${id}/refund`, payload);
  return response.data.data;
}

export async function exportOrders(params?: OrderQueryParams) {
  const response = await merchantRequest.get("/api/order/export", {
    params,
    responseType: "blob"
  });
  downloadBlob(response.data, "cloudpos-orders.xlsx");
}

export async function fetchCouponTemplates(params?: { status?: number }) {
  const response = await merchantRequest.get("/api/marketing/coupon-template/list", { params });
  return response.data.data;
}

export async function createCouponTemplate(payload: {
  templateName: string;
  couponType: number;
  thresholdAmount: number;
  discountAmount: number;
  totalCount: number;
  status: number;
  expireTime: string;
}) {
  const response = await merchantRequest.post("/api/marketing/coupon-template", payload);
  return response.data.data;
}

export async function updateCouponTemplate(id: number, payload: {
  templateName: string;
  couponType: number;
  thresholdAmount: number;
  discountAmount: number;
  totalCount: number;
  status: number;
  expireTime: string;
}) {
  const response = await merchantRequest.put(`/api/marketing/coupon-template/${id}`, payload);
  return response.data.data;
}

export async function fetchPromotions(params?: { status?: number }) {
  const response = await merchantRequest.get("/api/marketing/promotion/list", { params });
  return response.data.data;
}

export async function createPromotion(payload: {
  promotionName: string;
  promotionType: number;
  discountValue: number;
  startTime: string;
  endTime: string;
  status: number;
  memberOnly: number;
}) {
  const response = await merchantRequest.post("/api/marketing/promotion", payload);
  return response.data.data;
}

export async function updatePromotion(id: number, payload: {
  promotionName: string;
  promotionType: number;
  discountValue: number;
  startTime: string;
  endTime: string;
  status: number;
  memberOnly: number;
}) {
  const response = await merchantRequest.put(`/api/marketing/promotion/${id}`, payload);
  return response.data.data;
}

export async function fetchMembers(params?: { keyword?: string; status?: number }) {
  const response = await merchantRequest.get("/api/member/list", { params });
  return response.data.data;
}

export async function createMember(payload: {
  memberName: string;
  phone: string;
  levelId?: number | null;
  status: number;
}) {
  const response = await merchantRequest.post("/api/member", payload);
  return response.data.data;
}

export async function updateMember(id: number, payload: {
  memberName: string;
  phone: string;
  levelId?: number | null;
  status: number;
}) {
  const response = await merchantRequest.put(`/api/member/${id}`, payload);
  return response.data.data;
}

export async function rechargeMember(id: number, payload: { amount: number }) {
  const response = await merchantRequest.post(`/api/member/${id}/recharge`, payload);
  return response.data.data;
}

export async function fetchEmployees(params?: { keyword?: string; status?: number }) {
  const response = await merchantRequest.get("/api/employee/list", { params });
  return response.data.data;
}

export async function createEmployee(payload: {
  username: string;
  nickname: string;
  phone: string;
  password?: string;
  status: number;
}) {
  const response = await merchantRequest.post("/api/employee", payload);
  return response.data.data;
}

export async function updateEmployee(id: number, payload: {
  username: string;
  nickname: string;
  phone: string;
  password?: string;
  status: number;
}) {
  const response = await merchantRequest.put(`/api/employee/${id}`, payload);
  return response.data.data;
}

export async function fetchEmployeeShifts(id: number) {
  const response = await merchantRequest.get(`/api/employee/${id}/shifts`);
  return response.data.data;
}

export async function issueCoupon(templateId: number, memberId: number) {
  const response = await merchantRequest.post(`/api/marketing/coupon-template/${templateId}/issue`, { memberId });
  return response.data.data;
}

export async function fetchMemberCoupons(memberId: number, status?: number) {
  const response = await merchantRequest.get(`/api/marketing/coupon-template/member/${memberId}/list`, {
    params: { status }
  });
  return response.data.data;
}

export async function createOrder(payload: {
  memberId?: number | null;
  couponId?: number | null;
  payType: number;
  discountAmount?: number;
  items: Array<{ productId: number; skuId?: number; quantity: number }>;
}) {
  const response = await merchantRequest.post("/api/order", payload);
  return response.data.data;
}

export async function previewOrder(payload: {
  memberId?: number | null;
  couponId?: number | null;
  payType: number;
  discountAmount?: number;
  items: Array<{ productId: number; skuId?: number; quantity: number }>;
}) {
  const response = await merchantRequest.post("/api/order/preview", payload);
  return response.data.data;
}

export async function fetchMerchantMemberAnalysis() {
  const response = await merchantRequest.get("/api/report/member-analysis");
  return response.data.data;
}

export async function fetchMerchantDailyTrend(params?: { startDate?: string; endDate?: string }) {
  const response = await merchantRequest.get("/api/report/daily-trend", { params });
  return response.data.data;
}

export async function fetchProductRanking(params?: { startDate?: string; endDate?: string; limit?: number }) {
  const response = await merchantRequest.get("/api/report/product-ranking", { params });
  return response.data.data;
}

export async function fetchPlatformOverview() {
  const response = await platformRequest.get("/api/platform/dashboard/overview");
  return response.data.data;
}

export async function fetchStoreSetting() {
  const response = await merchantRequest.get("/api/store/setting");
  return response.data.data;
}

export async function saveStoreSetting(payload: {
  storeName: string;
  receiptTemplate?: string;
  paymentConfig?: string;
  storeNotice?: string;
}) {
  const response = await merchantRequest.put("/api/store/setting", payload);
  return response.data.data;
}

export async function fetchCurrentShift() {
  const response = await merchantRequest.get("/api/pos/shift/current");
  return response.data.data;
}

export async function openShift() {
  const response = await merchantRequest.post("/api/pos/shift/open");
  return response.data.data;
}

export async function closeShift(payload?: { remark?: string }) {
  const response = await merchantRequest.post("/api/pos/shift/close", payload ?? {});
  return response.data.data;
}

export async function fetchTenants(params?: { keyword?: string; status?: number }) {
  const response = await platformRequest.get("/api/platform/tenant/list", { params });
  return response.data.data;
}

export async function createTenant(payload: {
  tenantName: string;
  contactName: string;
  contactPhone: string;
  address?: string;
  logoUrl?: string;
  status: number;
  expireTime: string;
  auditRemark?: string;
  packageDefinitionId?: number | null;
  adminUsername?: string;
  adminPassword?: string;
}) {
  const response = await platformRequest.post("/api/platform/tenant", payload);
  return response.data.data;
}

export async function registerTenant(payload: {
  tenantName: string;
  contactName: string;
  contactPhone: string;
  address?: string;
  adminUsername?: string;
  adminPassword?: string;
}) {
  const response = await publicPlatformRequest.post("/api/platform/tenant/register", payload);
  if (response.data?.code !== 200) {
    throw new Error(response.data?.message ?? "注册失败");
  }
  return response.data.data;
}

export async function auditTenant(id: number, payload: { status: number; auditRemark?: string }) {
  const response = await platformRequest.post(`/api/platform/tenant/${id}/audit`, payload);
  return response.data.data;
}

export async function deleteTenant(id: number) {
  const response = await platformRequest.delete(`/api/platform/tenant/${id}`);
  return response.data.data;
}

export async function fetchSubscriptions() {
  const response = await platformRequest.get("/api/platform/subscription/list");
  return response.data.data;
}

export async function createSubscription(payload: {
  tenantId: number;
  packageDefinitionId?: number | null;
  packageName?: string;
  packageCode?: string;
  subscriptionPrice?: number;
  featureCodes?: string;
  featureSummary?: string;
  status: number;
  expireTime: string;
}) {
  const response = await platformRequest.post("/api/platform/subscription", payload);
  return response.data.data;
}

export async function updateSubscription(id: number, payload: {
  tenantId: number;
  packageDefinitionId?: number | null;
  packageName?: string;
  packageCode?: string;
  subscriptionPrice?: number;
  featureCodes?: string;
  featureSummary?: string;
  status: number;
  expireTime: string;
}) {
  const response = await platformRequest.put(`/api/platform/subscription/${id}`, payload);
  return response.data.data;
}

export async function fetchPackageDefinitions() {
  const response = await platformRequest.get("/api/platform/package/list");
  return response.data.data;
}

export async function fetchPackageFeatureOptions() {
  const response = await platformRequest.get("/api/platform/package/features");
  return response.data.data;
}

export async function createPackageDefinition(payload: {
  packageName: string;
  packageCode: string;
  packagePrice: number;
  featureCodes: string[];
  sortOrder: number;
  status: number;
}) {
  const response = await platformRequest.post("/api/platform/package", payload);
  return response.data.data;
}

export async function updatePackageDefinition(id: number, payload: {
  packageName: string;
  packageCode: string;
  packagePrice: number;
  featureCodes: string[];
  sortOrder: number;
  status: number;
}) {
  const response = await platformRequest.put(`/api/platform/package/${id}`, payload);
  return response.data.data;
}

export async function fetchSystemConfigs() {
  const response = await platformRequest.get("/api/platform/config/list");
  return response.data.data;
}

export async function createSystemConfig(payload: {
  configGroup: string;
  configKey: string;
  configName: string;
  configValue?: string;
  status: number;
  remark?: string;
}) {
  const response = await platformRequest.post("/api/platform/config", payload);
  return response.data.data;
}

export async function updateSystemConfig(id: number, payload: {
  configGroup: string;
  configKey: string;
  configName: string;
  configValue?: string;
  status: number;
  remark?: string;
}) {
  const response = await platformRequest.put(`/api/platform/config/${id}`, payload);
  return response.data.data;
}

function downloadBlob(data: Blob, filename: string) {
  const url = URL.createObjectURL(data);
  const anchor = document.createElement("a");
  anchor.href = url;
  anchor.download = filename;
  anchor.click();
  URL.revokeObjectURL(url);
}
