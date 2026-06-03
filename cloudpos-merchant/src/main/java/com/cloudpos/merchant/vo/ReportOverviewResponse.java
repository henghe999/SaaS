package com.cloudpos.merchant.vo;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class ReportOverviewResponse {

    private Long orderCount;
    private BigDecimal salesAmount;
    private BigDecimal discountAmount;
    private BigDecimal averageOrderAmount;
}
