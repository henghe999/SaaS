package com.cloudpos.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloudpos.platform.entity.TenantSubscriptionEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface TenantSubscriptionMapper extends BaseMapper<TenantSubscriptionEntity> {

    @Update({
        "UPDATE t_tenant_subscription",
        "SET package_definition_id = #{definition.id},",
        "    package_name = #{definition.packageName},",
        "    package_code = #{definition.packageCode},",
        "    subscription_price = #{definition.packagePrice},",
        "    feature_codes = #{definition.featureCodes},",
        "    feature_summary = #{definition.featureSummary},",
        "    update_time = NOW()",
        "WHERE package_definition_id = #{definition.id}",
        "   OR package_code = #{previousPackageCode}"
    })
    int syncPackageDefinition(@Param("definition") com.cloudpos.platform.entity.PackageDefinitionEntity definition,
                              @Param("previousPackageCode") String previousPackageCode);
}
