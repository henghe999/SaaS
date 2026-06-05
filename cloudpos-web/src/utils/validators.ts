import type { FormItemRule } from "element-plus";

export const phonePattern = /^\d{11}$/;

export const phoneRules: FormItemRule[] = [
  { required: true, message: "请输入 11 位数字手机号", trigger: "blur" },
  { pattern: phonePattern, message: "手机号必须为 11 位数字", trigger: ["blur", "change"] }
];

export function normalizePhoneInput(value: unknown) {
  return String(value ?? "").replace(/\D/g, "").slice(0, 11);
}
