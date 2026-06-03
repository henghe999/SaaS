package com.cloudpos.merchant.vo;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class DailyTrendResponse {

    private String reportDate;
    private Long orderCount;
    private BigDecimal salesAmount;
}
