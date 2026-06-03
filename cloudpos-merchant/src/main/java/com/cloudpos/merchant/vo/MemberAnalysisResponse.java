package com.cloudpos.merchant.vo;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class MemberAnalysisResponse {

    private Long memberCount;
    private Long activeMemberCount;
    private BigDecimal totalBalance;
    private BigDecimal averagePoints;
}
