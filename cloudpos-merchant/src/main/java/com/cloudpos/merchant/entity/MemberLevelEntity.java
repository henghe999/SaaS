package com.cloudpos.merchant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.cloudpos.framework.entity.TenantScopedEntity;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("t_member_level")
@EqualsAndHashCode(callSuper = true)
public class MemberLevelEntity extends TenantScopedEntity {

    private String levelName;
    private BigDecimal discountRate;
    private Integer pointsThreshold;
    private Integer status;
}
