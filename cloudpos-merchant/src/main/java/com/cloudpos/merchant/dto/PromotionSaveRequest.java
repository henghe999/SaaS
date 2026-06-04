package com.cloudpos.merchant.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PromotionSaveRequest {

    @NotBlank(message = "promotionName cannot be blank")
    private String promotionName;

    @NotNull(message = "promotionType cannot be null")
    private Integer promotionType;

    @NotNull(message = "discountValue cannot be null")
    private BigDecimal discountValue;

    @NotNull(message = "startTime cannot be null")
    private LocalDateTime startTime;

    @NotNull(message = "endTime cannot be null")
    private LocalDateTime endTime;

    @NotNull(message = "status cannot be null")
    private Integer status;

    private Integer memberOnly;
}
