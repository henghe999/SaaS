package com.cloudpos.merchant.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CategorySaveRequest {

    @NotBlank(message = "categoryName cannot be blank")
    private String categoryName;

    @NotNull(message = "sortOrder cannot be null")
    private Integer sortOrder;

    @NotNull(message = "status cannot be null")
    private Integer status;
}
