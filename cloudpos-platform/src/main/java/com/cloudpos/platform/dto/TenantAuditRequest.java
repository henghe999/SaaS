package com.cloudpos.platform.dto;

import javax.validation.constraints.NotNull;
import lombok.Data;

/**
 * 租户审核请求。
 */
@Data
public class TenantAuditRequest {

    @NotNull(message = "status cannot be null")
    private Integer status;

    private String auditRemark;
}
