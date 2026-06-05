package com.cloudpos.platform.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import lombok.Data;

@Data
public class TenantRegisterRequest {

    @NotBlank(message = "tenantName cannot be blank")
    private String tenantName;

    @NotBlank(message = "contactName cannot be blank")
    private String contactName;

    @NotBlank(message = "contactPhone cannot be blank")
    @Pattern(regexp = "^\\d{11}$", message = "联系电话必须为11位数字")
    private String contactPhone;

    private String address;
    private String adminUsername;
    private String adminPassword;
}
