package com.cloudpos.merchant.vo;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrderPreviewResponse {

    private BigDecimal totalAmount;
    private BigDecimal memberDiscountAmount;
    private BigDecimal promotionDiscountAmount;
    private BigDecimal bestAutoDiscountAmount;
    private String bestAutoDiscountSource;
    private String bestAutoDiscountLabel;
    private BigDecimal couponDiscountAmount;
    private BigDecimal manualDiscountAmount;
    private BigDecimal totalDiscountAmount;
    private BigDecimal payableAmount;
    private Integer estimatedRewardPoints;
}
