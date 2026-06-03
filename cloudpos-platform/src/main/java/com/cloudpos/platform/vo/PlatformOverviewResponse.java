package com.cloudpos.platform.vo;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class PlatformOverviewResponse {

    private Long tenantCount;
    private Long activeTenantCount;
    private Long expiringSoonTenantCount;
    private Long orderCount;
    private BigDecimal totalTradeAmount;
}
