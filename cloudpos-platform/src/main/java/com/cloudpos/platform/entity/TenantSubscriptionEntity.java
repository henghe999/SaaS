package com.cloudpos.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.cloudpos.framework.entity.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("t_tenant_subscription")
@EqualsAndHashCode(callSuper = true)
public class TenantSubscriptionEntity extends BaseEntity {

    private Long tenantId;
    private String packageName;
    private String packageCode;
    private Integer status;
    private LocalDateTime expireTime;
}
