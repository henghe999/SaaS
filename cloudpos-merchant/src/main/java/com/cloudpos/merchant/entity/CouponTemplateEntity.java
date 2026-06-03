package com.cloudpos.merchant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.cloudpos.framework.entity.TenantScopedEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("t_coupon_template")
@EqualsAndHashCode(callSuper = true)
public class CouponTemplateEntity extends TenantScopedEntity {

    private String templateName;
    private Integer couponType;
    private BigDecimal thresholdAmount;
    private BigDecimal discountAmount;
    private Integer totalCount;
    private Integer issuedCount;
    private Integer status;
    private LocalDateTime expireTime;
}
