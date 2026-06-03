package com.cloudpos.merchant.mapper;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.cloudpos.merchant.vo.DailyTrendResponse;
import com.cloudpos.merchant.vo.MemberAnalysisResponse;
import com.cloudpos.merchant.vo.ProductRankingResponse;
import com.cloudpos.merchant.vo.ReportOverviewResponse;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ReportMapper {

    @InterceptorIgnore(tenantLine = "true")
    @Select({
        "<script>",
        "SELECT",
        "  COUNT(1) AS order_count,",
        "  COALESCE(SUM(pay_amount), 0) AS sales_amount,",
        "  COALESCE(SUM(discount_amount), 0) AS discount_amount,",
        "  COALESCE(AVG(pay_amount), 0) AS average_order_amount",
        "FROM t_order",
        "WHERE tenant_id = #{tenantId}",
        "  AND status = 1",
        "<if test='startTime != null'>AND create_time <![CDATA[>=]]> #{startTime}</if>",
        "<if test='endTime != null'>AND create_time <![CDATA[<=]]> #{endTime}</if>",
        "</script>"
    })
    ReportOverviewResponse queryOverview(@Param("tenantId") Long tenantId,
                                         @Param("startTime") LocalDateTime startTime,
                                         @Param("endTime") LocalDateTime endTime);

    @InterceptorIgnore(tenantLine = "true")
    @Select({
        "<script>",
        "SELECT",
        "  oi.product_id,",
        "  oi.product_name,",
        "  COALESCE(SUM(oi.quantity), 0) AS sales_quantity,",
        "  COALESCE(SUM(oi.subtotal_amount), 0) AS sales_amount",
        "FROM t_order_item oi",
        "INNER JOIN t_order o ON oi.order_id = o.id AND oi.tenant_id = o.tenant_id",
        "WHERE oi.tenant_id = #{tenantId}",
        "  AND o.status = 1",
        "<if test='startTime != null'>AND o.create_time <![CDATA[>=]]> #{startTime}</if>",
        "<if test='endTime != null'>AND o.create_time <![CDATA[<=]]> #{endTime}</if>",
        "GROUP BY oi.product_id, oi.product_name",
        "ORDER BY sales_quantity DESC, sales_amount DESC",
        "LIMIT #{limit}",
        "</script>"
    })
    List<ProductRankingResponse> queryProductRanking(@Param("tenantId") Long tenantId,
                                                     @Param("startTime") LocalDateTime startTime,
                                                     @Param("endTime") LocalDateTime endTime,
                                                     @Param("limit") int limit);

    @InterceptorIgnore(tenantLine = "true")
    @Select({
        "<script>",
        "SELECT",
        "  DATE_FORMAT(create_time, '%Y-%m-%d') AS report_date,",
        "  COUNT(1) AS order_count,",
        "  COALESCE(SUM(pay_amount), 0) AS sales_amount",
        "FROM t_order",
        "WHERE tenant_id = #{tenantId}",
        "  AND status = 1",
        "<if test='startTime != null'>AND create_time <![CDATA[>=]]> #{startTime}</if>",
        "<if test='endTime != null'>AND create_time <![CDATA[<=]]> #{endTime}</if>",
        "GROUP BY DATE_FORMAT(create_time, '%Y-%m-%d')",
        "ORDER BY report_date ASC",
        "</script>"
    })
    List<DailyTrendResponse> queryDailyTrend(@Param("tenantId") Long tenantId,
                                             @Param("startTime") LocalDateTime startTime,
                                             @Param("endTime") LocalDateTime endTime);

    @InterceptorIgnore(tenantLine = "true")
    @Select({
        "<script>",
        "SELECT",
        "  COUNT(1) AS member_count,",
        "  COALESCE(SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END), 0) AS active_member_count,",
        "  COALESCE(SUM(balance), 0) AS total_balance,",
        "  COALESCE(AVG(points), 0) AS average_points",
        "FROM t_member",
        "WHERE tenant_id = #{tenantId}",
        "</script>"
    })
    MemberAnalysisResponse queryMemberAnalysis(@Param("tenantId") Long tenantId);
}
