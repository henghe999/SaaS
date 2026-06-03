package com.cloudpos.merchant.vo;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class ProductRankingResponse {

    private Long productId;
    private String productName;
    private Integer salesQuantity;
    private BigDecimal salesAmount;
}
