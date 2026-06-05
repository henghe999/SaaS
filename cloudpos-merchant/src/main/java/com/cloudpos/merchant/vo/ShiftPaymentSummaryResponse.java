package com.cloudpos.merchant.vo;

import java.math.BigDecimal;
import lombok.Data;

/**
 * POS shift payment summary aggregated from successful payment flows.
 */
@Data
public class ShiftPaymentSummaryResponse {

    private Integer orderCount;
    private BigDecimal totalAmount;
    private BigDecimal cashAmount;
    private BigDecimal wechatAmount;
    private BigDecimal alipayAmount;
    private BigDecimal memberBalanceAmount;
}
