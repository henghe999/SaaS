package com.cloudpos.framework.service;

import com.cloudpos.framework.tenant.TenantPackageFeatureSnapshot;
import java.util.List;

/**
 * Shared tenant package feature resolver.
 */
public interface TenantPackageFeatureService {

    /**
     * Loads and normalizes the current active tenant subscription snapshot.
     *
     * @param tenantId tenant identifier
     * @return normalized subscription snapshot, or {@code null} when no active subscription exists
     */
    TenantPackageFeatureSnapshot getCurrentSnapshot(Long tenantId);

    /**
     * Returns the normalized feature list of the active tenant subscription.
     *
     * @param tenantId tenant identifier
     * @return feature code list
     */
    List<String> getCurrentFeatureCodes(Long tenantId);
}
