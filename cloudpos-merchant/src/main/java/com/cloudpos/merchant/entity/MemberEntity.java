package com.cloudpos.merchant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.cloudpos.framework.entity.TenantScopedEntity;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("t_member")
@EqualsAndHashCode(callSuper = true)
public class MemberEntity extends TenantScopedEntity {

    private String memberName;
    private String phone;
    private Long levelId;
    private BigDecimal balance;
    private Integer points;
    private Integer status;
}
