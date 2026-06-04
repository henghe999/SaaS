package com.cloudpos.framework.tenant;

import lombok.Data;

/**
 * Lightweight tenant subscription snapshot used by shared framework logic.
 */
@Data
public class TenantPackageFeatureSnapshot {

    private Long tenantId;
    private String packageName;
    private String packageCode;
    private String featureCodes;
    private String featureSummary;
}
