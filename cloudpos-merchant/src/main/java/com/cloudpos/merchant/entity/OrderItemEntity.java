package com.cloudpos.merchant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.cloudpos.framework.entity.TenantScopedEntity;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("t_order_item")
@EqualsAndHashCode(callSuper = true)
public class OrderItemEntity extends TenantScopedEntity {

    private Long orderId;
    private Long productId;
    private Long skuId;
    private String skuCode;
    private String skuName;
    private String productName;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal subtotalAmount;
}
