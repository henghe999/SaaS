package com.cloudpos.merchant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.cloudpos.framework.entity.TenantScopedEntity;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("t_refund")
@EqualsAndHashCode(callSuper = true)
public class RefundEntity extends TenantScopedEntity {

    private Long orderId;
    private BigDecimal refundAmount;
    private String reason;
    private Integer status;
}
