package com.cloudpos.framework.tenant;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Central package feature catalog used by the platform console, authentication, and merchant guardrails.
 */
public final class PackageFeatureCatalog {

    private static final LinkedHashMap<String, String> FEATURE_LABELS = new LinkedHashMap<>();
    private static final List<String> BASIC_FEATURES;
    private static final List<String> ADVANCED_FEATURES;

    static {
        FEATURE_LABELS.put(PackageFeatureCodes.MERCHANT_DASHBOARD, "商户总览");
        FEATURE_LABELS.put(PackageFeatureCodes.PRODUCT_MANAGEMENT, "商品中心");
        FEATURE_LABELS.put(PackageFeatureCodes.MEMBER_MANAGEMENT, "会员中心");
        FEATURE_LABELS.put(PackageFeatureCodes.EMPLOYEE_MANAGEMENT, "员工管理");
        FEATURE_LABELS.put(PackageFeatureCodes.ORDER_MANAGEMENT, "订单中心");
        FEATURE_LABELS.put(PackageFeatureCodes.MARKETING_MANAGEMENT, "营销中心");
        FEATURE_LABELS.put(PackageFeatureCodes.REPORT_VIEW, "经营报表");
        FEATURE_LABELS.put(PackageFeatureCodes.STORE_SETTING, "店铺设置");
        FEATURE_LABELS.put(PackageFeatureCodes.POS_CHECKOUT, "POS 收银");
        FEATURE_LABELS.put(PackageFeatureCodes.POS_SHIFT, "交班结算");

        BASIC_FEATURES = List.of(
            PackageFeatureCodes.PRODUCT_MANAGEMENT,
            PackageFeatureCodes.MEMBER_MANAGEMENT,
            PackageFeatureCodes.ORDER_MANAGEMENT,
            PackageFeatureCodes.STORE_SETTING,
            PackageFeatureCodes.POS_CHECKOUT,
            PackageFeatureCodes.POS_SHIFT
        );
        ADVANCED_FEATURES = List.of(
            PackageFeatureCodes.MERCHANT_DASHBOARD,
            PackageFeatureCodes.PRODUCT_MANAGEMENT,
            PackageFeatureCodes.MEMBER_MANAGEMENT,
            PackageFeatureCodes.EMPLOYEE_MANAGEMENT,
            PackageFeatureCodes.ORDER_MANAGEMENT,
            PackageFeatureCodes.MARKETING_MANAGEMENT,
            PackageFeatureCodes.REPORT_VIEW,
            PackageFeatureCodes.STORE_SETTING,
            PackageFeatureCodes.POS_CHECKOUT,
            PackageFeatureCodes.POS_SHIFT
        );
    }

    private PackageFeatureCatalog() {
    }

    /**
     * Returns the ordered feature catalog.
     *
     * @return immutable feature label map
     */
    public static Map<String, String> featureLabels() {
        return Collections.unmodifiableMap(FEATURE_LABELS);
    }

    /**
     * Returns all supported feature codes in catalog order.
     *
     * @return feature code list
     */
    public static List<String> allCodes() {
        return new ArrayList<>(FEATURE_LABELS.keySet());
    }

    /**
     * Returns whether the code belongs to the current catalog.
     *
     * @param code feature code
     * @return {@code true} when the code is supported
     */
    public static boolean isValidCode(String code) {
        return FEATURE_LABELS.containsKey(code);
    }

    /**
     * Returns the user-facing label for a feature code.
     *
     * @param code feature code
     * @return label when present, otherwise the original code
     */
    public static String labelOf(String code) {
        return FEATURE_LABELS.getOrDefault(code, code);
    }

    /**
     * Normalizes a raw feature collection by removing blanks, filtering invalid codes, and preserving catalog order.
     *
     * @param codes raw feature codes
     * @return normalized feature code list
     */
    public static List<String> normalizeFeatureCodes(Collection<String> codes) {
        if (codes == null || codes.isEmpty()) {
            return Collections.emptyList();
        }
        Set<String> accepted = codes.stream()
            .filter(Objects::nonNull)
            .map(String::trim)
            .filter(code -> !code.isEmpty() && FEATURE_LABELS.containsKey(code))
            .collect(Collectors.toCollection(LinkedHashSet::new));
        if (accepted.isEmpty()) {
            return Collections.emptyList();
        }
        return FEATURE_LABELS.keySet().stream()
            .filter(accepted::contains)
            .collect(Collectors.toList());
    }

    /**
     * Splits a stored comma-separated feature string into a normalized list.
     *
     * @param featureCodes raw feature code text
     * @return normalized feature code list
     */
    public static List<String> splitFeatureCodes(String featureCodes) {
        if (featureCodes == null || featureCodes.isBlank()) {
            return Collections.emptyList();
        }
        String[] parts = featureCodes.split(",");
        List<String> values = new ArrayList<>(parts.length);
        for (String part : parts) {
            values.add(part);
        }
        return normalizeFeatureCodes(values);
    }

    /**
     * Joins feature codes into the storage format.
     *
     * @param featureCodes raw feature collection
     * @return comma-separated feature code string
     */
    public static String joinFeatureCodes(Collection<String> featureCodes) {
        List<String> normalized = normalizeFeatureCodes(featureCodes);
        return normalized.isEmpty() ? "" : String.join(",", normalized);
    }

    /**
     * Builds a readable summary from feature labels.
     *
     * @param featureCodes raw feature collection
     * @return summary text
     */
    public static String buildFeatureSummary(Collection<String> featureCodes) {
        List<String> normalized = normalizeFeatureCodes(featureCodes);
        if (normalized.isEmpty()) {
            return "";
        }
        return normalized.stream()
            .map(PackageFeatureCatalog::labelOf)
            .collect(Collectors.joining("、"));
    }

    /**
     * Resolves package features from the latest normalized storage field and falls back to legacy package presets when
     * historical rows have not been migrated yet.
     *
     * @param packageCode package code
     * @param featureCodes stored comma-separated feature code text
     * @param featureSummary legacy feature summary text
     * @return resolved normalized feature code list
     */
    public static List<String> resolveFeatureCodes(String packageCode, String featureCodes, String featureSummary) {
        List<String> normalized = splitFeatureCodes(featureCodes);
        if (!normalized.isEmpty()) {
            return normalized;
        }
        List<String> legacyByPackageCode = inferLegacyFeatureCodes(packageCode);
        if (!legacyByPackageCode.isEmpty()) {
            return legacyByPackageCode;
        }
        return inferLegacyFeatureCodesFromSummary(featureSummary);
    }

    private static List<String> inferLegacyFeatureCodes(String packageCode) {
        if (packageCode == null || packageCode.isBlank()) {
            return Collections.emptyList();
        }
        String normalizedPackageCode = packageCode.trim().toLowerCase(Locale.ROOT);
        if ("basic".equals(normalizedPackageCode)) {
            return BASIC_FEATURES;
        }
        if ("pro".equals(normalizedPackageCode)
            || "professional".equals(normalizedPackageCode)
            || "enterprise".equals(normalizedPackageCode)
            || "flagship".equals(normalizedPackageCode)) {
            return ADVANCED_FEATURES;
        }
        return Collections.emptyList();
    }

    private static List<String> inferLegacyFeatureCodesFromSummary(String featureSummary) {
        if (featureSummary == null || featureSummary.isBlank()) {
            return Collections.emptyList();
        }
        String summary = featureSummary.trim();
        LinkedHashSet<String> inferred = new LinkedHashSet<>();
        if (containsAny(summary, "总览", "看板")) {
            inferred.add(PackageFeatureCodes.MERCHANT_DASHBOARD);
        }
        if (containsAny(summary, "商品", "库存")) {
            inferred.add(PackageFeatureCodes.PRODUCT_MANAGEMENT);
        }
        if (containsAny(summary, "会员")) {
            inferred.add(PackageFeatureCodes.MEMBER_MANAGEMENT);
        }
        if (containsAny(summary, "员工", "多收银员")) {
            inferred.add(PackageFeatureCodes.EMPLOYEE_MANAGEMENT);
        }
        if (containsAny(summary, "订单", "退款")) {
            inferred.add(PackageFeatureCodes.ORDER_MANAGEMENT);
        }
        if (containsAny(summary, "营销", "优惠券", "促销")) {
            inferred.add(PackageFeatureCodes.MARKETING_MANAGEMENT);
        }
        if (containsAny(summary, "报表", "统计", "经营")) {
            inferred.add(PackageFeatureCodes.MERCHANT_DASHBOARD);
            inferred.add(PackageFeatureCodes.REPORT_VIEW);
        }
        if (containsAny(summary, "店铺", "小票", "配置")) {
            inferred.add(PackageFeatureCodes.STORE_SETTING);
        }
        if (containsAny(summary, "收银", "扫码")) {
            inferred.add(PackageFeatureCodes.POS_CHECKOUT);
        }
        if (containsAny(summary, "交班", "班次")) {
            inferred.add(PackageFeatureCodes.POS_SHIFT);
        }
        return normalizeFeatureCodes(inferred);
    }

    private static boolean containsAny(String value, String... parts) {
        for (String part : parts) {
            if (value.contains(part)) {
                return true;
            }
        }
        return false;
    }
}
