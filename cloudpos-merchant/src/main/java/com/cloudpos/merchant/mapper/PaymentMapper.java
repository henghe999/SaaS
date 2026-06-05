package com.cloudpos.merchant.mapper;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloudpos.merchant.entity.PaymentEntity;
import com.cloudpos.merchant.vo.ShiftPaymentSummaryResponse;
import java.time.LocalDateTime;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface PaymentMapper extends BaseMapper<PaymentEntity> {

    @InterceptorIgnore(tenantLine = "true")
    @Select({
        "<script>",
        "SELECT",
        "  COUNT(DISTINCT o.id) AS order_count,",
        "  COALESCE(SUM(p.pay_amount), 0) AS total_amount,",
        "  COALESCE(SUM(CASE WHEN p.pay_type = 1 THEN p.pay_amount ELSE 0 END), 0) AS cash_amount,",
        "  COALESCE(SUM(CASE WHEN p.pay_type = 2 THEN p.pay_amount ELSE 0 END), 0) AS wechat_amount,",
        "  COALESCE(SUM(CASE WHEN p.pay_type = 3 THEN p.pay_amount ELSE 0 END), 0) AS alipay_amount,",
        "  COALESCE(SUM(CASE WHEN p.pay_type = 4 THEN p.pay_amount ELSE 0 END), 0) AS member_balance_amount",
        "FROM t_payment p",
        "INNER JOIN t_order o ON o.id = p.order_id AND o.tenant_id = p.tenant_id",
        "WHERE p.tenant_id = #{tenantId}",
        "  AND o.cashier_id = #{cashierId}",
        "  AND o.status = 1",
        "  AND p.status = 1",
        "  AND o.create_time <![CDATA[>=]]> #{startedAt}",
        "<if test='endedAt != null'>AND o.create_time <![CDATA[<=]]> #{endedAt}</if>",
        "</script>"
    })
    ShiftPaymentSummaryResponse summarizeShiftPayments(@Param("tenantId") Long tenantId,
                                                       @Param("cashierId") Long cashierId,
                                                       @Param("startedAt") LocalDateTime startedAt,
                                                       @Param("endedAt") LocalDateTime endedAt);
}
