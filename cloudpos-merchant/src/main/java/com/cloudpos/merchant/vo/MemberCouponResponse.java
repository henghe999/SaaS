package com.cloudpos.merchant.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MemberCouponResponse {

    private Long couponId;
    private Long templateId;
    private String templateName;
    private BigDecimal thresholdAmount;
    private BigDecimal discountAmount;
    private Integer status;
    private LocalDateTime expireTime;
}
