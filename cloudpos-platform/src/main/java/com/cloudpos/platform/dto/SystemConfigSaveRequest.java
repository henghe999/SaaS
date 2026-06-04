package com.cloudpos.platform.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

/**
 * 系统配置保存请求。
 */
@Data
public class SystemConfigSaveRequest {

    @NotBlank(message = "configGroup cannot be blank")
    private String configGroup;

    @NotBlank(message = "configKey cannot be blank")
    private String configKey;

    @NotBlank(message = "configName cannot be blank")
    private String configName;

    private String configValue;

    @NotNull(message = "status cannot be null")
    private Integer status;

    private String remark;
}
