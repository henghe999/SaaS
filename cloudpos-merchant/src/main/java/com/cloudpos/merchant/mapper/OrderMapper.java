package com.cloudpos.merchant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloudpos.merchant.entity.OrderEntity;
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
}
