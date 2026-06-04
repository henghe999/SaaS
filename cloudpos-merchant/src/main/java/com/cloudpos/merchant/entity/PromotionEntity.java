package com.cloudpos.merchant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.cloudpos.framework.entity.TenantScopedEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("t_promotion")
@EqualsAndHashCode(callSuper = true)
public class PromotionEntity extends TenantScopedEntity {

    private String promotionName;
    private Integer promotionType;
    private BigDecimal discountValue;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
    private Integer memberOnly;
}
