package com.cloudpos.merchant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.cloudpos.framework.entity.TenantScopedEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 收银员交班实体。
 */
@Data
@TableName("t_shift_handover")
@EqualsAndHashCode(callSuper = true)
public class ShiftHandoverEntity extends TenantScopedEntity {

    private Long cashierId;
    private String shiftNo;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private Integer orderCount;
    private BigDecimal totalAmount;
    private BigDecimal cashAmount;
    private BigDecimal wechatAmount;
    private BigDecimal alipayAmount;
    private BigDecimal memberBalanceAmount;
    private Integer status;
    private String remark;
}
