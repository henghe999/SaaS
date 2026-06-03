package com.cloudpos.merchant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.cloudpos.framework.entity.TenantScopedEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("t_coupon")
@EqualsAndHashCode(callSuper = true)
public class CouponEntity extends TenantScopedEntity {

    private Long templateId;
    private Long memberId;
    private String couponCode;
    private Integer status;
    private LocalDateTime receivedTime;
    private LocalDateTime usedTime;
}
