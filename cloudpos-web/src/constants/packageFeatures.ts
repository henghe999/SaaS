export const PACKAGE_FEATURES = {
  merchantDashboard: "merchant_dashboard",
  productManagement: "product_management",
  memberManagement: "member_management",
  employeeManagement: "employee_management",
  orderManagement: "order_management",
  marketingManagement: "marketing_management",
  reportView: "report_view",
  storeSetting: "store_setting",
  posCheckout: "pos_checkout",
  posShift: "pos_shift"
} as const;

export type PackageFeatureCode = typeof PACKAGE_FEATURES[keyof typeof PACKAGE_FEATURES];

export function splitFeatureCodes(value: unknown): PackageFeatureCode[] {
  if (!value) {
    return [];
  }
  if (Array.isArray(value)) {
    return Array.from(new Set(value.filter((item): item is PackageFeatureCode => typeof item === "string" && item.trim().length > 0)));
  }
  if (typeof value === "string") {
    return value
      .split(",")
      .map((item) => item.trim())
      .filter((item): item is PackageFeatureCode => Boolean(item));
  }
  return [];
}
