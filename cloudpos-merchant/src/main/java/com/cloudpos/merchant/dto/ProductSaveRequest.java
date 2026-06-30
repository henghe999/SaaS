package com.cloudpos.merchant.dto;

import java.math.BigDecimal;
import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProductSaveRequest {

    @NotNull(message = "categoryId cannot be null")
    private Long categoryId;

    @NotBlank(message = "productName cannot be blank")
    private String productName;

    @NotBlank(message = "barcode cannot be blank")
    private String barcode;

    @NotNull(message = "price cannot be null")
    @DecimalMin(value = "0.0", message = "price cannot be negative")
    private BigDecimal price;

    private BigDecimal costPrice;

    @NotNull(message = "stock cannot be null")
    @Min(value = 0, message = "stock cannot be negative")
    private Integer stock;

    private String imageUrl;

    @NotNull(message = "status cannot be null")
    private Integer status;

    @Valid
    private List<ProductSkuSaveRequest> skus;
}
