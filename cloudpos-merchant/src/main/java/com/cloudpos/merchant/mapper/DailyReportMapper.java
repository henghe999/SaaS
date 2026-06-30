package com.cloudpos.merchant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.cloudpos.merchant.entity.DailyReportEntity;
import com.cloudpos.merchant.vo.DailyTrendResponse;
import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface DailyReportMapper extends BaseMapper<DailyReportEntity> {

    @InterceptorIgnore(tenantLine = "true")
    @Insert({
        "INSERT INTO t_daily_report (tenant_id, report_date, order_count, sales_amount, discount_amount, member_order_count)",
        "SELECT",
        "  #{tenantId},",
        "  #{reportDate},",
        "  COALESCE(SUM(CASE WHEN o.status = 1 THEN 1 ELSE 0 END), 0),",
        "  COALESCE(SUM(CASE WHEN o.status = 1 THEN o.pay_amount ELSE 0 END), 0),",
        "  COALESCE(SUM(CASE WHEN o.status = 1 THEN o.discount_amount ELSE 0 END), 0),",
        "  COALESCE(SUM(CASE WHEN o.status = 1 AND o.member_id IS NOT NULL THEN 1 ELSE 0 END), 0)",
        "FROM t_order o",
        "WHERE o.tenant_id = #{tenantId}",
        "  AND DATE(o.create_time) = #{reportDate}",
        "ON DUPLICATE KEY UPDATE",
        "  order_count = VALUES(order_count),",
        "  sales_amount = VALUES(sales_amount),",
        "  discount_amount = VALUES(discount_amount),",
        "  member_order_count = VALUES(member_order_count),",
        "  update_time = NOW()"
    })
    int refreshForDate(@Param("tenantId") Long tenantId, @Param("reportDate") LocalDate reportDate);

    @InterceptorIgnore(tenantLine = "true")
    @Select({
        "SELECT",
        "  DATE_FORMAT(report_date, '%Y-%m-%d') AS report_date,",
        "  order_count,",
        "  sales_amount",
        "FROM t_daily_report",
        "WHERE tenant_id = #{tenantId}",
        "  AND report_date >= #{startDate}",
        "  AND report_date <= #{endDate}",
        "ORDER BY report_date ASC"
    })
    List<DailyTrendResponse> queryDailyTrend(@Param("tenantId") Long tenantId,
                                             @Param("startDate") LocalDate startDate,
                                             @Param("endDate") LocalDate endDate);
}
