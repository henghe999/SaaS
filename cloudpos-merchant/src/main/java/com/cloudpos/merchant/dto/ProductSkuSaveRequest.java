package com.cloudpos.merchant.dto;

import java.math.BigDecimal;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProductSkuSaveRequest {

    private Long id;

    @NotBlank(message = "skuCode cannot be blank")
    private String skuCode;

    @NotBlank(message = "skuName cannot be blank")
    private String skuName;

    @NotNull(message = "sku price cannot be null")
    @DecimalMin(value = "0.0", message = "sku price cannot be negative")
    private BigDecimal price;

    @NotNull(message = "sku stock cannot be null")
    @Min(value = 0, message = "sku stock cannot be negative")
    private Integer stock;

    @NotNull(message = "sku status cannot be null")
    private Integer status;
}
