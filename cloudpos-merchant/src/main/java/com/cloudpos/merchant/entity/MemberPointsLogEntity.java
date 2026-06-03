package com.cloudpos.merchant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.cloudpos.framework.entity.TenantScopedEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("t_member_points_log")
@EqualsAndHashCode(callSuper = true)
public class MemberPointsLogEntity extends TenantScopedEntity {

    private Long memberId;
    private Integer changePoints;
    private Integer afterPoints;
    private String changeType;
    private String remark;
}
