package com.cloudpos.merchant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.cloudpos.merchant.entity.OrderEntity;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface OrderMapper extends BaseMapper<OrderEntity> {

    @Select({
        "SELECT",
        "  o.id AS id,",
        "  o.tenant_id AS tenantId,",
        "  o.order_no AS orderNo,",
        "  o.cashier_id AS cashierId,",
        "  u.username AS cashierUsername,",
        "  u.username AS cashierAccount,",
        "  o.member_id AS memberId,",
        "  o.total_amount AS totalAmount,",
        "  o.discount_amount AS discountAmount,",
        "  o.pay_amount AS payAmount,",
        "  o.pay_type AS payType,",
        "  o.status AS status,",
        "  o.create_time AS createTime,",
        "  o.update_time AS updateTime",
        "FROM t_order o",
        "LEFT JOIN t_user u ON u.id = o.cashier_id",
        "WHERE o.id = #{id}",
        "LIMIT 1"
    })
    OrderEntity selectDetailById(@Param("id") Long id);

    @InterceptorIgnore(tenantLine = "true")
    @Select({
        "<script>",
        "SELECT",
        "  o.id AS id,",
        "  o.tenant_id AS tenantId,",
        "  o.order_no AS orderNo,",
        "  o.cashier_id AS cashierId,",
        "  u.username AS cashierUsername,",
        "  u.username AS cashierAccount,",
        "  o.member_id AS memberId,",
        "  m.member_name AS memberName,",
        "  m.phone AS memberPhone,",
        "  o.total_amount AS totalAmount,",
        "  o.discount_amount AS discountAmount,",
        "  o.pay_amount AS payAmount,",
        "  o.pay_type AS payType,",
        "  o.status AS status,",
        "  o.create_time AS createTime,",
        "  o.update_time AS updateTime",
        "FROM t_order o",
        "LEFT JOIN t_user u ON u.id = o.cashier_id",
        "LEFT JOIN t_member m ON m.id = o.member_id AND m.tenant_id = o.tenant_id",
        "WHERE o.tenant_id = #{tenantId}",
        "<if test='orderNo != null and orderNo != \"\"'>AND o.order_no LIKE CONCAT('%', #{orderNo}, '%')</if>",
        "<if test='status != null'>AND o.status = #{status}</if>",
        "<if test='payType != null'>AND o.pay_type = #{payType}</if>",
        "<if test='startTime != null'>AND o.create_time <![CDATA[>=]]> #{startTime}</if>",
        "<if test='endTime != null'>AND o.create_time <![CDATA[<=]]> #{endTime}</if>",
        "<if test='memberKeyword != null and memberKeyword != \"\"'>",
        "  AND (m.member_name LIKE CONCAT('%', #{memberKeyword}, '%') OR m.phone LIKE CONCAT('%', #{memberKeyword}, '%') OR CAST(o.member_id AS CHAR) LIKE CONCAT('%', #{memberKeyword}, '%'))",
        "</if>",
        "<if test='cashierKeyword != null and cashierKeyword != \"\"'>",
        "  AND (u.username LIKE CONCAT('%', #{cashierKeyword}, '%') OR CAST(o.cashier_id AS CHAR) LIKE CONCAT('%', #{cashierKeyword}, '%'))",
        "</if>",
        "ORDER BY o.create_time DESC, o.id DESC",
        "</script>"
    })
    List<OrderEntity> selectByQuery(@Param("tenantId") Long tenantId,
                                    @Param("orderNo") String orderNo,
                                    @Param("status") Integer status,
                                    @Param("payType") Integer payType,
                                    @Param("startTime") LocalDateTime startTime,
                                    @Param("endTime") LocalDateTime endTime,
                                    @Param("memberKeyword") String memberKeyword,
                                    @Param("cashierKeyword") String cashierKeyword);
}
