package com.cloudpos.framework.mapper;

import com.cloudpos.framework.tenant.TenantPackageFeatureSnapshot;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * Shared tenant subscription reader for package feature enforcement.
 */
@Mapper
public interface TenantPackageFeatureMapper {

    /**
     * Loads the current active tenant subscription snapshot.
     *
     * @param tenantId tenant identifier
     * @return active subscription snapshot, or {@code null} when no active subscription exists
     */
    @Select({
        "SELECT ts.tenant_id,",
        "       COALESCE(pd_by_id.package_name, pd_by_code.package_name, ts.package_name) AS package_name,",
        "       COALESCE(pd_by_id.package_code, pd_by_code.package_code, ts.package_code) AS package_code,",
        "       COALESCE(pd_by_id.feature_codes, pd_by_code.feature_codes, ts.feature_codes) AS feature_codes,",
        "       COALESCE(pd_by_id.feature_summary, pd_by_code.feature_summary, ts.feature_summary) AS feature_summary",
        "FROM t_tenant_subscription ts",
        "LEFT JOIN t_package_definition pd_by_id ON pd_by_id.id = ts.package_definition_id",
        "LEFT JOIN t_package_definition pd_by_code",
        "  ON pd_by_id.id IS NULL AND pd_by_code.package_code = ts.package_code",
        "WHERE ts.tenant_id = #{tenantId}",
        "  AND ts.status = 1",
        "  AND (ts.expire_time IS NULL OR ts.expire_time >= NOW())",
        "  AND COALESCE(pd_by_id.status, pd_by_code.status, 1) = 1",
        "ORDER BY ts.expire_time DESC, ts.update_time DESC",
        "LIMIT 1"
    })
    TenantPackageFeatureSnapshot findActiveByTenantId(@Param("tenantId") Long tenantId);
}
