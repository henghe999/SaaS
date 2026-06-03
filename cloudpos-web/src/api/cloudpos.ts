import request from "../utils/request";

export async function login(payload: { username: string; password: string; tenantId?: number }) {
  const response = await request.post("/api/auth/login", payload);
  return response.data.data;
}

export async function fetchMerchantOverview() {
  const response = await request.get("/api/report/overview");
  return response.data.data;
}

export async function fetchCategories() {
  const response = await request.get("/api/category/list");
  return response.data.data;
}

export async function fetchProducts(params?: { keyword?: string; status?: number }) {
  const response = await request.get("/api/product/list", { params });
  return response.data.data;
}

export async function fetchMembers(params?: { keyword?: string; status?: number }) {
  const response = await request.get("/api/member/list", { params });
  return response.data.data;
}

export async function createOrder(payload: {
  memberId?: number | null;
  payType: number;
  discountAmount?: number;
  items: Array<{ productId: number; quantity: number }>;
}) {
  const response = await request.post("/api/order", payload);
  return response.data.data;
}

export async function fetchMerchantMemberAnalysis() {
  const response = await request.get("/api/report/member-analysis");
  return response.data.data;
}

export async function fetchProductRanking() {
  const response = await request.get("/api/report/product-ranking");
  return response.data.data;
}

export async function fetchPlatformOverview() {
  const response = await request.get("http://localhost:8080/api/platform/dashboard/overview");
  return response.data.data;
}
