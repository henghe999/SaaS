package com.cloudpos.merchant.dto;

import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CouponIssueRequest {

    @NotNull(message = "memberId cannot be null")
    private Long memberId;
}
