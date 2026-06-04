package com.cloudpos.merchant.dto;

import java.math.BigDecimal;
import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderCreateRequest {

    private Long memberId;

    private Long couponId;

    @NotNull(message = "payType cannot be null")
    private Integer payType;

    private BigDecimal discountAmount;

    @Valid
    @NotEmpty(message = "items cannot be empty")
    private List<OrderCreateItemRequest> items;
}
