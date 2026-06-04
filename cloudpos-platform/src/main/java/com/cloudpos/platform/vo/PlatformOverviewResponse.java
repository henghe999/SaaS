package com.cloudpos.platform.vo;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class PlatformOverviewResponse {

    private Long tenantCount;
    private Long activeTenantCount;
    private Long pendingTenantCount;
    private Long frozenTenantCount;
    private Long expiringSoonTenantCount;
    private Long packageDefinitionCount;
    private Long systemConfigCount;
    private Long orderCount;
    private BigDecimal totalTradeAmount;
}
