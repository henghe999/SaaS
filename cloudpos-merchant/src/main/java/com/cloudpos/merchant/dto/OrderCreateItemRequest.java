package com.cloudpos.merchant.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderCreateItemRequest {

    @NotNull(message = "productId cannot be null")
    private Long productId;

    private Long skuId;

    @NotNull(message = "quantity cannot be null")
    @Min(value = 1, message = "quantity must be greater than 0")
    private Integer quantity;
}
