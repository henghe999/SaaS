package com.cloudpos.platform.dto;

import java.math.BigDecimal;
import java.util.List;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import lombok.Data;

/**
 * 套餐定义保存请求。
 */
@Data
public class PackageDefinitionSaveRequest {

    @NotBlank(message = "packageName cannot be blank")
    private String packageName;

    @NotBlank(message = "packageCode cannot be blank")
    private String packageCode;

    @NotNull(message = "packagePrice cannot be null")
    private BigDecimal packagePrice;

    @NotEmpty(message = "featureCodes cannot be empty")
    private List<String> featureCodes;

    @NotNull(message = "sortOrder cannot be null")
    private Integer sortOrder;

    @NotNull(message = "status cannot be null")
    private Integer status;
}
