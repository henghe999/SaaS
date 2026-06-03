package com.cloudpos.merchant.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CouponTemplateSaveRequest {

    @NotBlank(message = "templateName cannot be blank")
    private String templateName;

    @NotNull(message = "couponType cannot be null")
    private Integer couponType;

    @NotNull(message = "thresholdAmount cannot be null")
    private BigDecimal thresholdAmount;

    @NotNull(message = "discountAmount cannot be null")
    private BigDecimal discountAmount;

    @NotNull(message = "totalCount cannot be null")
    private Integer totalCount;

    @NotNull(message = "status cannot be null")
    private Integer status;

    @NotNull(message = "expireTime cannot be null")
    private LocalDateTime expireTime;
}
