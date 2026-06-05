package com.cloudpos.platform.dto;

import java.time.LocalDateTime;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import lombok.Data;

@Data
public class TenantSaveRequest {

    @NotBlank(message = "tenantName cannot be blank")
    private String tenantName;

    @NotBlank(message = "contactName cannot be blank")
    private String contactName;

    @NotBlank(message = "contactPhone cannot be blank")
    @Pattern(regexp = "^\\d{11}$", message = "联系电话必须为11位数字")
    private String contactPhone;

    private String address;
    private String logoUrl;

    @NotNull(message = "status cannot be null")
    private Integer status;

    @NotNull(message = "expireTime cannot be null")
    private LocalDateTime expireTime;

    private String auditRemark;
    private Long packageDefinitionId;
    private String adminUsername;
    private String adminPassword;
}
