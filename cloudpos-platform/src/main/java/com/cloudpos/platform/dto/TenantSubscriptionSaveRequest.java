package com.cloudpos.platform.dto;

import java.time.LocalDateTime;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TenantSubscriptionSaveRequest {

    @NotNull(message = "tenantId cannot be null")
    private Long tenantId;

    private Long packageDefinitionId;

    @NotBlank(message = "packageName cannot be blank")
    private String packageName;

    @NotBlank(message = "packageCode cannot be blank")
    private String packageCode;

    @NotNull(message = "subscriptionPrice cannot be null")
    private java.math.BigDecimal subscriptionPrice;

    private String featureCodes;

    private String featureSummary;

    @NotNull(message = "status cannot be null")
    private Integer status;

    @NotNull(message = "expireTime cannot be null")
    private LocalDateTime expireTime;
}
