package com.cloudpos.framework.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public abstract class TenantScopedEntity extends BaseEntity {

    @TableField(fill = FieldFill.INSERT)
    private Long tenantId;
}
