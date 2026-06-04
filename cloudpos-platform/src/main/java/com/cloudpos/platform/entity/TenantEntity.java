package com.cloudpos.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.cloudpos.framework.entity.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("t_tenant")
@EqualsAndHashCode(callSuper = true)
public class TenantEntity extends BaseEntity {

    private String tenantName;
    private String contactName;
    private String contactPhone;
    private String address;
    private String logoUrl;
    private Integer status;
    private LocalDateTime expireTime;
    private String auditRemark;
    private LocalDateTime auditTime;
    private Long auditorId;
}
