package com.cloudpos.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("t_role")
@EqualsAndHashCode(callSuper = true)
public class RoleEntity extends TenantScopedEntity {

    private String roleName;
    private String roleCode;
    private Integer status;
}
