package com.cloudpos.merchant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.cloudpos.framework.entity.TenantScopedEntity;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("t_daily_report")
@EqualsAndHashCode(callSuper = true)
public class DailyReportEntity extends TenantScopedEntity {

    private LocalDate reportDate;
    private Integer orderCount;
    private BigDecimal salesAmount;
    private BigDecimal discountAmount;
    private Integer memberOrderCount;
}
