package com.cloudpos.merchant.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.cloudpos.framework.entity.TenantScopedEntity;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("t_order")
@EqualsAndHashCode(callSuper = true)
public class OrderEntity extends TenantScopedEntity {

    private String orderNo;
    private Long cashierId;
    private Long memberId;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal payAmount;
    private Integer payType;
    private Integer status;

    @TableField(exist = false)
    private String cashierUsername;

    @TableField(exist = false)
    private String cashierAccount;

    @TableField(exist = false)
    private String memberName;

    @TableField(exist = false)
    private String memberPhone;
}
