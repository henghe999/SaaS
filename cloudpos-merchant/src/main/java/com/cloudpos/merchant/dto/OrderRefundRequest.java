package com.cloudpos.merchant.dto;

import java.math.BigDecimal;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderRefundRequest {

    @NotNull(message = "refundAmount cannot be null")
    private BigDecimal refundAmount;

    @NotBlank(message = "reason cannot be blank")
    private String reason;
}
