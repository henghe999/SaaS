package com.cloudpos.merchant.dto;

import java.math.BigDecimal;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MemberRechargeRequest {

    @NotNull(message = "amount cannot be null")
    private BigDecimal amount;
}
