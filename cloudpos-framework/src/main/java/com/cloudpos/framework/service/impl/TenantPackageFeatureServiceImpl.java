package com.cloudpos.framework.service.impl;

import com.cloudpos.framework.mapper.TenantPackageFeatureMapper;
import com.cloudpos.framework.service.TenantPackageFeatureService;
import com.cloudpos.framework.tenant.PackageFeatureCatalog;
import com.cloudpos.framework.tenant.TenantPackageFeatureSnapshot;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Resolves active tenant package features for shared runtime checks.
 */
@Service
@RequiredArgsConstructor
public class TenantPackageFeatureServiceImpl implements TenantPackageFeatureService {

    private final TenantPackageFeatureMapper tenantPackageFeatureMapper;

    @Override
    public TenantPackageFeatureSnapshot getCurrentSnapshot(Long tenantId) {
        if (tenantId == null || tenantId <= 0) {
            return null;
        }
        TenantPackageFeatureSnapshot snapshot = tenantPackageFeatureMapper.findActiveByTenantId(tenantId);
        if (snapshot == null) {
            return null;
        }
        List<String> featureCodes = PackageFeatureCatalog.resolveFeatureCodes(
            snapshot.getPackageCode(),
            snapshot.getFeatureCodes(),
            snapshot.getFeatureSummary()
        );
        snapshot.setFeatureCodes(PackageFeatureCatalog.joinFeatureCodes(featureCodes));
        snapshot.setFeatureSummary(PackageFeatureCatalog.buildFeatureSummary(featureCodes));
        return snapshot;
    }

    @Override
    public List<String> getCurrentFeatureCodes(Long tenantId) {
        TenantPackageFeatureSnapshot snapshot = getCurrentSnapshot(tenantId);
        if (snapshot == null) {
            return Collections.emptyList();
        }
        return PackageFeatureCatalog.splitFeatureCodes(snapshot.getFeatureCodes());
    }
}
