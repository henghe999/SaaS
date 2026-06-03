package com.cloudpos.merchant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.cloudpos.framework.entity.TenantScopedEntity;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("t_payment")
@EqualsAndHashCode(callSuper = true)
public class PaymentEntity extends TenantScopedEntity {

    private Long orderId;
    private Integer payType;
    private BigDecimal payAmount;
    private Integer status;
}
