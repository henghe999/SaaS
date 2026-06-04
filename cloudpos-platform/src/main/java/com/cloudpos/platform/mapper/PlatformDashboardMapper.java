package com.cloudpos.platform.mapper;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.cloudpos.platform.vo.PlatformOverviewResponse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface PlatformDashboardMapper {

    @InterceptorIgnore(tenantLine = "true")
    @Select({
        "SELECT",
        "  (SELECT COUNT(1) FROM t_tenant) AS tenant_count,",
        "  (SELECT COUNT(1) FROM t_tenant WHERE status = 1) AS active_tenant_count,",
        "  (SELECT COUNT(1) FROM t_tenant WHERE status = 0) AS pending_tenant_count,",
        "  (SELECT COUNT(1) FROM t_tenant WHERE status = 2) AS frozen_tenant_count,",
        "  (SELECT COUNT(1) FROM t_tenant WHERE expire_time <= DATE_ADD(NOW(), INTERVAL 30 DAY)) AS expiring_soon_tenant_count,",
        "  (SELECT COUNT(1) FROM t_package_definition WHERE status = 1) AS package_definition_count,",
        "  (SELECT COUNT(1) FROM t_system_config WHERE status = 1) AS system_config_count,",
        "  (SELECT COUNT(1) FROM t_order WHERE status = 1) AS order_count,",
        "  (SELECT COALESCE(SUM(pay_amount), 0) FROM t_order WHERE status = 1) AS total_trade_amount"
    })
    PlatformOverviewResponse queryOverview();
}
