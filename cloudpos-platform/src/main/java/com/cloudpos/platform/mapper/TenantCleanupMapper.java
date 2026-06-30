package com.cloudpos.platform.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * Deletes tenant-scoped records in dependency-safe order.
 */
@Mapper
public interface TenantCleanupMapper {

    @Delete({
        "DELETE ur FROM t_user_role ur",
        "INNER JOIN t_user u ON u.id = ur.user_id",
        "WHERE u.tenant_id = #{tenantId}"
    })
    int deleteUserRolesByTenantId(@Param("tenantId") Long tenantId);

    @Delete({
        "DELETE rp FROM t_role_permission rp",
        "INNER JOIN t_role r ON r.id = rp.role_id",
        "WHERE r.tenant_id = #{tenantId}"
    })
    int deleteRolePermissionsByTenantId(@Param("tenantId") Long tenantId);

    @Delete("DELETE FROM t_order_item WHERE tenant_id = #{tenantId}")
    int deleteOrderItemsByTenantId(@Param("tenantId") Long tenantId);

    @Delete("DELETE FROM t_payment WHERE tenant_id = #{tenantId}")
    int deletePaymentsByTenantId(@Param("tenantId") Long tenantId);

    @Delete("DELETE FROM t_refund WHERE tenant_id = #{tenantId}")
    int deleteRefundsByTenantId(@Param("tenantId") Long tenantId);

    @Delete("DELETE FROM t_order WHERE tenant_id = #{tenantId}")
    int deleteOrdersByTenantId(@Param("tenantId") Long tenantId);

    @Delete("DELETE FROM t_coupon WHERE tenant_id = #{tenantId}")
    int deleteCouponsByTenantId(@Param("tenantId") Long tenantId);

    @Delete("DELETE FROM t_coupon_template WHERE tenant_id = #{tenantId}")
    int deleteCouponTemplatesByTenantId(@Param("tenantId") Long tenantId);

    @Delete("DELETE FROM t_product_sku WHERE tenant_id = #{tenantId}")
    int deleteProductSkusByTenantId(@Param("tenantId") Long tenantId);

    @Delete("DELETE FROM t_product WHERE tenant_id = #{tenantId}")
    int deleteProductsByTenantId(@Param("tenantId") Long tenantId);

    @Delete("DELETE FROM t_category WHERE tenant_id = #{tenantId}")
    int deleteCategoriesByTenantId(@Param("tenantId") Long tenantId);

    @Delete("DELETE FROM t_member_points_log WHERE tenant_id = #{tenantId}")
    int deleteMemberPointsLogsByTenantId(@Param("tenantId") Long tenantId);

    @Delete("DELETE FROM t_member_level WHERE tenant_id = #{tenantId}")
    int deleteMemberLevelsByTenantId(@Param("tenantId") Long tenantId);

    @Delete("DELETE FROM t_member WHERE tenant_id = #{tenantId}")
    int deleteMembersByTenantId(@Param("tenantId") Long tenantId);

    @Delete("DELETE FROM t_shift_handover WHERE tenant_id = #{tenantId}")
    int deleteShiftHandoversByTenantId(@Param("tenantId") Long tenantId);

    @Delete("DELETE FROM t_promotion WHERE tenant_id = #{tenantId}")
    int deletePromotionsByTenantId(@Param("tenantId") Long tenantId);

    @Delete("DELETE FROM t_daily_report WHERE tenant_id = #{tenantId}")
    int deleteDailyReportsByTenantId(@Param("tenantId") Long tenantId);

    @Delete("DELETE FROM t_store_setting WHERE tenant_id = #{tenantId}")
    int deleteStoreSettingsByTenantId(@Param("tenantId") Long tenantId);

    @Delete("DELETE FROM t_user WHERE tenant_id = #{tenantId}")
    int deleteUsersByTenantId(@Param("tenantId") Long tenantId);

    @Delete("DELETE FROM t_role WHERE tenant_id = #{tenantId}")
    int deleteRolesByTenantId(@Param("tenantId") Long tenantId);

    @Delete("DELETE FROM t_tenant_subscription WHERE tenant_id = #{tenantId}")
    int deleteSubscriptionsByTenantId(@Param("tenantId") Long tenantId);

    @Delete("DELETE FROM t_tenant WHERE id = #{tenantId}")
    int deleteTenantById(@Param("tenantId") Long tenantId);
}
